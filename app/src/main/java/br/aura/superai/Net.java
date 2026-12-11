package br.aura.superai;
import java.net.*;import java.io.*;import java.nio.charset.StandardCharsets;
import org.json.*;
final class Net {
    static JSONObject json(String url,String auth,JSONObject data)throws Exception{
        URL u=new URL(url);if(!"https".equals(u.getProtocol()))throw new IOException("HTTPS obrigatório");
        HttpURLConnection c=(HttpURLConnection)u.openConnection();c.setInstanceFollowRedirects(false);c.setConnectTimeout(12000);c.setReadTimeout(120000);c.setRequestProperty("User-Agent","AURA-Super-AI/1.3 (educational Android prototype)");c.setRequestProperty("Accept","application/json");
        if(auth!=null)c.setRequestProperty("Authorization",auth);
        try{if(data!=null){c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");try(OutputStream o=c.getOutputStream()){o.write(data.toString().getBytes(StandardCharsets.UTF_8));}}
            int status=c.getResponseCode();if(status!=200)throw new IOException("HTTP "+status);try(InputStream in=c.getInputStream()){return new JSONObject(read(in,1_500_000));}
        }finally{c.disconnect();}
    }
    static String read(InputStream in,int cap)throws IOException{ByteArrayOutputStream b=new ByteArrayOutputStream();byte[] a=new byte[4096];int n;while((n=in.read(a))!=-1){if(b.size()+n>cap)throw new IOException("Limite de tamanho atingido");b.write(a,0,n);}return b.toString("UTF-8");}
}
