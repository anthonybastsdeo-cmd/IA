package br.aura.superai;
import org.json.*;import java.net.URLEncoder;import java.util.*;
final class Research {
    static final class Source {final String title,url,excerpt;Source(String t,String u,String e){title=t;url=u;excerpt=e;}}
    static List<Source> find(String question)throws Exception{
        String q=URLEncoder.encode(question.substring(0,Math.min(240,question.length())),"UTF-8");
        JSONObject obj=Net.json("https://pt.wikipedia.org/w/api.php?action=query&generator=search&gsrsearch="+q+"&gsrlimit=3&gsrnamespace=0&prop=extracts%7Cinfo&inprop=url&exintro=1&explaintext=1&exchars=650&format=json&formatversion=2",null,null);
        List<Source> list=new ArrayList<>();JSONObject query=obj.optJSONObject("query");if(query==null)return list;JSONArray pages=query.optJSONArray("pages");if(pages==null)return list;
        for(int i=0;i<pages.length();i++){JSONObject p=pages.getJSONObject(i);String url=p.optString("fullurl"),extract=p.optString("extract");if(url.startsWith("https://pt.wikipedia.org/")&&!extract.trim().isEmpty())list.add(new Source(p.getString("title"),url,extract));}return list;
    }
}
