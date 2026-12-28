# Política de Privacidad — FrostGauge

**Fecha de entrada en vigor:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contacto:** `maanindersinghsidhu@gmail.com`  
**Política alojada:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#frostgauge

## 1. Arquitectura prioritariamente offline
FrostGauge realiza todos los cálculos de presión-temperatura (PT) de refrigerantes, recalentamiento, subenfriamiento y diagnóstico de carga de forma local en tu dispositivo. No necesitas crear una cuenta ni conectarte a internet para usar la consola de manómetro doble, la tabla PT, el widget Glance ni el registro local de partes de servicio.

## 2. Datos almacenados localmente
Las lecturas de servicio, etiquetas de equipos, unidades preferidas (`°F / PSIG` o `°C / bar`), altitud del sitio y refrigerantes favoritos se almacenan localmente en tu dispositivo mediante Android Room y DataStore Preferences.

## 3. Sincronización en la nube e inicio de sesión con Google opcionales (Pro)
Si eliges iniciar sesión con Google en Ajustes para activar la copia de seguridad en la nube entre dispositivos, FrostGauge autentica mediante Google Credential Manager y Firebase Identity Platform (`tenantId: frostgauge-63lfy`) y guarda únicamente tus partes de servicio sincronizados, equipos y preferencias de la aplicación en tu ruta privada de Cloud Firestore (`/users/{uid}/...`).

## 4. Intérprete IA de placas de características opcional (Pro)
Cuando pulsas explícitamente **Elegir foto de placa** en el Intérprete IA de placas, la imagen seleccionada se envía mediante Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para extraer fabricante, modelo, subenfriamiento objetivo, código de refrigerante y notas de reparación. Las imágenes no se venden ni se utilizan con fines publicitarios.

## 5. Compras y anuncios
FrostGauge muestra **cero anuncios de terceros** y **cero SDK de seguimiento publicitario**. Las suscripciones Pro y licencias vitalicias se procesan exclusivamente mediante Google Play Billing.

## 6. Eliminación de datos
Puedes eliminar los partes y equipos locales en cualquier momento desde la aplicación o borrando el almacenamiento de la app. Para solicitar la eliminación de registros sincronizados opcionalmente en la nube, escribe a `maanindersinghsidhu@gmail.com`.
