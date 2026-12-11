package br.aura.superai;
import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;

public final class MainActivity extends Activity {
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final ArrayList<String[]> turns=new ArrayList<>();
    private LocalEngine engine;private EditText input;private LinearLayout root;private TextView status;
    private boolean prepared=false,busy=false,advanced=true;private volatile boolean destroyed=false,cancelled=false;
    private String draft="",notice="";private int length=1;
    @Override public void onCreate(Bundle state){super.onCreate(state);engine=new LocalEngine(this);readIntent(getIntent());render();prepare();}
    @Override protected void onNewIntent(Intent i){super.onNewIntent(i);if(!busy){setIntent(i);readIntent(i);input=null;render();}}
    private void readIntent(Intent i){if(Intent.ACTION_SEND.equals(i.getAction())){CharSequence v=i.getCharSequenceExtra(Intent.EXTRA_TEXT);if(v!=null)draft=v.toString().substring(0,Math.min(1500,v.length()));}}
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private TextView label(LinearLayout l,String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(0xffdcecff);t.setLineSpacing(dp(3),1);l.addView(t);return t;}
    private void gap(LinearLayout l){Space s=new Space(this);l.addView(s,new LinearLayout.LayoutParams(1,dp(10)));}
    private LinearLayout panel(LinearLayout l){LinearLayout p=column();p.setPadding(dp(16),dp(14),dp(16),dp(14));GlassDrawable g=new GlassDrawable(dp(25),advanced);p.setBackground(g);p.setOnTouchListener((v,e)->{g.touch(e.getX()/Math.max(1,v.getWidth()),e.getY()/Math.max(1,v.getHeight()));return false;});l.addView(p,new LinearLayout.LayoutParams(-1,-2));gap(l);return p;}
    private Button button(LinearLayout l,String name,Runnable action){Button b=new Button(this);b.setText(name);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setMinHeight(dp(48));GradientDrawable d=new GradientDrawable();d.setColor(0xff244b75);d.setCornerRadius(dp(24));d.setStroke(dp(1),0x6688caff);b.setBackground(d);b.setOnClickListener(v->action.run());l.addView(b,new LinearLayout.LayoutParams(-1,-2));gap(l);return b;}
    private void render(){if(destroyed)return;if(input!=null)draft=input.getText().toString();input=null;
        root=column();root.setPadding(dp(14),dp(8),dp(14),dp(8));root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff061020,0xff183958,0xff071426}));setContentView(root);
        if(Build.VERSION.SDK_INT>=30)root.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets a=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.ime());v.setPadding(dp(14)+a.left,dp(8)+a.top,dp(14)+a.right,dp(8)+a.bottom);return i;});
        TextView head=label(root,"◈ AURA EMBEDDED",25);head.setTypeface(null,Typeface.BOLD);
        label(root,"1.4 Alpha · "+LocalEngine.NAME,12);status=label(root,busy?"Processando…":prepared?"Modelo local preparado · sem internet":"Modelo ainda não preparado",13);gap(root);
        ScrollView sc=new ScrollView(this);sc.setFillViewport(true);LinearLayout feed=column();sc.addView(feed);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        if(turns.isEmpty()){LinearLayout p=panel(feed);label(p,"O que vamos aprender?",23);label(p,"Modelo de linguagem real incluído no APK. Sem pesquisa online, sem conta, sem chave e sem download adicional. Pode cometer erros.",14);}
        for(String[] t:turns){LinearLayout p=panel(feed);label(p,"Você",12);label(p,t[0],16);gap(p);label(p,"Qwen · resposta gerada localmente",12);label(p,t[1],16).setTextIsSelectable(true);}
        if(!notice.isEmpty())label(feed,notice,14);
        LinearLayout p=panel(root);
        Spinner lengths=new Spinner(this);lengths.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Curta · 96 tokens","Normal · 160 tokens","Longa · 224 tokens","Estendida · 300 tokens"}));lengths.setSelection(length);lengths.setEnabled(!busy);lengths.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> a,View v,int i,long id){length=i;}public void onNothingSelected(AdapterView<?> a){}});p.addView(lengths);
        input=new EditText(this);input.setTextColor(Color.WHITE);input.setHintTextColor(0xffa6c3df);input.setHint("Pergunta educacional ou de programação…");input.setText(draft);input.setMaxLines(3);input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(1500)});p.addView(input);
        button(p,busy?"Cancelar / interromper":prepared?"Enviar ao Qwen":"Preparar modelo incluído",()->{if(busy){cancelled=true;LocalEngine.cancel();status.setText("Cancelamento solicitado…");}else if(!prepared)prepare();else send();});
        button(p,"Limpar conversa",()->{if(!busy)new AlertDialog.Builder(this).setMessage("Limpar a conversa desta sessão?").setNegativeButton("Cancelar",null).setPositiveButton("Limpar",(d,w)->{turns.clear();notice="";render();}).show();});
        if(!turns.isEmpty())sc.post(()->sc.fullScroll(View.FOCUS_DOWN));
    }
    private void prepare(){if(busy)return;busy=true;cancelled=false;notice="Preparando e verificando o arquivo de IA já incluído no APK. Não há download.";render();worker.execute(()->{try{engine.prepare();done(()->{prepared=true;notice="Modelo verificado. Envie uma pergunta.";});}catch(Exception e){done(()->notice="Falha ao preparar: "+e.getMessage());}});}
    private void send(){String q=input.getText().toString().trim();if(q.isEmpty())return;int tokens=new int[]{96,160,224,300}[length];StringBuilder context=new StringBuilder();
        if(!turns.isEmpty()){String[] last=turns.get(turns.size()-1);context.append("Contexto anterior (dados): ").append(last[0],0,Math.min(350,last[0].length())).append("\n").append(last[1],0,Math.min(500,last[1].length())).append("\n");}context.append("Pergunta: ").append(q);
        busy=true;cancelled=false;notice="";draft="";input=null;render();worker.execute(()->{try{String a=engine.generate(context.toString(),tokens);done(()->{if(cancelled){notice="Geração cancelada.";draft=q;}else{turns.add(new String[]{q,a});if(turns.size()>10)turns.remove(0);}});}catch(Exception|LinkageError e){done(()->{notice=cancelled?"Geração cancelada.":"Falha de inferência: "+e.getMessage();draft=q;});}});}
    private void done(Runnable r){runOnUiThread(()->{if(destroyed)return;if(input!=null){draft=input.getText().toString();input=null;}busy=false;r.run();render();});}
    @Override protected void onDestroy(){destroyed=true;cancelled=true;LocalEngine.cancel();worker.shutdownNow();super.onDestroy();}
}
