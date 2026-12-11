package br.aura.superai;
import android.content.*;import android.database.Cursor;import android.database.sqlite.*;import java.util.*;
final class MemoryStore extends SQLiteOpenHelper {
    MemoryStore(Context c){super(c,"aura-local.db",null,1);}
    public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE notes(id INTEGER PRIMARY KEY,title TEXT NOT NULL,body TEXT NOT NULL)");}
    public void onUpgrade(SQLiteDatabase d,int a,int b){}
    void add(String title,String body){if(body.trim().isEmpty())return;ContentValues v=new ContentValues();v.put("title",title.substring(0,Math.min(100,title.length())));v.put("body",body.substring(0,Math.min(24000,body.length())));getWritableDatabase().insertOrThrow("notes",null,v);}
    int count(){try(Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM notes",null)){c.moveToFirst();return c.getInt(0);}}
    void clear(){getWritableDatabase().delete("notes",null,null);}
    String retrieve(String q){Set<String> words=new HashSet<>(Arrays.asList(q.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+")));words.removeIf(w->w.length()<4);List<String> hits=new ArrayList<>();List<Integer> scores=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery("SELECT title,body FROM notes ORDER BY id DESC LIMIT 200",null)){while(c.moveToNext()){String s=c.getString(0)+": "+c.getString(1);String low=s.toLowerCase(Locale.ROOT);int best=0,start=0;for(int i=0;i<low.length();i+=500){String chunk=low.substring(i,Math.min(i+650,low.length()));int score=0;for(String w:words)if(chunk.contains(w))score++;if(score>best){best=score;start=i;}}if(best>0){hits.add(c.getString(0)+": "+s.substring(Math.min(start,s.length()),Math.min(start+450,s.length())));scores.add(best);}}}
        List<Integer> order=new ArrayList<>();for(int i=0;i<hits.size();i++)order.add(i);order.sort((a,b)->Integer.compare(scores.get(b),scores.get(a)));StringBuilder result=new StringBuilder();for(int i=0;i<Math.min(2,order.size());i++)result.append("\n").append(hits.get(order.get(i)));return result.toString();}
}
