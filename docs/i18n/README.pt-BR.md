# FrostGauge — Console de Telemetria de Manifold Duplo & Tabela PT HVAC/R

**FrostGauge** (`com.northfield.frostgauge`) é um console de telemetria de campo de nível comercial para técnicos de HVAC/R, desenvolvido nativamente em Kotlin e Jetpack Compose.

## Principais recursos
- **Motor PT NIST/ASHRAE 100% offline (32 fluidos refrigerantes):** Compatível com misturas A2L (`R-454B`, `R-32`, `R-454A`, `R-454C`, `R-455A`, `R-1234yf`, `R-1234ze(E)`), HFCs (`R-410A`, `R-404A`, `R-407C`, `R-134a`, `R-448A`, `R-449A`), substitutos de HCFC (`R-22`, `R-417A`, `R-438A`) e naturais (`R-290`, `R-600a`, `R-744`, `R-717`) com compensação de altitude.
- **Separação de glide bolha/orvalho em misturas zeotrópicas:** Calcula automaticamente o superaquecimento a partir do ponto de orvalho do vapor e o sub-resfriamento a partir do ponto de bolha do líquido.
- **Painel sincronizado de manifold duplo:** Manômetros compostos interativos em Compose `Canvas` para sucção e líquido com arco ao vivo de diagnóstico da carga (`OPTIMAL`, `UNDERCHARGED`, `OVERCHARGED`, `RESTRICTION`, `LOW_LOAD`).
- **Recursos nativos do Android:** Widget Glance na tela inicial para ajuste rápido de PT fixado e notificação persistente HUD de serviço em cobertura.
- **Ordens de serviço e exportações:** Banco de dados local Room com compartilhamento em texto simples para despacho, exportação CSV protegida contra fórmulas, backup/restauração JSON com limite seguro e relatórios de inspeção em PDF personalizados (Pro).
- **Recursos Cloud e IA Pro (opcionais):** Leitor por foto de placas de condensadora e códigos de falha com Gemini 2.5 Flash, além de backup multilocatário com Firebase Auth e Cloud Firestore.

## Privacidade e permissões
O manifold principal, a tabela PT e o registro de ordens funcionam **100% offline**, sem anúncios e sem login obrigatório. A sincronização na nuvem e a leitura de placas por IA só rodam quando acionadas explicitamente pelo usuário. Consulte [PRIVACY_POLICY.pt-BR.md](PRIVACY_POLICY.pt-BR.md).

## Desenvolvedor
Northfield Software LTD · 89 Queens Head Road, Birmingham, UK · `maanindersinghsidhu@gmail.com`
