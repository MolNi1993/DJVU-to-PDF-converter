package de.folio.djvupdf;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.*;
import android.provider.DocumentsContract;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class MainActivity extends Activity {
    private static final int ONE=1,MANY=2,DIR=3,OUTPUT=4,MD_FILE=5,MD_ROOT=6,PARENT=7,TXT=8,NOTIFY=20;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private Screen s;
    private LinearLayout body,queueBox;
    private TextView status,percent,timing,outputLabel,queueHeading;
    private Button start,reset;
    private final List<View> locked=new ArrayList<>();
    private ProgressBar bar;
    private boolean busy,seenRunning,launching,resumeStart;
    private static boolean newSession;
    /** True while the main screen is in the foreground; the service then skips its result notification. */
    static volatile boolean visible;
    private String draft="",needKey="",exportName="";
    private long lastQueueStamp=Long.MIN_VALUE;
    @Override protected void attachBaseContext(Context base){super.attachBaseContext(Folio.localized(base));}
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        if(state==null && newSession && !ConvertService.running)Folio.session();
        newSession=false;
        if(state!=null){draft=state.getString("md","");needKey=state.getString("key","");exportName=state.getString("log","");resumeStart=state.getBoolean("start");}
        s=new Screen(this);
        if(Folio.needsLanguageChoice())languageScreen();else layout();
    }
    @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putString("md",draft);b.putString("key",needKey);b.putString("log",exportName);b.putBoolean("start",resumeStart);}
    @Override protected void onDestroy(){if(isFinishing())newSession=true;super.onDestroy();}
    @Override protected void onResume(){
        super.onResume();visible=true;
        getSystemService(NotificationManager.class).cancel(ConvertService.RESULT_ID);
        handler.removeCallbacks(tick);refresh();tick.run();
    }
    @Override protected void onPause(){visible=false;handler.removeCallbacks(tick);super.onPause();}
    private final Runnable tick=new Runnable(){public void run(){if(ConvertService.running||seenRunning||launching)refresh();handler.postDelayed(this,500);}};
    private void frame(LinearLayout content){
        content.setBackgroundColor(Screen.PAPER);
        ScrollView scroll=s.scroll(content);scroll.setBackgroundColor(Screen.PAPER);
        scroll.setOnApplyWindowInsetsListener((v,in)->{v.setPadding(in.getSystemWindowInsetLeft(),in.getSystemWindowInsetTop(),in.getSystemWindowInsetRight(),in.getSystemWindowInsetBottom());return in.consumeSystemWindowInsets();});
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
        setContentView(scroll);
    }
    /** First start of the public edition: pick the interface language (changeable later in the settings). */
    private void languageScreen(){
        LinearLayout c=s.col();s.pad(c,20,24);frame(c);
        ImageView icon=new ImageView(this);icon.setImageResource(R.mipmap.folio);
        LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(s.dp(84),s.dp(84));ip.gravity=Gravity.CENTER_HORIZONTAL;ip.topMargin=s.dp(12);c.addView(icon,ip);
        TextView title=s.label(c,getString(R.string.choose_language),28,Screen.INK,true);title.setTypeface(Typeface.SERIF,Typeface.BOLD);
        title.setGravity(Gravity.CENTER);s.pad(title,0,10);
        TextView hint=s.label(c,getString(R.string.language_hint),15,Screen.MUTED,false);hint.setGravity(Gravity.CENTER);s.pad(hint,0,4);
        String current=Folio.lang();
        for(int i=0;i<Folio.CODES.length;i++){
            String code=Folio.CODES[i];
            s.button(c,Folio.NAMES[i],code.equals(current)?Screen.AMBER:0xffe5eeea,Screen.INK,()->{
                Folio.prefs.edit().putString("lang",code).commit();Folio.event("LANGUAGE","first start "+code);recreate();});
        }
    }
    private void layout(){
        body=s.col();s.pad(body,16,10);frame(body);
        LinearLayout top=s.row(body);
        TextView title=s.label(top,"DJVU → PDF",34,Screen.INK,true);title.setTypeface(Typeface.SERIF,Typeface.BOLD);
        title.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        Button menu=new Button(this);menu.setAllCaps(false);menu.setText("⋮");menu.setTextSize(25);menu.setContentDescription(getString(R.string.menu));menu.setBackground(s.box(Screen.WHITE,12));
        top.addView(menu,new LinearLayout.LayoutParams(s.dp(48),s.dp(48)));menu.setOnClickListener(v->menu(v));
        LinearLayout input=s.card(body,Screen.WHITE);s.section(input,R.string.inputs);
        LinearLayout r=s.row(input);locked.add(s.soft(r,R.string.single,()->pick(ONE,null)));locked.add(s.soft(r,R.string.multi,()->pick(MANY,null)));
        r=s.row(input);locked.add(s.soft(r,R.string.folder,()->pick(DIR,null)));locked.add(s.soft(r,R.string.markdown,this::markdown));
        LinearLayout q=s.card(body,Screen.WHITE);queueHeading=s.section(q,R.string.queue);queueBox=s.col();q.addView(queueBox);
        LinearLayout out=s.card(body,Screen.WHITE);s.section(out,R.string.output);outputLabel=s.label(out,"",14,Screen.MUTED,false);
        locked.add(s.soft(out,R.string.choose,()->destination()));
        LinearLayout panel=s.card(body,Screen.INK);
        LinearLayout head=s.row(panel);TextView heading=s.label(head,getString(R.string.progress),18,Screen.WHITE,true);heading.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        percent=s.label(head,"0 %",22,Screen.AMBER,true);
        bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(1000);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(Screen.AMBER));bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff47716d));
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,s.dp(12));bp.topMargin=s.dp(7);panel.addView(bar,bp);
        timing=s.label(panel,"",13,0xffe2e9df,false);s.pad(timing,0,6);
        status=s.label(panel,"",14,Screen.WHITE,false);
        start=s.button(panel,getString(R.string.start),Screen.AMBER,Screen.INK,this::startOrStop);
        LinearLayout actions=s.row(body);reset=s.soft(actions,R.string.reset,this::askReset);s.soft(actions,R.string.quit,this::quit);
        refresh();
    }
    private void menu(View anchor){
        PopupMenu m=new PopupMenu(this,anchor);m.getMenu().add(R.string.settings).setOnMenuItemClickListener(i->{settings();return true;});
        m.getMenu().add(R.string.logs).setOnMenuItemClickListener(i->{logs();return true;});m.show();
    }
    private void refresh(){
        if(bar==null)return;
        boolean work=ConvertService.running;
        if(work){seenRunning=true;launching=false;}
        if(!work&&seenRunning){seenRunning=false;lastQueueStamp=Long.MIN_VALUE;}
        List<QueueStore.Entry> entries=QueueStore.all();int todo=0,errors=0;
        for(QueueStore.Entry e:entries){if(e.result.isEmpty())todo++;if(!e.problem.isEmpty())errors++;}
        long stamp=((long)entries.size()<<40)+((long)todo<<20)+errors;
        if(lastQueueStamp!=stamp){lastQueueStamp=stamp;showQueue(entries);}
        boolean lock=work||busy||launching;
        for(View v:locked)v.setEnabled(!lock);
        reset.setEnabled(!lock);
        start.setEnabled(work?!ConvertService.stopping:!lock&&todo>0);start.setAlpha(start.isEnabled()?1:.6f);
        start.setText(work?R.string.stop:R.string.start);
        outputLabel.setText(Folio.prefs.getString("outputLabel",getString(R.string.same_folder)));
        double f=ConvertService.fraction;
        int p=(int)(100*f);percent.setText(p+" %");bar.setProgress((int)(1000*f));
        long elapsed=ConvertService.started==0?0:Math.max(0,((work?SystemClock.elapsedRealtime():ConvertService.ended)-ConvertService.started)/1000);
        String eta=f>=1?"00:00:00":f>0&&work?Folio.time((long)Math.ceil(elapsed*(1-f)/f)):"—";
        timing.setText(getString(R.string.elapsed)+"  "+Folio.time(elapsed)+"     "+getString(R.string.remaining)+"  "+eta);
        if(busy)status.setText(R.string.working);
        else if(work){status.setText(ConvertService.current+(ConvertService.pages>0?" · "+getString(R.string.page)+" "+ConvertService.page+"/"+ConvertService.pages:""));}
        else if(ConvertService.started!=0)status.setText((ConvertService.stopping?getString(R.string.stopped)+" · ":"")+getString(R.string.success)+" "+ConvertService.done+" · "+getString(R.string.failure)+" "+ConvertService.failed);
        else status.setText(R.string.ready);
    }
    private String rowText(QueueStore.Entry e){return (e.result.isEmpty()?(e.problem.isEmpty()?"":"⚠ "):"✓ ")+e.name+(e.problem.isEmpty()?"":"\n"+e.problem)+(e.result.isEmpty()||e.note.isEmpty()?"":"\n⚠ "+e.note);}
    private void showQueue(List<QueueStore.Entry> all){
        queueBox.removeAllViews();queueHeading.setText(getString(R.string.queue)+(all.isEmpty()?"":" · "+all.size()));
        if(all.isEmpty()){s.label(queueBox,getString(R.string.empty),14,Screen.MUTED,false);return;}
        for(int i=0;i<Math.min(3,all.size());i++){QueueStore.Entry e=all.get(i);TextView t=s.label(queueBox,rowText(e),15,!e.problem.isEmpty()?0xff983d25:(!e.note.isEmpty()&&!e.result.isEmpty())?0xff8a5a00:Screen.INK,false);s.pad(t,0,4);if(!e.result.isEmpty())t.setOnClickListener(v->viewPdf(e));}
        if(all.size()>3)s.soft(queueBox,R.string.view_all,()->new AlertDialog.Builder(this).setTitle(R.string.queue).setItems(all.stream().map(this::rowText).toArray(String[]::new),(d,i)->viewPdf(all.get(i))).show());
    }
    private void viewPdf(QueueStore.Entry e){
        if(e.result.isEmpty())return;
        try{startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(e.result),"application/pdf").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));}
        catch(Exception ex){error(ex);}
    }
    private void askReset(){
        new AlertDialog.Builder(this).setTitle(R.string.reset_title).setMessage(R.string.reset_hint)
            .setNegativeButton(R.string.cancel,null).setPositiveButton(R.string.reset,(d,w)->reset()).show();
    }
    /** Clears all inputs: queue, Markdown draft, output folder and every granted file or folder access. */
    void reset(){
        if(ConvertService.running)return;
        QueueStore.clear();ConvertService.started=0;ConvertService.ended=0;ConvertService.fraction=0;ConvertService.stopping=false;
        ConvertService.done=0;ConvertService.failed=0;ConvertService.current="";
        draft="";needKey="";resumeStart=false;
        String partial=Folio.prefs.getString("partial","");
        if(!partial.isEmpty())try{Storage.removePartial(Uri.parse(partial));}catch(Exception ignored){/* already gone or no longer accessible */}
        Folio.prefs.edit().remove("output").remove("outputLabel").remove("partial").commit();
        int released=Storage.releaseAll();
        Folio.event("QUEUE","reset; output folder cleared; released permissions="+released);
        lastQueueStamp=Long.MIN_VALUE;refresh();
        Toast.makeText(this,R.string.reset_done,Toast.LENGTH_SHORT).show();
    }
    private void quit(){
        if(ConvertService.running)new AlertDialog.Builder(this).setMessage(R.string.exit_hint).setNegativeButton(R.string.cancel,null).setPositiveButton(R.string.quit,(d,w)->{ConvertService.cancel();finishAndRemoveTask();}).show();
        else finishAndRemoveTask();
    }
    private void destination(){
        new AlertDialog.Builder(this).setTitle(R.string.output).setItems(new String[]{getString(R.string.choose),getString(R.string.same_folder)},(d,i)->{
            if(i==0)pick(OUTPUT,null);else{Folio.prefs.edit().remove("output").remove("outputLabel").apply();Folio.event("OUTPUT","source folders");refresh();}
        }).show();
    }
    private void pick(int kind,Uri initial){
        Intent intent;
        if(kind==OUTPUT||kind==DIR||kind==PARENT||kind==MD_ROOT){
            intent=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            if(initial==null)initial=DocumentsContract.buildDocumentUri(Storage.EXT,"primary:Documents"); intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI,initial);
        }else if(kind==TXT)intent=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("text/plain").putExtra(Intent.EXTRA_TITLE,exportName);
        else{
            intent=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
            if(kind==MANY)intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);
        }
        intent.putExtra(Intent.EXTRA_LOCAL_ONLY,true);
        try{startActivityForResult(intent,kind);}catch(Exception e){error(e);}
    }
    private void markdown(){
        LinearLayout c=s.col();s.pad(c,20,8);s.label(c,getString(R.string.md_hint),14,Screen.MUTED,false);
        EditText edit=new EditText(this);edit.setMinLines(4);edit.setGravity(Gravity.TOP|Gravity.START);edit.setText(draft);
        edit.setHint("- Scan.djvu\n- [Atlas](Archiv/Atlas.djvu)");c.addView(edit);
        new AlertDialog.Builder(this).setTitle(R.string.markdown).setView(c).setNegativeButton(R.string.cancel,null)
            .setNeutralButton(R.string.open_md,(d,w)->{draft=edit.getText().toString();pick(MD_FILE,null);})
            .setPositiveButton(R.string.choose,(d,w)->{draft=edit.getText().toString();if(!Markdown.paths(draft).isEmpty())pick(MD_ROOT,null);}).show();
    }
    private void startOrStop(){
        if(ConvertService.running){ConvertService.cancel();refresh();return;}
        Uri out=Storage.configured();
        for(QueueStore.Entry e:QueueStore.all()){
            if(!e.result.isEmpty())continue;
            if(e.parent==null)e.parent=Storage.grantedParent(e.uri);
            if(out==null&&e.parent==null&&!Storage.publicDownloads(e.uri)){
                needKey=e.key();
                new AlertDialog.Builder(this).setTitle(R.string.grant_folder).setMessage(e.name+"\n\n"+getString(R.string.grant_hint))
                    .setPositiveButton(R.string.grant_folder,(d,w)->pick(PARENT,Storage.parentHint(e.uri)))
                    .setNeutralButton(R.string.output,(d,w)->{resumeStart=true;pick(OUTPUT,null);}).setNegativeButton(R.string.cancel,null).show();
                return;
            }
        }
        QueueStore.save();
        if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED&&!Folio.prefs.getBoolean("asked",false)){
            Folio.prefs.edit().putBoolean("asked",true).apply();requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},NOTIFY);return;
        }
        launch();
    }
    @Override public void onRequestPermissionsResult(int request,String[] perms,int[] results){super.onRequestPermissionsResult(request,perms,results);if(request==NOTIFY)launch();}
    private void launch(){try{launching=true;startForegroundService(new Intent(this,ConvertService.class));refresh();handler.postDelayed(()->{launching=false;refresh();},1500);}catch(Exception ex){launching=false;error(ex);}}
    private void error(Throwable e){Folio.error("UI",e);message(getString(R.string.failure),e.getLocalizedMessage()==null?e.getClass().getSimpleName():e.getLocalizedMessage());}
    private void message(String title,String text){if(!isFinishing()&&!isDestroyed())new AlertDialog.Builder(this).setTitle(title).setMessage(text).setPositiveButton(R.string.ok,null).show();}
    private interface Task{Runnable run()throws Exception;}
    private void async(Task task){
        busy=true;refresh();Folio.io.execute(()->{
            try{Runnable after=task.run();runOnUiThread(()->{if(isDestroyed())return;busy=false;lastQueueStamp=Long.MIN_VALUE;refresh();if(after!=null)after.run();});}
            catch(Exception ex){runOnUiThread(()->{if(isDestroyed())return;busy=false;refresh();error(ex);});}
        });
    }
    @Override protected void onActivityResult(int kind,int result,Intent intent){
        super.onActivityResult(kind,result,intent);
        if(result!=RESULT_OK||intent==null){resumeStart=false;return;}
        Uri u=intent.getData();
        if(kind==TXT){if(u!=null)export(u);return;}
        if(kind==MD_FILE&&u!=null){
            async(()->{try(InputStream f=Storage.cr().openInputStream(u)){if(f==null)throw new IOException();draft=readText(f);}return this::markdown;});return;
        }
        if(kind==ONE||kind==MANY){
            List<Uri> uris=new ArrayList<>();ClipData clip=intent.getClipData();
            if(clip!=null)for(int i=0;i<clip.getItemCount();i++)uris.add(clip.getItemAt(i).getUri());else if(u!=null)uris.add(u);
            async(()->{
                int n=0;List<String> skipped=new ArrayList<>();
                for(Uri file:uris){try{String name=Storage.name(file);if(!Storage.isDjvu(name)){skipped.add(name);continue;}
                    Storage.grant(intent,file);if(QueueStore.add(new QueueStore.Entry(file,name,Storage.grantedParent(file))))n++;
                }catch(Exception e){skipped.add(file+" · "+e.getMessage());}}
                return imported(n,skipped);
            });return;
        }
        if(u==null)return;
        async(()->{
            Storage.grant(intent,u);Uri root=Storage.root(u);
            if(kind==OUTPUT){
                String label=Storage.name(root);Folio.prefs.edit().putString("output",root.toString()).putString("outputLabel",label).commit();Folio.event("OUTPUT","default "+root);
                return ()->{if(resumeStart){resumeStart=false;startOrStop();}};
            }
            List<String> missed=new ArrayList<>();int n=0;
            if(kind==MD_ROOT){
                for(String path:Markdown.paths(draft)){try{if(QueueStore.add(Markdown.resolve(root,path)))n++;}catch(FileNotFoundException ex){missed.add(path);}}
            }else{
                List<Storage.Child> children=Storage.children(root);
                if(kind==PARENT){
                    boolean found=false;
                    for(QueueStore.Entry e:QueueStore.all())if(Storage.sameChild(e,root,children)){e.parent=root;if(e.key().equals(needKey))found=true;}
                    QueueStore.save();
                    return found?this::startOrStop:()->message(getString(R.string.grant_folder),getString(R.string.wrong_folder));
                }
                children.sort(Comparator.comparing(Storage.Child::name,String.CASE_INSENSITIVE_ORDER));
                for(Storage.Child child:children)if(!child.dir()&&Storage.isDjvu(child.name())&&QueueStore.add(new QueueStore.Entry(child.uri(),child.name(),root)))n++;
            }
            return imported(n,missed);
        });
    }
    private Runnable imported(int n,List<String> missed){
        QueueStore.save();Folio.event("IMPORT","added="+n+" skipped="+missed);
        return ()->{String msg=getString(R.string.added)+" · "+n;
            if(missed.isEmpty())Toast.makeText(this,msg,Toast.LENGTH_SHORT).show();
            else message(msg,getString(R.string.unmatched)+"\n"+String.join("\n",missed));};
    }
    private String readText(InputStream stream)throws IOException{
        StringBuilder b=new StringBuilder();InputStreamReader r=new InputStreamReader(stream,StandardCharsets.UTF_8);
        char[] part=new char[8192];int n;while((n=r.read(part))!=-1)b.append(part,0,n);return b.toString();
    }
    private void settings(){Options.settings(this);}
    private void logs(){Options.logs(this);}
    void exportLog(File f){exportName=f.getName();pick(TXT,null);}
    private void export(Uri uri){
        File f=new File(Folio.log.getParentFile(),exportName);
        async(()->{try(InputStream in=new FileInputStream(f);OutputStream out=Storage.cr().openOutputStream(uri,"wt")){
            if(out==null)throw new IOException(getString(R.string.io_error));byte[] b=new byte[32768];int n;
            while((n=in.read(b))!=-1)out.write(b,0,n);
        }return ()->Toast.makeText(this,getString(R.string.success)+" · "+exportName,Toast.LENGTH_LONG).show();});
    }
}
