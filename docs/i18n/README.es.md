# FrostGauge — Consola de Telemetría Dual y Tabla PT para HVAC/R

**FrostGauge** (`com.northfield.frostgauge`) es una consola de telemetría de campo de nivel comercial para técnicos de climatización y refrigeración (HVAC/R), desarrollada de forma nativa en Kotlin y Jetpack Compose.

## Capacidades principales
- **Motor PT NIST/ASHRAE 100 % offline (32 refrigerantes):** Compatible con mezclas A2L (`R-454B`, `R-32`, `R-454A`, `R-454C`, `R-455A`, `R-1234yf`, `R-1234ze(E)`), HFC (`R-410A`, `R-404A`, `R-407C`, `R-134a`, `R-448A`, `R-449A`), sustitutos de HCFC (`R-22`, `R-417A`, `R-438A`) y refrigerantes naturales (`R-290`, `R-600a`, `R-744`, `R-717`) con compensación de altitud.
- **Separación de deslizamiento burbuja/rocío en zeótropos:** Calcula automáticamente el recalentamiento desde el punto de rocío del vapor y el subenfriamiento desde el punto de burbuja del líquido.
- **Panel de diales de manómetro doble sincronizado:** Manómetros compuestos interactivos en Compose `Canvas` para aspiración y líquido con arco en vivo de diagnóstico de carga (`OPTIMAL`, `UNDERCHARGED`, `OVERCHARGED`, `RESTRICTION`, `LOW_LOAD`).
- **Superpoderes nativos de Android:** Widget de inicio Glance para acceso rápido a tablas PT fijadas y notificación persistente tipo HUD de servicio en azotea.
- **Partes de servicio y exportaciones:** Base de datos local Room con envío de texto plano para despacho, exportación CSV segura frente a fórmulas, copia/restauración JSON acotada e informes de inspección PDF con marca (Pro).
- **Funciones Cloud e IA Pro (opcionales):** Intérprete de placas de condensadora y códigos de fallo por foto con Gemini 2.5 Flash, más copia de seguridad multiinquilino con Firebase Auth y Cloud Firestore.

## Privacidad y permisos
El manómetro principal, la tabla PT y el registro de partes funcionan **100 % sin conexión**, sin anuncios ni registro obligatorio. La sincronización en la nube y el escaneo IA de placas solo se ejecutan cuando el usuario los activa explícitamente. Consulta [PRIVACY_POLICY.es.md](PRIVACY_POLICY.es.md).

## Desarrollador
Northfield Software LTD · 89 Queens Head Road, Birmingham, UK · `maanindersinghsidhu@gmail.com`
