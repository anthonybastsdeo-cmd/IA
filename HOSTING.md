# Opções avaliadas em 2026-12-11
- Computador/servidor próprio: pode executar OmniRoute e modelos open-weight, com recursos locais, energia e rede. Requer operador autorizado e moderação independente. Não há garantia de custo zero de infraestrutura.
- Render Free: 512 MB e 0.1 CPU, suspende após 15 minutos sem tráfego. Adequado apenas a pequenos gateways, insuficiente para OmniRoute completo e grandes modelos. https://render.com/docs/free https://render.com/docs/compute-plans
- Cloudflare Workers AI: franquia diária de 10.000 neurons, modelos e políticas variáveis. Não executa OmniRoute Node/SQLite como um servidor convencional. Não habilitado; elegibilidade e moderação não confirmadas. https://developers.cloudflare.com/workers-ai/platform/pricing/
- Hugging Face Spaces: CPU Basic sem custo por hora, mas criação de Spaces com compute exige plano pago segundo documentação atual. https://huggingface.co/docs/hub/main/en/spaces-overview
- OpenRouter e Gemini Developer API não habilitados devido a restrições de idade. Groq também não habilitado.
- GitHub Actions compila; não hospeda chatbot permanente.
Não há hospedagem provisionada nem inferência testada. Não use credenciais compartilhadas, APIs não oficiais ou métodos de contorno.

## Cenário confirmado: somente celular, sem downloads de pesos
O Android continuará como cliente HTTPS leve. Não será necessário computador do usuário. O serviço de inferência, o roteador e a moderação precisam existir numa infraestrutura externa autorizada.

A documentação atual do OmniRoute sugere 2 GB de RAM para o roteador em uso leve: https://github.com/cheaper-inference/OmniRoute/wiki/Self-Host-Guide
O plano gratuito Render não atende esse dimensionamento. Workers AI possui franquia limitada, mas alguns modelos exigem plano pago e a plataforma não substitui diretamente um servidor Node/SQLite: https://developers.cloudflare.com/changelog/post/2026-07-28-models-require-workers-paid/
A página atual do Hugging Face informa que usuários Free precisam adquirir créditos ou fazer upgrade para usar Inference Providers: https://huggingface.co/docs/inference-providers/main/pricing

## Critérios obrigatórios para liberar a primeira IA
- Infraestrutura externa de operador autorizado, com termos compatíveis também com a idade dos usuários finais.
- Nenhuma cobrança automática, nenhuma chave no APK, nenhuma conta emprestada ou contorno de restrição.
- Moderação independente de entrada e saída, com testes apropriados para adolescentes.
- Rota explícita, licença revisada, confirmação de disponibilidade e ausência de fallback pago.
- Diagnóstico do servidor com server/preflight.py, HTTPS válido e teste de inferência real antes de anunciar funcionamento.
- Somente após aprovação: configurar AURA_GATEWAY com a URL pública HTTPS, não com credenciais, e compilar novamente.

Estado: bloqueado por falta de infraestrutura, não pelo aparelho Android. Nenhum provedor novo foi ativado. Não há opção de custo zero permanente, elegível e operacional confirmada.
