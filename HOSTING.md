# Opções avaliadas em 2026-12-11
- Computador/servidor próprio: pode executar OmniRoute e modelos open-weight, com recursos locais, energia e rede. Requer operador autorizado e moderação independente. Não há garantia de custo zero de infraestrutura.
- Render Free: 512 MB e 0.1 CPU, suspende após 15 minutos sem tráfego. Adequado apenas a pequenos gateways, insuficiente para OmniRoute completo e grandes modelos. https://render.com/docs/free https://render.com/docs/compute-plans
- Cloudflare Workers AI: franquia diária de 10.000 neurons, modelos e políticas variáveis. Não executa OmniRoute Node/SQLite como um servidor convencional. Não habilitado; elegibilidade e moderação não confirmadas. https://developers.cloudflare.com/workers-ai/platform/pricing/
- Hugging Face Spaces: CPU Basic sem custo por hora, mas criação de Spaces com compute exige plano pago segundo documentação atual. https://huggingface.co/docs/hub/main/en/spaces-overview
- OpenRouter e Gemini Developer API não habilitados devido a restrições de idade. Groq também não habilitado.
- GitHub Actions compila; não hospeda chatbot permanente.
Não há hospedagem provisionada nem inferência testada. Não use credenciais compartilhadas, APIs não oficiais ou métodos de contorno.
