# Política de Privacidade — FrostGauge

**Data de vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contato:** `maanindersinghsidhu@gmail.com`  
**Política hospedada:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#frostgauge

## 1. Arquitetura offline-first
O FrostGauge realiza todos os cálculos de pressão-temperatura (PT) de refrigerantes, superaquecimento, sub-resfriamento e diagnóstico de carga localmente no seu dispositivo. Você não precisa criar conta nem conectar-se à internet para usar o Console de Manifold Duplo, a Tabela PT, o Widget Glance ou o registro local de Ordens de Serviço.

## 2. Dados armazenados localmente
Leituras de serviço, tags de equipamentos, unidades preferidas (`°F / PSIG` ou `°C / bar`), altitude do local e fluidos favoritos são armazenados localmente no seu dispositivo usando Android Room e DataStore Preferences.

## 3. Sincronização na nuvem e login com Google opcionais (Pro)
Se você optar por entrar com o Google em Ajustes para ativar o backup na nuvem entre dispositivos, o FrostGauge autentica por meio do Google Credential Manager e do Firebase Identity Platform (`tenantId: frostgauge-63lfy`) e armazena apenas suas ordens de serviço sincronizadas, equipamentos e preferências do aplicativo no seu caminho privado do Cloud Firestore (`/users/{uid}/...`).

## 4. Leitor IA de placas opcional (Pro)
Quando você toca explicitamente em **Escolher foto da placa** no Leitor IA de placas, a imagem selecionada é enviada via Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para extrair fabricante, modelo, sub-resfriamento alvo, código do fluido refrigerante e observações de reparo. As imagens não são vendidas nem usadas para publicidade.

## 5. Compras e anúncios
O FrostGauge exibe **zero anúncios de terceiros** e **zero SDKs de rastreamento publicitário**. Assinaturas Pro e desbloqueios vitalícios são processados exclusivamente pelo Google Play Billing.

## 6. Exclusão de dados
Você pode excluir ordens e equipamentos locais a qualquer momento dentro do aplicativo ou limpando o armazenamento do app. Para solicitar a exclusão de registros sincronizados opcionalmente na nuvem, envie um e-mail para `maanindersinghsidhu@gmail.com`.
