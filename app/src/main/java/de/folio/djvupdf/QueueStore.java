package de.folio.djvupdf;
import android.net.Uri;
import android.provider.DocumentsContract;
import org.json.*;
import java.util.*;

final class QueueStore {
    static class Entry {
        final Uri uri;
        final String name;
        Uri parent;
        String result="", problem="", note="";
        Entry(Uri uri,String name,Uri parent){this.uri=uri;this.name=name;this.parent=parent;}
        String key(){
            try{return uri.getAuthority()+"|"+Storage.canonicalId(uri,DocumentsContract.getDocumentId(uri));}
            catch(IllegalArgumentException e){return uri.toString();}
        }
    }
    private static final LinkedHashMap<String,Entry> files=new LinkedHashMap<>();
    static synchronized List<Entry> all(){return new ArrayList<>(files.values());}
    static synchronized boolean add(Entry e){
        Entry old=files.get(e.key());
        if(old==null){files.put(e.key(),e);return true;}
        if(e.parent!=null)old.parent=e.parent;
        return false;
    }
    static synchronized void clear(){files.clear();save();}
    static synchronized void finished(Entry e,String result,String problem,String note){e.result=result;e.problem=problem;e.note=note==null?"":note;save();}
    static synchronized void save(){
        JSONArray a=new JSONArray();
        for(Entry e:files.values()) a.put(new JSONArray().put(e.uri.toString()).put(e.name)
            .put(e.parent==null?"":e.parent.toString()).put(e.result).put(e.problem).put(e.note));
        Folio.prefs.edit().putString("queue",a.toString()).commit();
    }
    static synchronized void load(){
        try{
            JSONArray a=new JSONArray(Folio.prefs.getString("queue","[]"));
            for(int i=0;i<a.length();i++){
                JSONArray v=a.getJSONArray(i); String dir=v.getString(2);
                Entry e=new Entry(Uri.parse(v.getString(0)),v.getString(1),dir.isEmpty()?null:Uri.parse(dir));
                e.result=v.optString(3);e.problem=v.optString(4);e.note=v.optString(5);add(e);
            }
        }catch(JSONException e){Folio.error("queue.load",e);}
    }
}
