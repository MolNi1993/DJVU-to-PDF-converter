package de.folio.djvupdf;

import android.app.AlertDialog;
import android.graphics.Typeface;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

final class Options {
    static void settings(MainActivity a){
        Screen s=new Screen(a);LinearLayout c=s.col();s.pad(c,20,12);
        s.section(c,R.string.language);
        int index=Arrays.asList(Folio.CODES).indexOf(Folio.lang());
        AlertDialog[] window=new AlertDialog[1];
        s.button(c,Folio.NAMES[Math.max(0,index)]+"  ▾",0xffe5eeea,Screen.INK,()->
            new AlertDialog.Builder(a).setTitle(R.string.language).setSingleChoiceItems(Folio.NAMES,index,(d,i)->{
                Folio.prefs.edit().putString("lang",Folio.CODES[i]).apply();Folio.event("LANGUAGE",Folio.CODES[i]);d.dismiss();window[0].dismiss();a.recreate();}).show());
        LinearLayout info=s.card(c,Screen.PAPER);
        TextView state=s.section(info,R.string.logs);
        Runnable update=()->state.setText(a.getString(R.string.logs)+" · "+a.getString(Folio.logging()?R.string.active:R.string.inactive));
        update.run();s.label(info,a.getString(R.string.log_hint),14,Screen.MUTED,false);
        s.soft(info,R.string.activate,()->{Folio.activate();update.run();});
        int minutes=Folio.prefs.getInt("minutes",1);
        s.button(c,a.getString(R.string.duration)+"\n"+(minutes<0?a.getString(R.string.always):minutes+" "+a.getString(R.string.minutes_short)),0xffe5eeea,Screen.INK,()->{window[0].dismiss();duration(a);});
        s.soft(c,R.string.logs,()->{window[0].dismiss();logs(a);});
        window[0]=new AlertDialog.Builder(a).setTitle(R.string.settings).setView(s.scroll(c)).setPositiveButton(R.string.back,null).show();
    }
    private static void duration(MainActivity a){
        Screen s=new Screen(a);LinearLayout c=s.col();s.pad(c,20,8);s.label(c,a.getString(R.string.minutes),15,Screen.INK,false);
        EditText minutes=new EditText(a);minutes.setSingleLine(true);minutes.setInputType(InputType.TYPE_CLASS_NUMBER);
        minutes.setText(String.valueOf(Math.max(1,Folio.prefs.getInt("minutes",1))));minutes.selectAll();c.addView(minutes);
        AlertDialog d=new AlertDialog.Builder(a).setTitle(R.string.duration).setView(c).setNegativeButton(R.string.cancel,null)
            .setNeutralButton(R.string.always,(w,i)->applyMinutes(a,-1)).setPositiveButton(R.string.save,null).create();
        d.setOnShowListener(z->d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            try{int n=Integer.parseInt(minutes.getText().toString());if(n<=0)throw new NumberFormatException();d.dismiss();applyMinutes(a,n);}
            catch(NumberFormatException bad){minutes.setError(a.getString(R.string.invalid_minutes));}
        }));d.show();
    }
    private static void applyMinutes(MainActivity a,int n){Folio.prefs.edit().putInt("minutes",n).apply();Folio.adjust();Folio.event("LOG","autoMinutes="+n);settings(a);}
    static void logs(MainActivity a){
        File[] list=Folio.logFiles();
        AlertDialog.Builder b=new AlertDialog.Builder(a).setTitle(R.string.logs).setNegativeButton(R.string.back,null);
        if(list.length==0){b.setMessage(R.string.no_logs).show();return;}
        Arrays.sort(list,Comparator.comparing(File::getName).reversed());
        String[] names=Arrays.stream(list).map(File::getName).toArray(String[]::new);
        b.setItems(names,(d,i)->preview(a,list[i])).setNeutralButton(R.string.delete_logs,(d,w)->deleteAll(a,list.length)).show();
    }
    private static void deleteAll(MainActivity a,int count){
        new AlertDialog.Builder(a).setTitle(R.string.delete_logs).setMessage(a.getString(R.string.delete_logs_confirm,count))
            .setNegativeButton(R.string.cancel,null).setPositiveButton(R.string.delete,(d,w)->{
                int n=Folio.deleteLogs();Folio.event("LOG","deleted files="+n);
                Toast.makeText(a,a.getString(R.string.deleted)+" · "+n,Toast.LENGTH_SHORT).show();
            }).show();
    }
    private static void preview(MainActivity a,File file){
        Screen s=new Screen(a);LinearLayout c=s.col();s.pad(c,16,8);
        try(RandomAccessFile f=new RandomAccessFile(file,"r")){
            long size=f.length();int n=(int)Math.min(65536,size);
            if(size>n)s.label(c,a.getString(R.string.recent_log),14,Screen.MUTED,false);
            f.seek(size-n);byte[] b=new byte[n];f.readFully(b);
            TextView t=s.label(c,new String(b,StandardCharsets.UTF_8),12,Screen.INK,false);t.setTypeface(Typeface.MONOSPACE);t.setTextIsSelectable(true);
        }catch(IOException e){s.label(c,e.toString(),14,Screen.INK,false);}
        new AlertDialog.Builder(a).setTitle(file.getName()).setView(s.scroll(c)).setNegativeButton(R.string.back,null)
            .setPositiveButton(R.string.export_log,(d,i)->a.exportLog(file)).show();
    }
}
