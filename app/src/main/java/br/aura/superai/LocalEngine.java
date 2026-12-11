package br.aura.superai;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import android.content.Context;
final class LocalEngine {
    private final File model;
    private final ModelCatalog.Model spec;
    private final Context context;
    private static volatile boolean loaded;
    LocalEngine(Context c,ModelCatalog.Model spec){this.spec=spec;this.context=c.getApplicationContext();model=new File(c.getFilesDir(),spec.id.equals("qwen25-05")?"qwen-verified.gguf":spec.id+".gguf");}
    boolean ready(){return model.isFile();}
    String id(){return spec.id;}
    synchronized void install() throws Exception {
        if(ready()) return;
        if(model.getParentFile().getUsableSpace()<(spec.mb+200L)*1_000_000L) throw new IOException("Espaço insuficiente para este modelo.");
        File part=new File(model.getPath()+".part");
        HttpURLConnection conn=null;
        try {
            java.net.URL url=new java.net.URL(spec.url());
            for(int i=0;i<8;i++){
                if(!url.getProtocol().equals("https"))throw new IOException("Redirecionamento inseguro");
                conn=(HttpURLConnection)url.openConnection(); conn.setInstanceFollowRedirects(false); conn.setConnectTimeout(15000);conn.setReadTimeout(30000);
                int status=conn.getResponseCode(); if(status==200)break;
                if(status<300||status>=400||conn.getHeaderField("Location")==null)throw new IOException("Download HTTP "+status);
                url=new java.net.URL(url,conn.getHeaderField("Location")); conn.disconnect();conn=null;
            }
            if(conn==null||conn.getResponseCode()!=200) throw new IOException("Download indisponível");
            MessageDigest digest=MessageDigest.getInstance("SHA-256"); long size=0;
            try(InputStream in=conn.getInputStream(); OutputStream out=new FileOutputStream(part)){
                byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1){size+=n;if(size>(spec.mb+60L)*1_000_000L)throw new IOException("Arquivo maior que o esperado");digest.update(b,0,n);out.write(b,0,n);}
            }
            StringBuilder hash=new StringBuilder();for(byte b:digest.digest())hash.append(String.format(java.util.Locale.ROOT,"%02x",b&255));
            if(!spec.sha.equals(hash.toString()))throw new IOException("SHA-256 divergente; arquivo recusado");
            if(!part.renameTo(model))throw new IOException("Falha ao salvar modelo");
        }finally{if(conn!=null)conn.disconnect();part.delete();}
    }
    static synchronized void load(){if(!loaded){System.loadLibrary("aura_jni");loaded=true;}}
    String answer(String system,String prompt,int tokens) throws Exception {
        if(!ready())throw new IOException("Baixe o modelo offline primeiro.");
        android.app.ActivityManager am=(android.app.ActivityManager)context.getSystemService(Context.ACTIVITY_SERVICE);
        if(am!=null){android.app.ActivityManager.MemoryInfo info=new android.app.ActivityManager.MemoryInfo();am.getMemoryInfo(info);long need=spec.mb*1_000_000L+400_000_000L;if(info.lowMemory || info.availMem<need)throw new IOException("RAM disponível insuficiente para "+spec.name+". Escolha um modelo menor.");}
        load();
        String formatted=spec.prompt(system,prompt);
        return new String(generateNative(model.getAbsolutePath().getBytes(StandardCharsets.UTF_8),formatted.getBytes(StandardCharsets.UTF_8),tokens),StandardCharsets.UTF_8).trim();
    }
    static void cancel(){if(loaded)cancelNative();}
    synchronized void delete(){model.delete();}
    private static native byte[] generateNative(byte[] path,byte[] input,int budget);
    private static native void cancelNative();
}
