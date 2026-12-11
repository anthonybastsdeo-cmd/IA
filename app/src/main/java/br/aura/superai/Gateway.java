package br.aura.superai;
import java.util.*;import java.io.IOException;import org.json.*;
final class Gateway {
    private final String base=BuildConfig.GATEWAY.replaceAll("/+$","");private volatile String auth;
    boolean configured(){return !base.isEmpty();}boolean signedIn(){return auth!=null;}void logout(){auth=null;}
    List<NeuralCore.Engine> login(String user,String password)throws Exception{
        if(!configured())throw new IOException("Servidor ainda não provisionado.");
        if(user.isEmpty()||user.contains(":")||password.isEmpty())throw new IOException("Conta inválida.");
        String a="Basic "+android.util.Base64.encodeToString((user+":"+password).getBytes(java.nio.charset.StandardCharsets.UTF_8),android.util.Base64.NO_WRAP);
        auth=null;List<NeuralCore.Engine> models=list(a);auth=a;return models;
    }
    List<NeuralCore.Engine> engines()throws Exception{if(auth==null)return Collections.emptyList();return list(auth);}
    private List<NeuralCore.Engine> list(String credential)throws Exception{
        JSONArray models=Net.json(base+"/v1/models",credential,null).getJSONArray("data");List<NeuralCore.Engine> out=new ArrayList<>();Set<String> seen=new HashSet<>();
        for(int i=0;i<Math.min(100,models.length());i++){JSONObject m=models.getJSONObject(i);if(!m.optBoolean("zero_cost",false)||!m.optBoolean("teen_eligible",false))continue;String id=m.getString("id");if(!seen.add(id))continue;
            out.add(new NeuralCore.Engine(){public String id(){return id;}public String generate(String system,String prompt,int tokens)throws Exception{
                JSONObject req=new JSONObject().put("model",id).put("system",system).put("prompt",prompt).put("max_tokens",tokens);
                JSONObject res=Net.json(base+"/v1/generate",credential,req);if(!id.equals(res.getString("model")))throw new IOException("Modelo divergente");return res.getString("text");}});
        }return out;
    }
}
