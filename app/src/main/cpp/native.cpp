#include <jni.h>
#include <llama.h>
#include <vector>
#include <string>
#include <memory>
#include <mutex>
#include <atomic>
#include <algorithm>
#include <stdexcept>
static std::mutex lock;
static std::atomic<bool> cancelled{false};
static std::once_flag init;
static std::string bytes(JNIEnv* e,jbyteArray a) {
    std::string s(e->GetArrayLength(a),'\0'); e->GetByteArrayRegion(a,0,s.size(),reinterpret_cast<jbyte*>(s.data())); return s;
}
static void fail(JNIEnv* e,const char* msg){e->ThrowNew(e->FindClass("java/lang/IllegalStateException"),msg);}
extern "C" JNIEXPORT void JNICALL Java_br_aura_superai_LocalEngine_cancelNative(JNIEnv*,jclass){cancelled=true;}
extern "C" JNIEXPORT jbyteArray JNICALL Java_br_aura_superai_LocalEngine_generateNative(JNIEnv* e,jclass,jbyteArray path,jbyteArray input,jint budget){
    std::lock_guard<std::mutex> guard(lock); cancelled=false;
    try {
        std::call_once(init,[]{llama_backend_init();});
        auto mp=llama_model_default_params(); mp.n_gpu_layers=0; mp.use_mmap=true;
        std::unique_ptr<llama_model,decltype(&llama_model_free)> model(llama_model_load_from_file(bytes(e,path).c_str(),mp),llama_model_free);
        if(!model) throw std::runtime_error("Falha ao carregar GGUF");
        auto cp=llama_context_default_params(); cp.n_ctx=1536; cp.n_batch=128; cp.n_ubatch=128; cp.n_threads=3; cp.n_threads_batch=3;
        std::unique_ptr<llama_context,decltype(&llama_free)> ctx(llama_init_from_model(model.get(),cp),llama_free);
        if(!ctx) throw std::runtime_error("RAM insuficiente ou contexto indisponivel");
        auto vocab=llama_model_get_vocab(model.get()); auto text=bytes(e,input);
        std::vector<llama_token> tokens(1536); int n=llama_tokenize(vocab,text.data(),text.size(),tokens.data(),tokens.size(),true,true);
        if(n<=0||n>1200) throw std::runtime_error("Contexto excedido: reduza a mensagem ou documentos");
        for(int i=0;i<n;i+=128){ if(cancelled) throw std::runtime_error("Cancelado"); if(llama_decode(ctx.get(),llama_batch_get_one(tokens.data()+i,std::min(128,n-i)))!=0) throw std::runtime_error("Falha na inferencia"); }
        std::unique_ptr<llama_sampler,decltype(&llama_sampler_free)> sampler(llama_sampler_chain_init(llama_sampler_chain_default_params()),llama_sampler_free);
        llama_sampler_chain_add(sampler.get(),llama_sampler_init_top_k(40));
        llama_sampler_chain_add(sampler.get(),llama_sampler_init_top_p(0.9f,1));
        llama_sampler_chain_add(sampler.get(),llama_sampler_init_temp(0.65f));
        llama_sampler_chain_add(sampler.get(),llama_sampler_init_dist(LLAMA_DEFAULT_SEED));
        std::string out; int max=std::min<int>(std::max(1,budget),1536-n-1);
        for(int i=0;i<max;i++){
            if(cancelled) throw std::runtime_error("Cancelado");
            llama_token t=llama_sampler_sample(sampler.get(),ctx.get(),-1);
            if(llama_vocab_is_eog(vocab,t)) break;
            char piece[512]; int k=llama_token_to_piece(vocab,t,piece,sizeof(piece),0,false);
            if(k>0) out.append(piece,k);
            if(llama_decode(ctx.get(),llama_batch_get_one(&t,1))!=0) break;
        }
        if(out.empty()) throw std::runtime_error("Modelo nao produziu texto");
        auto a=e->NewByteArray(out.size()); e->SetByteArrayRegion(a,0,out.size(),reinterpret_cast<const jbyte*>(out.data())); return a;
    } catch(const std::exception& ex){ fail(e,ex.what()); return nullptr; }
}
