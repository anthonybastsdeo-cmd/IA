package br.aura.superai;
import java.util.*;
final class ModelCatalog {
    static final class Model {
        final String id,name,repo,file,sha,template,role; final int mb;
        Model(String id,String name,String repo,String file,String sha,int mb,String template,String role){this.id=id;this.name=name;this.repo=repo;this.file=file;this.sha=sha;this.mb=mb;this.template=template;this.role=role;}
        String url(){return "https://huggingface.co/"+repo+"/resolve/main/"+file;}
        String prompt(String system,String user){
            String s=clean(system),u=clean(user);
            if(template.equals("llama3"))return "<|start_header_id|>system<|end_header_id|>\n\n"+s+"<|eot_id|><|start_header_id|>user<|end_header_id|>\n\n"+u+"<|eot_id|><|start_header_id|>assistant<|end_header_id|>\n\n";
            if(template.equals("gemma"))return "<start_of_turn>user\n"+s+"\n\n"+u+"<end_of_turn>\n<start_of_turn>model\n";
            if(template.equals("deepseek"))return "<｜User｜>"+s+"\n\n"+u+"<｜Assistant｜>";
            if(template.equals("phi"))return "<|system|>\n"+s+"<|end|>\n<|user|>\n"+u+"<|end|>\n<|assistant|>\n";
            if(template.equals("danube"))return "<|prompt|>"+s+"\n\n"+u+"</s><|answer|>";
            if(template.equals("zephyr"))return "<|system|>\n"+s+"</s>\n<|user|>\n"+u+"</s>\n<|assistant|>\n";
            if(template.equals("granite"))return "<|start_of_role|>system<|end_of_role|>"+s+"<|end_of_text|>\n<|start_of_role|>user<|end_of_role|>"+u+"<|end_of_text|>\n<|start_of_role|>assistant<|end_of_role|>";
            return "<|im_start|>system\n"+s+"<|im_end|>\n<|im_start|>user\n"+u+"<|im_end|>\n<|im_start|>assistant\n";
        }
        private String clean(String s){return s.replaceAll("<\\|[^<>]{1,80}\\|>","").replace("</s>","").replace("<s>","").replace("<start_of_turn>","").replace("<end_of_turn>","").replaceAll("<｜[^<>]{1,80}｜>","");}
    }
    static final List<Model> ALL=Collections.unmodifiableList(Arrays.asList(
        new Model("qwen25-05","Qwen2.5 0.5B Instruct","Qwen/Qwen2.5-0.5B-Instruct-GGUF","qwen2.5-0.5b-instruct-q4_k_m.gguf","74a4da8c9fdbcd15bd1f6d01d621410d31c6fc00986f5eb687824e7b93d7a9db",491,"chatml","Geral"),
        new Model("qwen25-15","Qwen2.5 1.5B Instruct","Qwen/Qwen2.5-1.5B-Instruct-GGUF","qwen2.5-1.5b-instruct-q4_k_m.gguf","6a1a2eb6d15622bf3c96857206351ba97e1af16c30d7a74ee38970e434e9407e",1120,"chatml","Geral / português"),
        new Model("qwen25-coder-05","Qwen2.5 Coder 0.5B Instruct","Qwen/Qwen2.5-Coder-0.5B-Instruct-GGUF","qwen2.5-coder-0.5b-instruct-q4_k_m.gguf","1d9614638d18024d0fbb36575a15f1302a3adf044df10345688ec4f6e1c4ff32",491,"chatml","Programação"),
        new Model("qwen25-coder-15","Qwen2.5 Coder 1.5B Instruct","Qwen/Qwen2.5-Coder-1.5B-Instruct-GGUF","qwen2.5-coder-1.5b-instruct-q4_k_m.gguf","cc324af070c2ecbfd324a30884d2f951a7ff756aba85cb811a6ec436933bb046",1120,"chatml","Programação"),
        new Model("qwen2-05","Qwen2 0.5B Instruct","Qwen/Qwen2-0.5B-Instruct-GGUF","qwen2-0_5b-instruct-q4_k_m.gguf","f0a42bb979ca62b5e61f3bf924ab4b6a40aa091825ee7dcb4039949980ab81a8",398,"chatml","Geral"),
        new Model("qwen2-15","Qwen2 1.5B Instruct","Qwen/Qwen2-1.5B-Instruct-GGUF","qwen2-1_5b-instruct-q4_k_m.gguf","f521a15453fd7f820e8467f4a307c99e44f5ab9cc24273d2fe67cd7cb1288f05",986,"chatml","Geral"),
        new Model("smol2-135","SmolLM2 135M Instruct","bartowski/SmolLM2-135M-Instruct-GGUF","SmolLM2-135M-Instruct-Q4_K_M.gguf","2e8040ceae7815abe0dcb3540b9995eaa1fa0d2ca9e797d0a635ae4433c68c2d",105,"chatml","Leve / inglês"),
        new Model("smol2-360","SmolLM2 360M Instruct","bartowski/SmolLM2-360M-Instruct-GGUF","SmolLM2-360M-Instruct-Q4_K_M.gguf","2fa3f013dcdd7b99f9b237717fa0b12d75bbb89984cc1274be1471a465bac9c2",271,"chatml","Leve / inglês"),
        new Model("smol2-17","SmolLM2 1.7B Instruct","bartowski/SmolLM2-1.7B-Instruct-GGUF","SmolLM2-1.7B-Instruct-Q4_K_M.gguf","77665ea4815999596525c636fbeb56ba8b080b46ae85efef4f0d986a139834d7",1060,"chatml","Geral / inglês"),
        new Model("tinyllama-11","TinyLlama 1.1B Chat","TheBloke/TinyLlama-1.1B-Chat-v1.0-GGUF","tinyllama-1.1b-chat-v1.0.Q4_K_M.gguf","9fecc3b3cd76bba89d504f29b616eedf7da85b96540e490ca5824d3f7d2776a0",669,"zephyr","Conversa / inglês"),
        new Model("granite31-2","Granite 3.1 2B Instruct","bartowski/granite-3.1-2b-instruct-GGUF","granite-3.1-2b-instruct-Q4_K_M.gguf","774269c82fde2720ea18dcf457fb5bd028fe096139a0735f4ad59c0a270cfc9c",1550,"granite","Análise / experimental"),
        new Model("llama32-1","Llama 3.2 1B Instruct","bartowski/Llama-3.2-1B-Instruct-GGUF","Llama-3.2-1B-Instruct-Q4_K_M.gguf","6f85a640a97cf2bf5b8e764087b1e83da0fdb51d7c9fab7d0fece9385611df83",808,"llama3","Geral"),
        new Model("llama32-3","Llama 3.2 3B Instruct","bartowski/Llama-3.2-3B-Instruct-GGUF","Llama-3.2-3B-Instruct-Q4_K_M.gguf","6c1a2b41161032677be168d354123594c0e6e67d2b9227c84f296ad037c728ff",2020,"llama3","Geral"),
        new Model("gemma3-1","Gemma 3 1B IT","bartowski/google_gemma-3-1b-it-GGUF","google_gemma-3-1b-it-Q4_K_M.gguf","12bf0fff8815d5f73a3c9b586bd8fee8e7b248c935de70dec367679873d0f29d",806,"gemma","Geral"),
        new Model("gemma2-2","Gemma 2 2B IT","bartowski/gemma-2-2b-it-GGUF","gemma-2-2b-it-Q4_K_M.gguf","e0aee85060f168f0f2d8473d7ea41ce2f3230c1bc1374847505ea599288a7787",1710,"gemma","Geral"),
        new Model("deepseek-r1-15","DeepSeek R1 Distill Qwen 1.5B","bartowski/DeepSeek-R1-Distill-Qwen-1.5B-GGUF","DeepSeek-R1-Distill-Qwen-1.5B-Q4_K_M.gguf","1741e5b2d062b07acf048bf0d2c514dadf2a48f94e2b4aa0cfe069af3838ee2f",1120,"deepseek","Raciocínio"),
        new Model("phi35-mini","Phi 3.5 Mini Instruct","bartowski/Phi-3.5-mini-instruct-GGUF","Phi-3.5-mini-instruct-Q4_K_M.gguf","e4165e3a71af97f1b4820da61079826d8752a2088e313af0c7d346796c38eff5",2390,"phi","Análise"),
        new Model("phi3-mini","Phi 3 Mini 4K Instruct","bartowski/Phi-3-mini-4k-instruct-GGUF","Phi-3-mini-4k-instruct-Q4_K_M.gguf","28a89b4ddb5766355f24e362ae4078b4c35b9ca9568df5fc9e6d9aeee4dee834",2390,"phi","Análise"),
        new Model("granite30-2","Granite 3.0 2B Instruct","bartowski/granite-3.0-2b-instruct-GGUF","granite-3.0-2b-instruct-Q4_K_M.gguf","06e5f1fdb176a2d79a2f33febfbbd521935fc0c00573326e91439b7d21e89df0",1600,"granite","Análise"),
        new Model("qwen25-math-15","Qwen2.5 Math 1.5B Instruct","second-state/Qwen2.5-Math-1.5B-Instruct-GGUF","Qwen2.5-Math-1.5B-Instruct-Q4_K_M.gguf","336d6f6973034fea14fae3164649dd8d81fb1df06dee3aa12de26cfb04715759",986,"chatml","Matemática"),
        new Model("danube3-05","H2O Danube3 500M Chat","h2oai/h2o-danube3-500m-chat-GGUF","h2o-danube3-500m-chat-Q4_K_M.gguf","021f78849c5670ecb2aa4cd7c5972eee0a3c9e41e33e5902c408a2ab989f0b43",318,"danube","Leve / inglês"),
        new Model("danube2-18","H2O Danube2 1.8B Chat","h2oai/h2o-danube2-1.8b-chat-GGUF","h2o-danube2-1.8b-chat-Q4_K_M.gguf","6a303ee6b94a961aa43e48eb11629e933c4438fae5e6db336318a5d33fe57d79",1110,"danube","Conversa"),
        new Model("qwen25-3","Qwen2.5 3B Instruct","bartowski/Qwen2.5-3B-Instruct-GGUF","Qwen2.5-3B-Instruct-Q4_K_M.gguf","9c9f56a391a3abbd5b89d0245bf6106081bcc3173119d4229235dd9d23253f94",1930,"chatml","Geral"),
        new Model("qwen25-coder-3","Qwen2.5 Coder 3B Instruct","bartowski/Qwen2.5-Coder-3B-Instruct-GGUF","Qwen2.5-Coder-3B-Instruct-Q4_K_M.gguf","3da3afe6cf5c674ac195803ea0dd6fee7e1c228c2105c1ce8c66890d1d4ab460",1930,"chatml","Programação"),
        new Model("smol1-135","SmolLM 135M Instruct","QuantFactory/SmolLM-135M-Instruct-GGUF","SmolLM-135M-Instruct.Q4_K_M.gguf","4e5042ffdf8aa6edb75f2b13177c124a01f411bc7289f9aa14be16b47acac5bb",105,"chatml","Leve / inglês"),
        new Model("smol1-360","SmolLM 360M Instruct","QuantFactory/SmolLM-360M-Instruct-GGUF","SmolLM-360M-Instruct.Q4_K_M.gguf","fd79fcc50efb894263107488c7b505ee16dfaccd86c4f8f50c057480e1e9fec5",271,"chatml","Leve / inglês"),
        new Model("smol1-17","SmolLM 1.7B Instruct","QuantFactory/SmolLM-1.7B-Instruct-GGUF","SmolLM-1.7B-Instruct.Q4_K_M.gguf","52a9bcf227bbb50c0235e5e0c66641981bb7f63096e62a2dc42297ecb57c47d3",1060,"chatml","Geral"),
        new Model("danube3-4","H2O Danube3 4B Chat","h2oai/h2o-danube3-4b-chat-GGUF","h2o-danube3-4b-chat-Q4_K_M.gguf","74abba3fd4abed59f35c3b093a08d7705039976f6ace4b6428071acf2c4ccd53",2390,"danube","Conversa"),
        new Model("gemma3-4","Gemma 3 4B IT (texto)","bartowski/google_gemma-3-4b-it-GGUF","google_gemma-3-4b-it-Q4_K_M.gguf","4996030242583a40aa151ff93f49ed787ac8c25e4120c3ae4588b2e2a7d1ae94",2490,"gemma","Geral"),
        new Model("qwen15-05","Qwen1.5 0.5B Chat","Qwen/Qwen1.5-0.5B-Chat-GGUF","qwen1_5-0_5b-chat-q4_k_m.gguf","92916b71d32f5afea48fb7383e3b48c5b1c111f5a59f0b83c764ea1d07fe1a3a",407,"chatml","Geral / licença pesquisa"),
        new Model("qwen15-18","Qwen1.5 1.8B Chat","Qwen/Qwen1.5-1.8B-Chat-GGUF","qwen1_5-1_8b-chat-q4_k_m.gguf","702e983c77883426806a2af75d34ab3e462e1b822f9dc23b49e02280c24b2b18",1220,"chatml","Geral / licença pesquisa")
    ));
    static final int REMOTE_LIMIT=100-ALL.size();
}
