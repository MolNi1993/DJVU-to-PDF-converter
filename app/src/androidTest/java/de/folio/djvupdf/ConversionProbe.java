package de.folio.djvupdf;

import android.app.*;
import android.os.Bundle;
import java.io.*;
import java.util.Arrays;

/** Run on a disposable test device. Output PDFs are available in the target app's external files folder. */
public final class ConversionProbe extends Instrumentation {
    @Override public void onCreate(Bundle args){super.onCreate(args);start();}
    @Override public void onStart(){
        Bundle result=new Bundle();
        try{
            File scratch=new File(getTargetContext().getCacheDir(),"probe-src");scratch.mkdirs();
            File output=new File(getTargetContext().getExternalFilesDir(null),"probe");output.mkdirs();
            for(String name:new String[]{"ink.djvu","color.djvu","album.djvu","indirect/index.djvu","indirect/ink.djvu","indirect/color.djvu"}){
                File f=new File(scratch,name);f.getParentFile().mkdirs();
                try(InputStream in=getContext().getAssets().open(name);OutputStream out=new FileOutputStream(f)){
                    byte[] b=new byte[16384];int n;while((n=in.read(b))!=-1)out.write(b,0,n);
                }
            }
            for(String name:new String[]{"ink.djvu","color.djvu","album.djvu","indirect/index.djvu"}){
                File source=new File(scratch,name);
                convert(source,new File(output,source.getName()+".pdf"),name.equals("ink.djvu")||name.equals("color.djvu")?1:2);
            }
            File truncated=new File(scratch,"broken.djvu");
            try(FileOutputStream out=new FileOutputStream(truncated)){out.write(new byte[]{65,84,38,84,70,79,82,77});}
            boolean rejected=false;
            try{convert(truncated,new File(output,"invalid.tmp"),1);}catch(IOException expected){rejected=true;}
            if(!rejected)throw new AssertionError("Invalid DjVu accepted");
            if(!Markdown.paths("- [x] [A](one%20two.djvu)\n- [ ] skip.djvu\n- Scans/Three.djv").equals(Arrays.asList("one two.djvu","Scans/Three.djv")))
                throw new AssertionError("Markdown");
            if(Folio.deadline(0,1000,1)!=86400000L || Folio.deadline(0,90000000,1)!=90060000L
                || Folio.deadline(0,90000000,9)!=90540000L || Folio.deadline(0,90000000,-1)!=Long.MAX_VALUE)
                throw new AssertionError("Debug logging interval");
            android.net.Uri provider=android.net.Uri.parse("content://com.android.externalstorage.documents/");
            if(!Storage.canonicalId(provider,"home:Scans/book.djvu").equals("primary:Documents/Scans/book.djvu"))
                throw new AssertionError("Android Documents alias");
            result.putString("tests","4 documents, 6 pages, damaged file, Markdown, logging intervals and Documents alias passed");finish(Activity.RESULT_OK,result);
        }catch(Throwable t){
            result.putString("failure",android.util.Log.getStackTraceString(t));finish(Activity.RESULT_CANCELED,result);
        }
    }
    private void convert(File file,File output,int expected)throws IOException{
        Decoder.Sink sink=new Decoder.Sink(){
            public boolean progress(int page,int pages,float within){return true;}
            public void log(String message){}
        };
        for(String part:Decoder.components(file.getPath(),sink))
            if(!new File(file.getParentFile(),part).isFile())throw new FileNotFoundException(part);
        String summary=Decoder.convert(file.getPath(),output.getPath(),"probe","probe","%d",true,sink);
        if(!summary.startsWith("pages="+expected+";")||!summary.endsWith("damaged="))throw new IOException("Unexpected result "+summary);
        if(!output.isFile()||output.length()<100)throw new IOException("Missing PDF");
    }
}
