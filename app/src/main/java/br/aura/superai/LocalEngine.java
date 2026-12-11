package br.aura.superai;
import android.content.Context;
import android.app.ActivityManager;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
final class LocalEngine {
    static final String NAME="Qwen 2.5 0.5B Instruct · Q4_K_M";
    static final String SHA="74a4da8c9fdbcd15bd1f6d01d621410d31c6fc00986f5eb687824e7b93d7a9db";
    private static final String ASSET="model.gguf";
    private final Context context;
    private final File model;
    private static volatile boolean loaded;
    LocalEngine(Context c){context=c.getApplicationContext();model=new File(c.getFilesDir(),"qwen25-embedded.gguf");}
    private String digest(InputStream in,OutputStream out)throws Exception{
        MessageDigest md=MessageDigest.getInstance("SHA-256");byte[] buf=new byte[65536];int n;long size=0;
        while((n=in.read(buf))!=-1){size+=n;if(size>600_000_000L)throw new IOException("Modelo maior que o esperado");md.update(buf,0,n);if(out!=null)out.write(buf,0,n);}
        StringBuilder h=new StringBuilder();for(byte b:md.digest())h.append(String.format(Locale.ROOT,"%02x",b&255));return h.toString();
    }
    synchronized void prepare()throws Exception {
        if(model.isFile()){try(InputStream in=new FileInputStream(model)){if(SHA.equals(digest(in,null)))return;}if(!model.delete())throw new IOException("Não foi possível substituir modelo inválido");}
        if(model.getParentFile().getUsableSpace()<600_000_000L)throw new IOException("Libere 600 MB para preparar o modelo incluído.");
        File part=new File(model.getPath()+".part");
        try{
            String hash;try(InputStream in=context.getAssets().open(ASSET);FileOutputStream out=new FileOutputStream(part)){hash=digest(in,out);out.getFD().sync();}
            if(!SHA.equals(hash))throw new IOException("SHA-256 do modelo incorporado inválido");
            if(!part.renameTo(model))throw new IOException("Falha ao preparar o arquivo local");
        }finally{part.delete();}
    }
    private static synchronized void load(){if(!loaded){System.loadLibrary("aura_jni");loaded=true;}}
    String generate(String user,int budget)throws Exception{
        if(!model.isFile())throw new IOException("Modelo ainda não preparado");
        ActivityManager am=(ActivityManager)context.getSystemService(Context.ACTIVITY_SERVICE);
        if(am!=null){ActivityManager.MemoryInfo info=new ActivityManager.MemoryInfo();am.getMemoryInfo(info);if(info.lowMemory||info.availMem<900_000_000L)throw new IOException("RAM disponível insuficiente. Feche outros aplicativos.");}
        load();
        String clean=user.replaceAll("<\\|[^<>]{1,80}\\|>","").replace("<s>","").replace("</s>","");
        String prompt="<|im_start|>system\n"+NeuralCore.POLICY+" Responda em português. Você é um modelo pequeno, educacional, sem acesso à internet. Não invente fatos, fontes ou capacidades.<|im_end|>\n<|im_start|>user\n"+clean+"<|im_end|>\n<|im_start|>assistant\n";
        String answer=new String(generateNative(model.getAbsolutePath().getBytes(StandardCharsets.UTF_8),prompt.getBytes(StandardCharsets.UTF_8),budget),StandardCharsets.UTF_8).trim();
        if(answer.isEmpty())throw new IOException("Resposta vazia do modelo");
        return answer;
    }
    static void cancel(){if(loaded)cancelNative();}
    private static native byte[] generateNative(byte[] path,byte[] input,int budget);
    private static native void cancelNative();
}
