package de.folio.djvupdf;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.net.Uri;
import android.os.*;
import java.io.*;
import java.util.*;

public final class ConvertService extends Service {
    static final int ID=1, RESULT_ID=2;
    private static final String CHANNEL="conversion", RESULTS="results";
    static volatile boolean running, stopping;
    /** Why a batch ended early: stopped in the app, or stopped by Android's time limit. */
    static volatile boolean userStop, timedOut;
    static volatile double fraction;
    static volatile long started,ended;
    static volatile String current="";
    static volatile int page,pages,done,failed,total;
    private long lastNotification;
    private Thread worker;
    private PowerManager.WakeLock wake;

    @Override public IBinder onBind(Intent intent){return null;}
    private Context ui(){return Folio.localized(this);}
    /** Opens the app like the launcher icon does (brings an existing window to the front). */
    private PendingIntent openApp(int request){
        Intent open=new Intent(this,MainActivity.class).setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        return PendingIntent.getActivity(this,request,open,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
    }
    private Notification notice(){
        Context c=ui();
        PendingIntent pi=openApp(0);
        return new Notification.Builder(this,CHANNEL).setSmallIcon(R.drawable.status).setContentTitle(getString(R.string.app_name))
            .setContentText(current.isEmpty()?c.getString(R.string.converting):current+"  ·  "+(int)(fraction*100)+" %")
            .setOnlyAlertOnce(true).setOngoing(true).setContentIntent(pi).setProgress(100,(int)(fraction*100),false).build();
    }
    @Override public int onStartCommand(Intent intent,int flags,int startId){
        if(worker!=null)return START_NOT_STICKY;
        running=true;stopping=false;userStop=false;timedOut=false;fraction=0;done=0;failed=0;page=0;pages=0;total=0;current="";
        started=SystemClock.elapsedRealtime();ended=0;
        NotificationManager nm=getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(CHANNEL,ui().getString(R.string.converting),NotificationManager.IMPORTANCE_LOW));
        nm.cancel(RESULT_ID);
        startForeground(ID,notice(),ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
        wake=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"Folio:convert");
        wake.acquire(6*60*60*1000L);
        worker=new Thread(this::batch,"Folio-PDF");worker.start();
        return START_NOT_STICKY;
    }
    /** Stop requested in the app (Stop or Exit button): no result notification afterwards. */
    static void cancel(){userStop=true;stopping=true;Folio.event("BATCH","cancel requested");}
    @Override public void onTimeout(int startId,int fgsType){
        timedOut=true;stopping=true;Folio.event("BATCH","Android time limit reached");
        stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();
    }
    @Override public void onDestroy(){
        if(worker!=null && worker.isAlive())stopping=true;
        super.onDestroy();
    }
    private void check() throws InterruptedIOException{ if(stopping)throw new InterruptedIOException(); }
    private void progress(double f){
        fraction=Math.max(fraction,Math.min(.999999,(done+failed+f)/Math.max(total,1)));
        long now=SystemClock.elapsedRealtime();
        if(now-lastNotification>=1200){
            lastNotification=now;
            getSystemService(NotificationManager.class).notify(ID,notice());
        }
    }
    private void batch(){
        List<QueueStore.Entry> jobs=QueueStore.all();
        jobs.removeIf(e->!e.result.isEmpty());
        total=jobs.size();Uri out=Storage.configured();
        try{
            clearScratch();recoverPartial();
            Folio.event("BATCH","start files="+total+" output="+out);
            for(QueueStore.Entry e:jobs){
                if(stopping)break;
                current=e.name;page=0;pages=0;progress(0);
                try{
                    convertOne(e,out);
                    done++;
                }catch(InterruptedIOException cancel){if(stopping)break;failed++;recordError(e,cancel);}
                catch(Exception | OutOfMemoryError ex){failed++;recordError(e,ex);}
                finally{clearScratch();}
                if(Folio.prefs.contains("partial"))break;
            }
            if(!stopping && done+failed==total)fraction=1;
        }catch(Exception ex){Folio.error("BATCH",ex);if(!jobs.isEmpty())recordError(jobs.get(0),ex);}
        finally{
            ended=SystemClock.elapsedRealtime();
            Folio.event("BATCH","end ok="+done+" failed="+failed+" stopped="+stopping+" elapsedMs="+(ended-started));
            if(wake!=null&&wake.isHeld())wake.release();
            try{notifyResult();}catch(RuntimeException ex){Folio.error("NOTIFY",ex);}
            new Handler(Looper.getMainLooper()).post(()->{
                stopForeground(STOP_FOREGROUND_REMOVE);worker=null;running=false;stopSelf();
            });
        }
    }
    /** Tells the user how the batch ended when the app is not on screen. */
    private void notifyResult(){
        if(userStop||MainActivity.visible||total==0)return;
        Context c=ui();
        NotificationManager nm=getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(RESULTS,c.getString(R.string.results_channel),NotificationManager.IMPORTANCE_DEFAULT));
        String title=c.getString(timedOut?R.string.time_limit:stopping?R.string.stopped:R.string.finished);
        String text=c.getString(R.string.success)+" "+done+" · "+c.getString(R.string.failure)+" "+failed;
        nm.notify(RESULT_ID,new Notification.Builder(this,RESULTS).setSmallIcon(R.drawable.status).setContentTitle(title)
            .setContentText(text).setAutoCancel(true).setContentIntent(openApp(1)).build());
        Folio.event("NOTIFY",title+" · "+text);
    }
    private void recordError(QueueStore.Entry e,Throwable ex){
        String text=ex.getLocalizedMessage();
        QueueStore.finished(e,"",text==null?ex.getClass().getSimpleName():text,"");
        Folio.error("FILE "+e.name,ex);
    }
    private File scratch(){File folder=new File(getCacheDir(),"convert");folder.mkdirs();return folder;}
    private void clearScratch(){File[] files=scratch().listFiles();if(files!=null)for(File f:files)deleteTree(f);}
    private void recoverPartial() throws IOException{
        String value=Folio.prefs.getString("partial","");
        if(value.isEmpty())return;
        boolean complete=false;
        for(QueueStore.Entry e:QueueStore.all())if(value.equals(e.result))complete=true;
        if(!complete)try{Storage.removePartial(Uri.parse(value));}
            catch(FileNotFoundException gone){/* already removed */}
            catch(SecurityException|IllegalArgumentException lost){Folio.event("OUTPUT","partial file no longer accessible "+value);}
        Folio.prefs.edit().remove("partial").commit();
    }
    private void convertOne(QueueStore.Entry entry,Uri defaultDir) throws IOException{
        File pdf=new File(scratch(),"result.pdf");
        Uri dir=defaultDir==null?entry.parent:defaultDir;
        if(dir==null&&!Storage.publicDownloads(entry.uri))throw new IOException(ui().getString(R.string.grant_folder));
        Folio.event("FILE","begin "+entry.name+" uri="+entry.uri+" destination="+dir);
        File job=new File(scratch(),"job");deleteTree(job);
        if(!job.mkdirs()&&!job.isDirectory())throw new IOException(ui().getString(R.string.io_error));
        File main=new File(job,safeName(entry.name));
        copyIn(entry.uri,main);
        progress(.02);
        Decoder.Sink sink=new Decoder.Sink(){
            public boolean progress(int i,int n,float within){
                if(stopping)return false;
                page=Math.min(n,i+1);pages=n;
                ConvertService.this.progress(.02+.93*(i+within)/Math.max(1,n));
                return true;
            }
            public void log(String message){Folio.event("DJVU",message);}
        };
        String[] parts;
        try{parts=Decoder.components(main.getAbsolutePath(),sink);}
        catch(InterruptedIOException cancel){throw cancel;}
        catch(IOException bad){throw new IOException(ui().getString(R.string.unreadable)+" ("+bad.getMessage()+")",bad);}
        List<String> missing=new ArrayList<>();
        if(parts!=null&&parts.length>0){
            Folio.event("FILE","indirect document, components="+parts.length);
            if(entry.parent==null)throw new IOException(ui().getString(R.string.component)+" · "+ui().getString(R.string.grant_folder));
            Map<String,Storage.Child> children=new HashMap<>();
            for(Storage.Child c:Storage.children(entry.parent))if(!c.dir())children.put(c.name(),c);
            for(String name:parts){
                check();
                Storage.Child c=children.get(name);
                if(c==null||!name.equals(safeName(name))||name.equals(main.getName())){missing.add(name);continue;}
                copyIn(c.uri(),new File(job,name));
            }
            if(!missing.isEmpty())Folio.event("FILE","missing components "+missing);
        }
        check();
        String summary=Decoder.convert(main.getAbsolutePath(),pdf.getAbsolutePath(),stem(entry.name),
            getString(R.string.app_name),placeholder(),true,sink);
        check();
        Folio.event("RESULT",entry.name+" "+summary);
        deleteTree(job);
        Map<String,String> info=new HashMap<>();
        for(String part:summary.split(";")){int eq=part.indexOf('=');if(eq>0)info.put(part.substring(0,eq),part.substring(eq+1));}
        String damaged=info.getOrDefault("damaged","");
        int pageTotal=parse(info.get("pages"));
        String note="";
        if(!damaged.isEmpty()){
            String[] list=damaged.split(",");
            note=ui().getString(R.string.damaged_pages,list.length,pageTotal,ranges(list));
        }
        if(!missing.isEmpty())note=(note.isEmpty()?"":note+"\n")+ui().getString(R.string.component)+" "+String.join(", ",missing);
        Uri output=Storage.createPdf(dir,entry.name);
        Folio.prefs.edit().putString("partial",output.toString()).commit();
        try{
            try(InputStream in=new FileInputStream(pdf);OutputStream out=Storage.cr().openOutputStream(output,"w")){
                copy(in,out,pdf.length(),true,false);
            }
            check();Storage.publish(output);
            QueueStore.finished(entry,output.toString(),"",note);
            Folio.prefs.edit().remove("partial").commit();
            Folio.event("OUTPUT","bytes="+pdf.length()+" uri="+output);
        }catch(Exception ex){
            try{recoverPartial();}catch(Exception cleanup){ex.addSuppressed(cleanup);}
            throw ex;
        }
    }
    private void copyIn(Uri uri,File target)throws IOException{
        check();
        try(InputStream in=Storage.cr().openInputStream(uri);OutputStream out=new FileOutputStream(target)){
            copy(in,out,0,false,true);
        }
        Folio.event("INPUT",uri+" -> "+target.getName()+" bytes="+target.length());
    }
    /** Text for pages that cannot be decoded; the PDF uses a Latin font, so other scripts fall back to English. */
    private String placeholder(){
        String text=ui().getString(R.string.placeholder_page);
        for(int i=0;i<text.length();i++){
            char ch=text.charAt(i);
            if(ch>0xFF&&"\u2013\u2014\u2018\u2019\u201C\u201D\u2026\u20AC".indexOf(ch)<0)
                return "Page %d could not be read (damaged DjVu data).";
        }
        return text;
    }
    static String ranges(String[] pages){
        StringBuilder b=new StringBuilder();
        int i=0;
        while(i<pages.length){
            int first=parse(pages[i]),last=first,j=i+1;
            while(j<pages.length&&parse(pages[j])==last+1){last++;j++;}
            if(b.length()>0)b.append(", ");
            b.append(first);if(last>first)b.append('\u2013').append(last);
            i=j;
        }
        return b.toString();
    }
    private static int parse(String s){try{return Integer.parseInt(s.trim());}catch(Exception e){return 0;}}
    private static String stem(String name){int dot=name.lastIndexOf('.');return dot>0?name.substring(0,dot):name;}
    private static String safeName(String name){
        String s=name.replace('/','_').replace('\\','_').replace('\u0000','_');
        if(s.isEmpty()||s.equals(".")||s.equals(".."))s="document.djvu";
        return s;
    }
    private static void deleteTree(File f){
        File[] kids=f.listFiles();
        if(kids!=null)for(File k:kids)deleteTree(k);
        f.delete();
    }
    private void copy(InputStream in,OutputStream out,long bytes,boolean publish,boolean source)throws IOException{
        if(in==null||out==null)throw new IOException(ui().getString(R.string.io_error));
        byte[] buffer=new byte[131072];long copied=0;int n;
        while((n=in.read(buffer))!=-1){
            check();copied+=n;
            if(source && copied>Integer.MAX_VALUE)throw new IOException(ui().getString(R.string.size_limit));
            out.write(buffer,0,n);
            if(publish && bytes>0)progress(.95+.049*copied/bytes);
        }
    }
}
