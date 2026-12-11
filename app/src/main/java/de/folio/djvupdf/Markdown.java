package de.folio.djvupdf;

import android.net.Uri;
import java.util.*;
import java.util.regex.*;

/** One relative filename or Markdown link per item. Unchecked task items are skipped. */
final class Markdown {
    private static final Pattern LIST=Pattern.compile("^\\s*(?:[-+*]|\\d+[.)])\\s+");
    static List<String> paths(String text){
        List<String> result=new ArrayList<>();
        for(String raw:text.replace("\uFEFF","").split("\\R")){
            String s=LIST.matcher(raw).replaceFirst("").trim();
            if(s.isEmpty()||s.startsWith("#")||s.startsWith("[ ]")||s.startsWith("```"))continue;
            if(s.matches("^\\[[xX]\\].*"))s=s.substring(3).trim();
            int link=s.indexOf("](");
            if(s.startsWith("[")&&link>=1&&s.endsWith(")"))s=Uri.decode(s.substring(link+2,s.length()-1).trim());
            if(s.length()>1&&((s.startsWith("<")&&s.endsWith(">"))||(s.startsWith("`")&&s.endsWith("`"))))s=s.substring(1,s.length()-1);
            result.add(s);
        }
        return result;
    }
    static QueueStore.Entry resolve(Uri base,String path) throws java.io.IOException{
        Uri dir=base;
        String[] parts=path.replace('\\','/').split("/",-1);
        for(int i=0;i<parts.length;i++){
            String s=parts[i];
            if(s.equals(".")&&i<parts.length-1)continue;
            if(s.isEmpty()||s.equals("..")||s.contains(":"))throw new java.io.FileNotFoundException(path);
            Storage.Child child=Storage.find(dir,s);
            if(i==parts.length-1&&!child.dir()&&Storage.isDjvu(s))return new QueueStore.Entry(child.uri(),s,dir);
            if(!child.dir())break;
            dir=child.uri();
        }
        throw new java.io.FileNotFoundException(path);
    }
}
