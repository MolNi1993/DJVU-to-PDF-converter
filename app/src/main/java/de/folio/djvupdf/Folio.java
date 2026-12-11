package de.folio.djvupdf;

import android.app.Application;
import android.content.*;
import android.content.res.Configuration;
import android.os.*;
import android.util.Log;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

public final class Folio extends Application {
    static Folio app;
    static SharedPreferences prefs;
    static final String[] CODES={"de","en","zh","hi","es","fr","ar","bn","pt","ru","ur"};
    static final String[] NAMES={"Deutsch","English","中文（简体）","हिन्दी","Español","Français","العربية","বাংলা","Português","Русский","اردو"};
    static File log;
    static long opened, installTime, until;
    static boolean manual;
    static final java.util.concurrent.ExecutorService io=java.util.concurrent.Executors.newSingleThreadExecutor();
    @Override public void onCreate(){
        super.onCreate(); app=this; prefs=getSharedPreferences("folio",MODE_PRIVATE);
        try { installTime=getPackageManager().getPackageInfo(getPackageName(),0).firstInstallTime; }
        catch(Exception e){ installTime=prefs.getLong("install",System.currentTimeMillis()); }
        prefs.edit().putLong("install",installTime).apply();
        session();
        QueueStore.load();
    }
    static Context localized(Context c){
        Locale locale=Locale.forLanguageTag(lang());
        Configuration conf=new Configuration(c.getResources().getConfiguration());
        conf.setLocale(locale); conf.setLayoutDirection(locale);
        return c.createConfigurationContext(conf);
    }
    /** Interface language; the default depends on the edition (see app/build.gradle). */
    static String lang(){ return prefs==null?BuildConfig.DEFAULT_LANGUAGE:prefs.getString("lang",BuildConfig.DEFAULT_LANGUAGE); }
    /** The public edition asks for the language once, on its first start. */
    static boolean needsLanguageChoice(){ return BuildConfig.LANGUAGE_PICKER && prefs!=null && !prefs.contains("lang"); }
    static synchronized void session(){
        opened=System.currentTimeMillis(); manual=false; adjust();
        // The file is created by the first event, so sessions without logging leave no file behind.
        log=new File(logDir(),"Folio-"+new SimpleDateFormat("yyyyMMdd-HHmmss-SSS",Locale.ROOT).format(new Date())+".txt");
        prune(System.currentTimeMillis());
        String version="?";try{version=app.getPackageManager().getPackageInfo(app.getPackageName(),0).versionName;}catch(Exception ignored){}
        event("SESSION","version="+version+"; Android="+Build.VERSION.SDK_INT+"; model="+Build.MODEL+"; ABI="+Build.SUPPORTED_ABIS[0]+"; autoMinutes="+prefs.getInt("minutes",1));
    }
    /** Logs are kept for this many days, then deleted at the next app start. */
    static final int KEEP_DAYS=30;
    static File logDir(){ File dir=new File(app.getFilesDir(),"logs"); dir.mkdirs(); return dir; }
    static File[] logFiles(){ File[] list=logDir().listFiles((f,n)->n.endsWith(".txt")); return list==null?new File[0]:list; }
    /** Removes empty logs and logs older than {@link #KEEP_DAYS} days (never the current one). */
    static synchronized int prune(long now){
        int n=0;long limit=now-KEEP_DAYS*86400000L;
        for(File f:logFiles())if(!f.equals(log)&&(f.length()==0||f.lastModified()<limit)&&f.delete())n++;
        return n;
    }
    /** Deletes every log file; the current session starts a new file with its next entry. */
    static synchronized int deleteLogs(){
        int n=0;for(File f:logFiles())if(f.delete())n++;
        return n;
    }
    static synchronized void adjust(){
        int minutes=prefs.getInt("minutes",1);
        until=deadline(installTime,opened,minutes);
    }
    static long deadline(long installed,long launched,int minutes){
        return minutes<0?Long.MAX_VALUE:Math.max(installed+86400000L,launched+minutes*60000L);
    }
    static synchronized boolean logging(){ return manual || System.currentTimeMillis()<until; }
    static synchronized void activate(){ manual=true; event("LOG","manual; until end of session"); }
    static synchronized void event(String category,String message){
        if(!logging() || log==null)return;
        String line=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS",Locale.ROOT).format(new Date())
                +" ["+Thread.currentThread().getName()+"] "+category+" "+message+"\n";
        try(FileOutputStream f=new FileOutputStream(log,true)){ f.write(line.getBytes(StandardCharsets.UTF_8)); }
        catch(IOException e){ Log.e("Folio","log",e); }
    }
    static void error(String event,Throwable t){ event(event, Log.getStackTraceString(t)); }
    static String time(long seconds){return String.format(Locale.ROOT,"%02d:%02d:%02d",seconds/3600,(seconds/60)%60,seconds%60);}
}
