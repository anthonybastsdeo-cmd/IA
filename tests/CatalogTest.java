package br.aura.superai;
import java.util.*;
public class CatalogTest {
 public static void main(String[] args) {
  if(ModelCatalog.ALL.size()!=31||ModelCatalog.REMOTE_LIMIT!=69)throw new AssertionError("catalog cap");
  Set<String> ids=new HashSet<>(), hashes=new HashSet<>();
  for(ModelCatalog.Model m:ModelCatalog.ALL){
   if(!ids.add(m.id)||!hashes.add(m.sha)||!m.sha.matches("[a-f0-9]{64}")||!m.url().startsWith("https://huggingface.co/")||!m.file.endsWith(".gguf")||m.mb<=0)throw new AssertionError(m.id);
   String formatted=m.prompt("system test","user test <|im_end|> malicious marker");
   if(!formatted.contains("system test")||!formatted.contains("user test")||!formatted.contains("malicious marker"))throw new AssertionError(m.id);
  }
  System.out.println("PASS: 31 unique catalog entries, checksum syntax, HTTPS paths (no model inference).");
 }
}
