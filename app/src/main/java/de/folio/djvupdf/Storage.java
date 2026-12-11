package de.folio.djvupdf;

import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.provider.*;
import java.io.*;
import java.util.*;
import static android.provider.DocumentsContract.Document.*;

final class Storage {
    static final String EXT="com.android.externalstorage.documents";
    static final ContentResolver cr(){return Folio.app.getContentResolver();}
    static Uri root(Uri tree){return DocumentsContract.buildDocumentUriUsingTree(tree,DocumentsContract.getTreeDocumentId(tree));}
    static String id(Uri document){return DocumentsContract.getDocumentId(document);}
    static String canonicalId(Uri document,String value){
        if(EXT.equals(document.getAuthority())&&value.startsWith("home:")){
            String relative=value.substring(5);
            return "primary:Documents"+(relative.isEmpty()?"":"/"+relative);
        }
        return value;
    }
    static boolean isDjvu(String s){String l=s.toLowerCase(Locale.ROOT);return l.endsWith(".djvu")||l.endsWith(".djv");}
    static String name(Uri u) throws IOException{
        try(Cursor c=cr().query(u,new String[]{OpenableColumns.DISPLAY_NAME},null,null,null)){
            if(c!=null&&c.moveToFirst())return c.getString(0);
        }
        throw new FileNotFoundException(u.toString());
    }
    record Child(Uri uri,String name,boolean dir){}
    static List<Child> children(Uri parent) throws IOException{
        Uri list=DocumentsContract.buildChildDocumentsUriUsingTree(parent,id(parent));
        List<Child> items=new ArrayList<>();
        try(Cursor c=cr().query(list,new String[]{COLUMN_DOCUMENT_ID,COLUMN_DISPLAY_NAME,COLUMN_MIME_TYPE},null,null,null)){
            if(c==null)throw new IOException(parent.toString());
            while(c.moveToNext())items.add(new Child(DocumentsContract.buildDocumentUriUsingTree(parent,c.getString(0)),
                c.getString(1),MIME_TYPE_DIR.equals(c.getString(2))));
        }
        return items;
    }
    static Child find(Uri dir,String name) throws IOException{
        for(Child c:children(dir))if(c.name.equals(name))return c;
        throw new FileNotFoundException(name);
    }
    static Uri configured(){String s=Folio.prefs.getString("output","");return s.isEmpty()?null:Uri.parse(s);}
    static Uri parentHint(Uri input){
        try{
            if(EXT.equals(input.getAuthority())){
                String id=id(input); int split=id.lastIndexOf('/');
                String parent=split<0?id.substring(0,id.indexOf(':')+1):id.substring(0,split);
                return DocumentsContract.buildDocumentUri(input.getAuthority(),parent);
            }
        }catch(Exception ignored){}
        return null;
    }
    static Uri grantedParent(Uri input){
        Uri hint=parentHint(input);
        if(hint==null)return null;
        String parent=canonicalId(hint,id(hint));
        for(UriPermission grant:cr().getPersistedUriPermissions()){
            Uri tree=grant.getUri();
            if(!grant.isWritePermission()||!DocumentsContract.isTreeUri(tree)||!EXT.equals(tree.getAuthority()))continue;
            String base=DocumentsContract.getTreeDocumentId(tree);
            String canonical=canonicalId(tree,base);
            String prefix=canonical.endsWith(":")?canonical:canonical+"/";
            if(parent.equals(canonical))return DocumentsContract.buildDocumentUriUsingTree(tree,base);
            if(parent.startsWith(prefix)){
                String relative=parent.substring(prefix.length());
                return DocumentsContract.buildDocumentUriUsingTree(tree,base+(base.endsWith(":")?"":"/")+relative);
            }
        }
        return null;
    }
    static boolean sameChild(QueueStore.Entry e,Uri dir,List<Child> children){
        Uri hint=parentHint(e.uri);
        if(hint!=null && sameDocument(hint,dir))return true;
        for(Child c:children){
            if(sameDocument(e.uri,c.uri))return true;
            if(!c.dir && e.name.equals(c.name) && sameFile(e.uri,c.uri))return true;
        }
        return false;
    }
    // Downloads and third-party pickers may expose the same local file under different authorities.
    private static boolean sameFile(Uri a,Uri b){
        try(android.os.ParcelFileDescriptor left=cr().openFileDescriptor(a,"r");
            android.os.ParcelFileDescriptor right=cr().openFileDescriptor(b,"r")){
            if(left==null||right==null)return false;
            android.system.StructStat x=android.system.Os.fstat(left.getFileDescriptor());
            android.system.StructStat y=android.system.Os.fstat(right.getFileDescriptor());
            return android.system.OsConstants.S_ISREG(x.st_mode)&&x.st_ino!=0&&x.st_dev==y.st_dev&&x.st_ino==y.st_ino;
        }catch(Exception ignored){return false;}
    }
    static boolean sameDocument(Uri a,Uri b){
        try{return Objects.equals(a.getAuthority(),b.getAuthority())&&canonicalId(a,id(a)).equals(canonicalId(b,id(b)));}
        catch(Exception ex){return false;}
    }
    // SAF cannot grant the root Download directory on recent Android versions.
    static boolean publicDownloads(Uri input){
        if(!DocumentsContract.isDocumentUri(Folio.app,input))return false;
        String key=id(input);
        if(EXT.equals(input.getAuthority()))return key.equals("primary:Download/"+last(key));
        if("com.android.providers.downloads.documents".equals(input.getAuthority()) && key.startsWith("raw:")){
            File f=new File(key.substring(4));
            return Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).equals(f.getParentFile());
        }
        if("com.android.providers.downloads.documents".equals(input.getAuthority())&&key.startsWith("msf:")){
            try{
                Uri u=ContentUris.withAppendedId(MediaStore.Downloads.EXTERNAL_CONTENT_URI,Long.parseLong(key.substring(4)));
                try(Cursor c=cr().query(u,new String[]{MediaStore.MediaColumns.RELATIVE_PATH},null,null,null)){
                    return c!=null&&c.moveToFirst()&&"Download/".equals(c.getString(0));
                }
            }catch(RuntimeException ignored){}
        }
        return false;
    }
    private static String last(String s){return s.substring(s.lastIndexOf('/')+1);}
    static Uri createPdf(Uri dir,String input) throws IOException{
        int dot=input.lastIndexOf('.');
        String stem=dot>0?input.substring(0,dot):input;
        String name=stem+".pdf";
        if(dir==null){
            ContentValues values=new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME,name);
            values.put(MediaStore.MediaColumns.MIME_TYPE,"application/pdf");
            values.put(MediaStore.MediaColumns.RELATIVE_PATH,Environment.DIRECTORY_DOWNLOADS+"/");
            values.put(MediaStore.MediaColumns.IS_PENDING,1);
            Uri uri=cr().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,values);
            if(uri==null)throw new IOException(name);
            return uri;
        }
        Set<String> used=new HashSet<>();
        for(Child c:children(dir))used.add(c.name.toLowerCase(Locale.ROOT));
        for(int n=2;used.contains(name.toLowerCase(Locale.ROOT));n++)name=stem+" ("+n+").pdf";
        Uri u=DocumentsContract.createDocument(cr(),dir,"application/pdf",name);
        if(u==null)throw new IOException(name);
        return u;
    }
    static void removePartial(Uri u)throws IOException{
        if("media".equals(u.getAuthority()))cr().delete(u,null,null);
        else DocumentsContract.deleteDocument(cr(),u);
    }
    static void publish(Uri u){
        if("media".equals(u.getAuthority())){
            ContentValues v=new ContentValues();v.put(MediaStore.MediaColumns.IS_PENDING,0);
            if(cr().update(u,v,null,null)!=1)throw new IllegalStateException(u.toString());
        }
    }
    /** Gives back every persisted file and folder permission (used by "Reset inputs"). */
    static int releaseAll(){
        int n=0;
        for(UriPermission p:new ArrayList<>(cr().getPersistedUriPermissions())){
            int flags=(p.isReadPermission()?Intent.FLAG_GRANT_READ_URI_PERMISSION:0)|(p.isWritePermission()?Intent.FLAG_GRANT_WRITE_URI_PERMISSION:0);
            try{cr().releasePersistableUriPermission(p.getUri(),flags);n++;}catch(SecurityException ignored){}
        }
        return n;
    }
    static void grant(Intent intent,Uri uri){
        int flags=intent.getFlags();
        if((flags&Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)==0)return;
        if((flags&Intent.FLAG_GRANT_READ_URI_PERMISSION)!=0)cr().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
        if((flags&Intent.FLAG_GRANT_WRITE_URI_PERMISSION)!=0)cr().takePersistableUriPermission(uri,Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
    }
}
