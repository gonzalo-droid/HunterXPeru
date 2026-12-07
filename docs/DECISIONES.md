# Decisiones y verificaciones

Registro de lo que se verificó contra la API real y de las decisiones que cambian o precisan
`docs/kmp-migration/`. La más reciente va arriba.

## 2026-12-07 · Pedido de reseña en la tienda

### D45. Reseña nativa al guardar el 3.er cartel
- Las fichas tienen 0 calificaciones en Play y 1 en App Store (evaluación ASO del 2026-12-05). Se usa la ventana
  nativa: Play In-App Review (`com.google.android.play:review`) y `SKStoreReviewController.requestReviewInScene`.
  Nada de pregunta previa ("¿te gusta?") ni premio por calificar: Apple lo prohíbe y Google lo desaconseja.
- Cuándo (`ReviewPolicy`): al guardar desde la Ficha, con 3 carteles guardados (los que hay, no los toques: guardar
  y quitar el mismo no suma), 2 días desde la primera apertura (se anota al arrancar; quien actualiza desde la 2.0.3
  empieza a contar ahí), sin anuncio bonificado en la sesión y como mucho una vez cada 120 días. Se pide 1 s después
  del aviso "Guardado", y recién al pedirla se anota (si se sale antes de la Ficha, no se pierde el turno).
- "Sesión" = mientras viva el proceso; en Android puede durar días. Se acepta: solo retrasa el pedido.
- No se pide al compartir: compartir pasa por el anuncio bonificado (D33) y saca a la persona de la app.
- La tienda decide si la muestra y no avisa: se anota "pedida", no "mostrada". Apple la muestra como mucho 3 veces
  al año; en TestFlight nunca, en debug siempre. En Android solo aparece con la app instalada desde Play.
- Los números son criterio, no datos: revisarlos cuando haya calificaciones que medir.

## 2026-11-30 · Avisos de Play: fuentes y metadatos

### D44. Todas las fuentes enlazadas y capturas de Play sin estrellas, montos ni puestos
- Play objetó dos cosas en es-419: la descripción citaba solo recompensas.pe (afirmaciones engañosas) y la captura
  03 (metadatos, "testimonios"). Play no dice qué elemento de la 03 falló; la hipótesis es el sello `S ★★★★`
  ampliado junto a un rostro, que parece una reseña.
- Fuentes: Ajustes suma el D. S. N.º 097-2025-PCM, la pantalla del régimen abre el decreto en El Peruano (antes, la
  portada de recompensas.pe) y `SourceNote` enlaza recompensas.pe y gob.pe/mininter en Inicio, Ficha y Sobre.
- Capturas de Play: `guion-play.json` + `capturas/android-2.0.3/`. iOS sigue con `guion.json`. Las de Play
  anteriores quedan en `salida/play-2026-11-19/`. La 03 y la 05 usan `wm density` mayor para que el puesto y
  "Califica la app" queden fuera del encuadre; las capturas no se retocan.
- Descripción de la ficha: `docs/tienda-capturas/descripcion-play.md`.

## 2026-11-26 · Versión mínima del padrón

### D43. El manifest puede pedir un build mínimo y la app avisa "Actualiza la app"
- El manifest ya llevaba `schema`: un build que no entiende el esquema nuevo se queda con el padrón anterior. Pero
  callado, con datos cada vez más viejos (auditoría UPD-01, UPD-02).
- Ahora el manifest lleva `minAppVersionCode` (`MIN_APP_VERSION_CODE` en `sync/sync_requisitoriados.py`, hoy 0).
  `PadronStore.updateRequired` se enciende si es mayor que `AppInfo.VERSION_CODE` (generado desde el catálogo), y
  `App()` muestra `UpdateRequiredScreen` con "Ir a la tienda" (`ExternalActions.openStorePage`).
- Se lee antes de validar el esquema, porque un esquema nuevo es justo el caso a avisar. Sin red no se sabe y la
  app sigue normal. El aviso no se guarda: tras reabrir vuelve en la siguiente consulta (cada 6 h).
- Al cambiar el formato de forma incompatible: subir `SCHEMA` y `MIN_APP_VERSION_CODE` juntos, después de publicar
  el build que entiende el esquema nuevo.



### D42. recompensas.pe y gob.pe/mininter se abren en Custom Tabs / SFSafariViewController
- Antes (D34, D36) se abrían en el WebView interno con JavaScript y DOM storage, porque recompensas.pe es Angular.
  Era el único caso de contenido ajeno con JavaScript dentro de la app (auditoría LNK-01, LNK-02).
- Ahora `ExternalActions.openInAppBrowser`: Custom Tabs en Android (intent con el extra de sesión, sin agregar
  `androidx.browser`; si no hay navegador compatible, abre el normal) y `SFSafariViewController` en iOS. No sale de
  la app, muestra la URL real y usa el motor del navegador.
- El WebView queda solo para privacidad y términos, siempre sin JavaScript (`LegalPage` pierde `SOURCE` y
  `MININTER`, y `PlatformWebView` el parámetro `javaScript`).
- Play (D36) pide enlaces visibles a las fuentes: siguen en Ajustes con la URL a la vista. Si una revisión objeta
  el navegador in-app, volver al WebView solo para esas dos.



### D41. Se respaldan los guardados y los ajustes, nada más
- Antes: `allowBackup="true"` sin reglas, así que Android respaldaba todo sin que se hubiera decidido (auditoría
  PRIV-01).
- Ahora `data_extraction_rules.xml` (Android 12+) y `backup_rules.xml` (11 o menos) incluyen solo la base
  `cazadores.db` (guardados + caché del padrón) y `cazadores.preferences_pb` (onboarding y tema), en la copia en la
  nube y en la transferencia a un teléfono nuevo. La caché (imagen temporal de compartir) queda fuera.
- Por qué los guardados sí: son carteles públicos que el usuario eligió; perderlos al cambiar de teléfono sería
  peor. La caché del padrón viaja con la base; al abrir, `PadronStore` compara la versión y la actualiza.
- La política de privacidad debe mencionar que los guardados entran en la copia de Google si el usuario la tiene
  activa.
- D40 queda reservado para el iPad (revertido de la 2.0.3, ver PENDIENTES).

## 2026-11-25 · Ramas y versiones

### D39. `main` solo tiene versiones publicadas; cada versión se arma en `release/X.Y.Z`
- **`main`:** solo lo que está en las tiendas. Cada merge a `main` es una versión publicada y lleva el tag
  `vX.Y.Z`. Nadie trabaja ni hace PRs directo a `main`.
- **`release/X.Y.Z`:** la candidata. Se crea desde `main` y su primer commit sube la versión
  (`chore: bump version to X.Y.Z (N)`: catálogo y `Config.xcconfig`; `checkIosVersion` lo verifica).
  Todos los PRs de trabajo apuntan aquí. Los builds de TestFlight y de prueba interna salen de esta rama;
  si hace falta otro build, solo sube el número de build. Se abre una sola release a la vez.
- **Cierre:** con todo probado, PR `release/X.Y.Z` → `main` con merge normal (sin squash, para que `main`
  y la release compartan historia), tag `vX.Y.Z` y subida a las tiendas. Después se borra la rama.
- **Ramas de trabajo:** `feature/…`, `fix/…`, `chore/…` salen de la release abierta y vuelven a ella por PR
  (squash permitido). Las ramas `feat/…` anteriores a esta decisión se dejan como están.
- **`hotfix/…`:** para un error urgente en la versión publicada. Sale de `main`, se crea
  `release/X.Y.(Z+1)` desde `main` y el hotfix va por PR a esa release, que se cierra como cualquier otra.
  Si había otra release abierta, después se hace merge de `main` en ella para no perder el arreglo.
- **Versión:** la misma en Android e iOS. Si un arreglo afecta a una sola plataforma, la versión sube igual
  y se publica solo donde hace falta; la otra se salta ese número (anotarlo en el changelog).

## 2026-11-24 · Crashlytics

### D38. Crashlytics en Android e iOS, solo crashes fatales y solo en release
- Android: firebase-bom 35.2.0 + `firebase-crashlytics` en `androidApp`; plugins `com.google.gms.google-services`
  4.6.0 y `com.google.firebase.crashlytics` 3.0.8 (probados con AGP 9.5). El mapping de R8 se sube al terminar
  el release. `proguard-rules.pro` suma `-keepattributes SourceFile,LineNumberTable`.
- iOS: `firebase-ios-sdk` 13.2.0 por SPM (producto `FirebaseCrashlytics`, IDs `C7A1…A3/B3/C3`), fases
  "Copy GoogleService-Info.plist" y "Upload dSYM to Crashlytics" (`F1`/`F2`, la segunda solo en Release).
- El repo no tenía configuración de Firebase: el padrón usa URLs públicas sin SDK (D21). `google-services.json`
  y `GoogleService-Info.plist` se descargan de la consola y no se versionan (como los IDs de AdMob). Sin
  ellos Gradle no aplica los plugins, Xcode no copia el plist y la app no arranca Firebase. Gradle y Xcode lo avisan.
- Debug no recolecta: Android usa la meta-data `firebase_crashlytics_collection_enabled` (false en debug) e
  iOS no llama a `FirebaseApp.configure()` con `DEBUG`.
- Sin errores no fatales: los fallos del padrón y de la API son casi siempre de red (sin conexión, timeouts) y
  la app ya cae a la caché o a la API. Reportarlos llenaría Crashlytics de ruido. Si un día hace falta,
  conviene un `CrashReporter` en `platformModule` (Swift lo implementaría como `IosAdsBridge`).
- Crash de prueba: solo se compila con `-PcrashlyticsTestCrash=true` (Gradle) o `-DCRASHLYTICS_TEST_CRASH`
  (Swift). Ningún build normal lo incluye. Pasos en `docs/CRASHLYTICS.md`.
- Límite en iOS: el framework de Kotlin es estático y release. Un crash en Kotlin llega como `SIGABRT` con
  la pila nativa, y los frames de Kotlin pueden salir sin nombre.
- A mano, antes de subir el próximo build (versionCode ≥ 8):
  - Consola de Firebase: registrar las dos apps, descargar los archivos y habilitar Crashlytics.
  - Política de privacidad (nekodojo.app/apps/peruxhunter/privacy): quitar "No usamos herramientas de
    analítica ni de reportes de errores". Explicar que, si la app se cierra por un error, envía a Firebase
    Crashlytics (Google) un informe técnico: traza, modelo, versión de sistema y de app, e ID de instalación
    de Firebase. No envía datos personales ni lo que buscas. Sumarlo a las conexiones a internet, a las
    transferencias internacionales (EE. UU.) y a la conservación (90 días en Crashlytics).
  - Play, Seguridad de los datos: "Fallos" (registros de fallos) y "Diagnóstico", más "ID de dispositivo u
    otros" (ID de instalación de Firebase). Marcar: recopilado, no compartido, efímero no, obligatorio,
    finalidad "Estadísticas de la app", cifrado en tránsito.
  - App Store, Privacidad de la app: "Diagnóstico → Datos de fallos" (y "Otros datos de diagnóstico" si se
    declara la info de rendimiento), sin vincular a la identidad, sin rastreo, finalidad "Funcionalidad de la
    app". El manifiesto del SDK de Crashlytics ya declara lo suyo; el de la app sigue vacío.

## 2026-11-23 · Hojas que temblaban en iOS

### D37. Las hojas inferiores no pasan bajo la barra de estado
- Síntoma: en iOS la hoja "Reportar avistamiento" subía y bajaba sin parar al abrirse.
- Causa (Material3 1.9): `ModalBottomSheet` rellena arriba el trozo de barra de estado que cubre. Ese relleno
  alarga la hoja, la hoja sube, cubre más barra y suma más relleno. Si el contenido mide casi lo que la pantalla
  (nombre largo, letra grande) no hay posición estable y la hoja oscila.
- Arreglo: todas las hojas usan `sheetModifier` (relleno fijo de la barra de estado) y `sheetContentInsets`
  (solo el borde inferior, que incluye el teclado). La hoja se detiene bajo la barra y nunca la cubre.
- Con eso sobra `SheetStatusBarAppearance` (D29/D33): se borró. `sheetWindowProperties` en Android solo
  conserva los íconos de la pantalla de abajo.
- iOS: `OnFocusBehavior.DoNothing`. El desplazamiento automático de la vista al enfocar un campo se sumaba al
  inset del teclado que ya maneja la hoja y la descuadraba. Los campos que el teclado puede tapar viven en hojas.

## 2026-11-23 · Rechazo de Play por fuentes gubernamentales

### D36. Enlaces a las fuentes oficiales en la ficha y en Ajustes
- Play rechazó la 2.0.0 (4) por la política de afirmaciones engañosas: la app muestra información del
  Gobierno sin enlaces claros a las fuentes originales.
- La descripción de Play lleva una sección "FUENTES OFICIALES" con https://recompensas.pe/ y
  https://www.gob.pe/mininter, y el aviso dice que la app no representa a ninguna entidad pública.
- Ajustes suma el grupo "Fuentes oficiales" con las dos URLs a la vista. Las dos se abren en el webview
  interno (D34): `LegalPage.MININTER` con JavaScript, como `SOURCE`; los enlaces a otros dominios salen
  al navegador. El aviso "App no oficial" de Ajustes
  usa la misma frase que la ficha.
- Al cambiar la descripción de App Store, usar el mismo bloque.

## 2026-11-19 · Capturas de tienda sin anuncios

### D35. `ADS_ENABLED` en local.properties
- `ADS_ENABLED=false` genera `AppInfo.ADS_ENABLED = false` y Koin entrega `NoAdsController`: no se pide
  UMP ni ATT, no se inicia el SDK, los banners no ocupan espacio y Compartir sigue sin bonificado.
- Sirve a Android e iOS, porque Xcode compila el framework con el mismo Gradle. Sin la clave vale `true`.
- Solo para capturas de tienda: Gradle avisa al compilar con `false`. Volver a `true` antes de publicar.

## 2026-11-19 · Ajustes de Ficha y Ajustes

### D34. Ficha sin ID, banner al final y fuente dentro de la app
- La Ficha ya no muestra "ID 1013": no le sirve al usuario. Se mantiene en la hoja de Reportar, donde
  identifica a la persona en el correo.
- Banner (`AdPlacement.DETAIL_BANNER`) al final de la Ficha, después de la fuente, lejos de "Llamar" y
  "Reportar". Usa la misma unidad de banner que el resto. Actualiza 02-DISENO-UX §5, que lo prohibía.
- "Fuente de datos: recompensas.pe" en Ajustes abre el webview interno (`LegalPage.SOURCE`): los enlaces
  del mismo host quedan dentro; los de otros dominios se abren fuera. recompensas.pe es una app Angular:
  solo esta página activa JavaScript (y DOM storage en Android), sin ningún puente con la app. Las legales
  siguen sin JavaScript.
- Hojas: `SheetStatusBarAppearance` deja fijo "cubre la barra de estado" mientras la hoja está abierta,
  para que no entre y salga de la pila al rozar el borde (posible parpadeo en iOS; no reproducido en Android).

## 2026-11-18 · Ajustes tras pruebas internas

### D33. Anuncio bonificado antes de compartir el cartel
- Al tocar Compartir en la Ficha, si `canRequestAds` es `true`, un diálogo avisa que se verá un anuncio
  ("La publicidad ayuda a mantener este proyecto público y gratuito") con "Ver anuncio y compartir" y "Cancelar".
- Compartir nunca depende del anuncio (`showRewardedForShare`): sin consentimiento se comparte directo y sin
  diálogo; si el anuncio falla al cargar, no llega en 4 s o falla al mostrarse, se comparte igual. Solo si el
  usuario cierra el anuncio sin ganar la recompensa no se comparte (puede volver a tocar).
- Uno por compartir: se precarga al abrir la Ficha (o cuando `canRequestAds` pasa a `true`, respetando D7)
  y otro al terminar. Es la única excepción a "sin anuncios en la Ficha", y solo tras aceptar el diálogo.
- IDs: `ADMOB_REWARDED_ANDROID` (local.properties) y `ADMOB_REWARDED_IOS` (Secrets.xcconfig); sin ellos,
  los de prueba de Google. iOS lo implementa `AdsBridge.swift` (sin paquetes SPM nuevos).

### D32. Departamentos y provincias solo locales
- Salen únicamente de `composeResources/files/catalogs/{departamentos,provincias}.json`: no se piden a la
  API ni se guardan en Room. Son fijos, y pedirlos costaba 26 llamadas (1 + una por departamento) que
  bloqueaban Buscar: sin red y sin caché, unos 30 s de skeleton en la primera apertura.
- Se quitan `departamentos()` y `provincias()` de `RecompensasApi`. Si algún día cambian, se actualiza
  el JSON empaquetado.
- Delitos salen al instante de la caché de Room, o del JSON empaquetado si no hay caché. Si la caché falta
  o tiene más de 7 días, se pide `delitos` a la API en segundo plano (refresco semanal) y se actualizan
  caché y memoria. Buscar nunca espera a la red por los catálogos.

### D31. Fotos del padrón: esperar la miniatura y pulso de carga
- Antes, cada tarjeta pedía su foto una sola vez. Si el zip de miniaturas no había llegado y la descarga
  suelta fallaba, quedaba la silueta hasta cambiar de pestaña.
- `PhotoRepository` suma `observeImage(key)` (Flow de Room sobre `padron_image`) e `imagesSyncing`
  (`true` mientras se bajan las miniaturas). Sin cambio de esquema: es solo una consulta.
- `CriminalPhoto` tiene tres estados: **pulso** mientras la foto puede llegar (mismo pulso que
  `SkeletonBlock`), **foto**, y **silueta** solo cuando no hay nada que esperar. Una tarjeta sin foto sigue
  escuchando mientras está en pantalla y se completa sola cuando se guarda.
- `PadronStore` vuelve a lanzar `syncThumbs` cuando `NetworkMonitor` pasa a en línea y no hay descarga en
  curso. Probado en el emulador: sin red → silueta; vuelve la red → pulso → foto, sin salir de Buscar.

### D29. Pestañas y barra de estado de las hojas
- Las pestañas hacen `popUpTo<Route.Home>` y no al destino inicial del grafo: tras el onboarding ese destino
  era `Onboarding`, ya fuera de la pila, y el `popUpTo` no hacía nada; al recrear la actividad "Inicio" abría Buscar.
- Rutas de navegación sin enums como argumento (iOS no los soporta): se pasa el nombre como texto.
- Hojas con superficie fija (papel de la leyenda): en Android la ventana de la hoja usa los íconos de la
  pantalla de abajo y solo los de su superficie cuando la cubre (`sheetWindowProperties`); en iOS lo hace
  `SheetStatusBarAppearance`.

### D28. Privacidad y términos dentro de la app
- `Route.Legal(LegalPage)` con enum: la URL sale de `AppConfig`, un deep link no puede cargar otra.
- WebView sin JavaScript (las páginas de nekodojo.app son HTML servido), sin acceso a archivos ni DOM storage.
  HTTPS del mismo host se queda dentro; otros hosts, `mailto` y `tel` salen por `ExternalActions`; el resto se ignora.
- HTTP ≥ 400 cuenta como fallo: error con "Reintentar" y "Abrir en el navegador".
- Android 7.0 (minSdk 24) no confía en ISRG Root X1 (Let's Encrypt): ahí queda el botón del navegador.
- Al 2026-11-18 ambas URLs dan 404: hay que publicarlas antes de subir a tienda.

### D27. Buscar: tres órdenes
- Alfabéticamente, Mayor recompensa (por defecto) y Menor recompensa. Sin "Más recientes": la API no tiene
  fecha de alta (el id solo aproxima el orden de registro) y se descartó.
- API verificada: `sortBy` acepta `nombreCompleto` y `montoRecompensa` (asc/desc); `apellidoPaterno` y
  `nombres` dan HTTP 500. El padrón ordena en local por el nombre mostrado sin tildes; recompensa 0 al final.
- Con padrón el orden alfabético es por apellido ("APELLIDOS, NOMBRES"); con la API, por nombre (así lo muestra).

### D26. Inicio sin "Cerca de ti"
- Se elimina la sección, su hoja de departamentos y el ajuste `near_departamento`: el filtro por
  departamento vive solo en Buscar. "Más buscados" se limita a 6 en `GetTopWantedUseCase`
  (con padrón salen 6; la API `top5` entrega 5). El tablero ya no filtra por Clase S (solo hay 3 en el
  padrón): muestra los 6 de mayor recompensa bajo "Los más buscados", con el sello de clase en cada cartel.

### D25. Correo, orientación y compartir
- Android: `mailto:` con el destinatario sin codificar y además `EXTRA_EMAIL` (Gmail no leía `%40`).
- Solo vertical en Android e iOS; en iPad exige `UIRequiresFullScreen`.
- Compartir lleva enlaces de Play y App Store (ID 6836196201); se quita `cazadores://`, que las apps de
  mensajería no abren como enlace.

### D24. Tarjetas: nombre, recompensa y delito (propuesta D)
- Mezcla de las propuestas A y B (maqueta "Tarjetas PeruXHunter"). Orden de lectura en la tarjeta de
  Buscar y en el mini cartel: apellidos (fuertes) con los nombres debajo en tono suave → recompensa grande en
  tinta, sin píldora → delito titular como texto con filete vino, hasta 3 líneas (antes 1 con "…").
- El sello de clase solo aparece para S, A y B: la clase C es el 93 % del padrón y no distinguía a nadie
  (sigue en la Ficha y en la leyenda). En el mini cartel va en la esquina de la foto; en la lista, junto al monto.
- Sin ubicación en las tarjetas: queda en la Ficha y en los filtros.
- El nombre se parte por la coma de "APELLIDOS, NOMBRES" (padrón, D21); sin coma (API) va en un solo bloque.
- En oscuro el filete de la lista usa `action` (el vino casi no se ve sobre `surface`); es decorativo.
- Verificado en iPhone 16: claro, oscuro y letra extra grande (el tablón pasa a una columna, nada se corta).

### D23. Sin "Peligrosidad" en la Ficha
- Se quita el medidor de peligrosidad de la Ficha (pedido tras la prueba interna) y la nota que lo
  explicaba en la leyenda de clases. Se mantiene el cálculo por delito: da el titular "POR <delito>"
  del cartel y del cartel para compartir.

## 2026-11-18 · Publicación

### D22. Identificador `com.nekodojo.peruxhunter` en ambas plataformas y clave de subida propia
- La app Flutter nunca se publicó, así que no hay nada que reemplazar en las tiendas. Android
  (`applicationId`, antes `com.cazadores.cazadores_peru`, D0) e iOS (`BUNDLE_ID` en `Config.xcconfig`,
  antes `com.cazadores.cazadoresPeru`) pasan a `com.nekodojo.peruxhunter`. Una vez publicada la app
  ya no se puede cambiar.
- El release se firma con una clave de subida nueva, guardada fuera del repo
  (`~/.config/cazadores-signing/upload-keystore.jks`) y leída desde `local.properties`
  (`RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`). Sin ellas,
  el release se firma con la clave de debug y Gradle avisa: sirve para probar en local, Play lo rechaza.
- En Play se activa *Play App Signing*: Google guarda la clave de firma de la app; si se pierde la de
  subida, se puede pedir otra.

## 2026-11-17 · Padrón desde Firebase

### D21. La app lee el padrón semanal de Firebase; la API queda de respaldo
- Fuente principal: `data/manifest.json` del bucket `peruxhunter.firebasestorage.app` (URL pública
  `…/o/<ruta>?alt=media`, sin SDK de Firebase). Lo publica `sync/sync_requisitoriados.py` (D15).
- `PadronStore` lo guarda en Room (`padron_meta`, esquema **v2**, AutoMigration 1→2) y lo tiene en memoria.
  Primera vez: espera el manifest hasta 15 s; si falla, sigue con la API y no reintenta antes de 60 s.
  Después responde al instante con lo guardado y revisa si hay versión nueva cada 6 h, en segundo plano.
  Un manifest roto, vacío o de esquema mayor se ignora y se queda el anterior.
- Búsqueda, top 5, totales y ficha salen del padrón (`PadronQuery`): el texto ignora tildes y busca cada
  palabra; los filtros traducen ids del catálogo a nombres. Sin padrón (o sin catálogos) se usa la API como antes.
- Fotos: el zip de miniaturas (sin compresión) se baja una vez por versión y se guarda en `padron_image`;
  la foto grande se baja al abrir la ficha y se guardan las últimas 60. Tarjetas y mini carteles usan solo
  la miniatura; ficha y cartel a compartir muestran la miniatura al instante y la cambian por la grande.
  Un favorito guarda la miniatura en Base64, como antes.
- Fecha de los datos: la de publicación del padrón (`dataAtMillis`), en Inicio y en la fuente de la Ficha.
- Ahora sí (pendiente de D16/D18): **posición nacional** en la Ficha ("Puesto N de T · top X % del país",
  con empates). Con la API de respaldo no aparece: hace falta la lista completa para calcularla.
- **Filtro por clase S/A/B/C: descartado.** Se probó y se quitó. Con los cortes actuales el padrón v1
  (649 personas) queda en S 3 · A 3 · B 40 · C 603: el 93 % es C y el filtro casi no separa a nadie. Además,
  con la API de respaldo solo podría filtrar la página recibida (resultados vacíos o incompletos). El orden
  "Mayor recompensa" ya pone arriba a S y A. La clase sigue como sello en carteles y tarjetas. Si se
  recalibran los cortes y las clases quedan parejas, se puede reconsiderar.
- Corrige D19: la app ya no consulta la API en cada pantalla; los datos siguen viniendo de la web oficial.

## 2026-11-17 · Identidad V3 (logo e íconos)

### D20. Logo e íconos de la identidad V3
- Fuente: SVG de diseño en `docs/brand/` (lupa crema con silueta y marco de enfoque vino sobre tinta #16181B).
- Android: primer plano y capa monocroma como **VectorDrawable** (no los PNG de 1024 del paquete). El
  primer plano del paquete (símbolo a 0,82) **se salía de la zona segura**: con la máscara circular de Pixel
  se cortaban el aro y el mango. Se reescala a 0,676 centrado en el círculo que envuelve el símbolo, que
  cabe entero en los 66 dp. El fondo sigue siendo `ic_launcher_background` (#16181B).
- iOS: el ícono claro es el PNG de diseño (opaco). El oscuro y el tintado de iOS 18 no venían en el paquete:
  se derivan del mismo SVG sin fondo (colores originales; todo blanco para el tintado) con
  `iosApp/scripts/render-app-icon.sh`, que reemplaza al generador Swift del ícono anterior.
- En la app, el símbolo (`BrandMark`) va en el onboarding y en "Sobre este proyecto", siempre sobre la
  cabecera oscura. Se usa la variante **crema** (papel + `onPaper` + `posterRed`): el vino sobre tinta
  da ~1,7:1 y casi no se ve, y el papel es igual en ambos temas, como el cartel (D18). `ContrastTest`
  exige papel/cabecera ≥ 3:1. El logotipo con texto no se usa en la app: depende de fuentes no incluidas.

## 2026-11-17 · Rediseño "caza recompensas"

### D19. Pantalla "Sobre este proyecto"
- Desde Ajustes → Información. Explica por qué existe la app, la idea de comunidad atenta (reconocer y
  avisar; **la captura la hace la Policía**, nunca te acerques), hacia dónde va y cómo apoyar.
- Financiamiento: solo se mencionan los anuncios (no hay suscripción en la app). Datos: "vienen
  directamente de la web oficial" (vía el padrón semanal en Firebase, D21; la API es el respaldo).
- Comentarios vía "Calificar y comentar" (reseña en tienda); "Compartir la app" comparte el enlace de Play.
- La tarjeta del aviso en Ajustes pasa a titularse "App no oficial" para no confundirse con esta pantalla.
- Verificado en iPhone 16 (oscuro, normal y XL) y Android (claro, oscuro y letra 2×), incluida la hoja de compartir.

### D18. Rediseño "caza recompensas" aplicado
- Todas las pantallas usan el estilo cartel (Inicio tablón, Buscar, Filtros, Mis carteles, Ficha, Régimen
  especial, leyenda, onboarding, Ajustes, estados vacíos). El cartel es **siempre papel**, igual en claro y
  oscuro; solo el resto de la pantalla cambia de tema (`ContrastTest` cubre ambos).
- Rango por monto de recompensa: clases S/A/B/C con estrellas; cortes **provisionales** (S ≥ 300 000,
  A ≥ 100 000, B ≥ 50 000, C > 0). Sin monto no hay sello ni "S/ 0".
- Peligrosidad estimada **solo por delito** (palabras clave; sin coincidencia: "Nivel base"), nunca por monto.
- Postergados (ver D16): filtro por clase y posición nacional.
- "Cerca de ti" usa el departamento elegido por la persona (DataStore); sin elegir muestra la invitación.
- Verificación final: Android a 360 dp (release, R8) con letra 1,0/1,3/2,0 y una pasada en oscuro.
  Defecto hallado y corregido: botón "Cerrar" de la leyenda ilegible en oscuro.
- iOS (iPhone 16, release): Inicio, Ficha, Leyenda, Régimen, Buscar y Mis carteles con letra normal y
  accesibilidad XL, más Inicio/Ficha en oscuro con letra ≈ 1,3× y la hoja de compartir (`ios-06`…`ios-15`).
  Sin textos cortados ni encimados; a XL el tablón pasa a una columna y el sello baja bajo el monto.
- **No probado:** Android a ≈ 320 dp (solo se midió 360 dp) ni iPhone SE para todas las pantallas (solo
  Inicio; el resto se probó en iPhone 16, 393 pt de ancho). Se borraron `ios-01-att.jpg` e
  `ios-03-ficha-deep-link.jpg` (mostraban el diseño anterior).

### D17. Compartir el cartel como imagen
- El botón Compartir de la ficha dibuja `SharePosterContent` fuera de pantalla (1080 × 1350 px, densidad
  fija 2 y `fontScale = 1`, tema claro forzado: sale igual con cualquier tema o tamaño de letra) en un
  `GraphicsLayer` que nunca se pinta, y comparte el PNG con el texto de siempre. Si el dibujo o la
  codificación fallan, cae al texto solo. Si el cartel no cabe en alto, se reduce (nunca se corta).
- La imagen lleva "No te acerques · Llama gratis 0-800-40-007" y "Imagen no oficial · verifica en recompensas.pe".
  El Compartir espera a que la foto esté decodificada (`ensurePhotoDecoded`) antes de componer el cartel.
- Android: `cache/share/cartel.png` (se sobrescribe) vía `FileProvider` `${applicationId}.share`.
- iOS: `UIImage` en `UIActivityViewController`. Se agregó `NSPhotoLibraryAddUsageDescription`: sin esa
  clave, "Guardar imagen" en la hoja cierra la app.

### D16. Posición nacional de la recompensa: postergada a una versión siguiente
El rediseño muestra el **rango de recompensa** (clase S/A/B/C con estrellas, calculado solo con
`montoRecompensa`) y su leyenda. La línea de posición nacional ("#2 de 649 · Top 1 % del país")
**no entra en esta versión**. Queda mapeada así para retomarla:
- **Origen del dato:** `sync/sync_requisitoriados.py` ya baja los ~649 montos. Al armar el manifest,
  ordenar por monto y agregar por perfil `rewardRank`, `rewardPercentile` y `rewardClass`; a nivel
  raíz, `rewardClasses` (cortes y cantidad por clase) para que la leyenda muestre conteos reales.
  Costo: milisegundos, sin llamadas extra a la API.
- **Empates:** varios perfiles comparten S/ 500 000. "#N" es engañoso; usar "Top X %" o
  "#1 · empatado con N más".
- **Requisito:** la app aún consulta la API directamente y no lee `manifest.json`. La posición llega
  cuando la app consuma los datos de Firebase; hasta entonces solo se muestra la clase.
- **Filtro por clase:** también postergado. La API no filtra por monto; con el padrón local se filtra
  al instante y con totales correctos.
- **Cortes de clase:** provisionales (≥ S/ 300 mil, 100 mil, 50 mil). Calibrarlos con los montos
  reales para que la clase S quede en torno al 5 % de los perfiles.

## 2026-11-16 · Ajustes tras la revisión

### D15. La sincronización corre en una Mac en Perú
La API no respondió en 60 s desde GitHub Actions (Azure, EE. UU.) y responde en ~2 s desde Perú: no se
puede usar una nube extranjera para consultarla. `sync/` corre con launchd en una Mac, publica en
Firebase Storage como máximo una vez por semana y solo pide las fichas nuevas o cambiadas
(2 en paralelo con pausa: con 3 el servidor dejó de aceptar conexiones unos minutos).
Firebase solo sirve archivos; la app nunca depende de que la Mac esté encendida para funcionar.

### D12. Denuncias: 0-800-40-007, 1818 y correo confirmados
El 1818 y `denuncias@mininter.gob.pe` quedan confirmados como vigentes. El 0-800-40-007 sigue siendo la
acción principal (gratuita); Reportar ofrece el 1818 como segunda opción.

### D13. "Calificar en la tienda" reemplaza "Enviar comentarios"
- Android abre `market://details?id=<paquete>` y, si no hay Play Store, la URL web de Play.
- iOS abre `itms-apps://…/id<ID>?action=write-review` cuando `AppConfig.IOS_APP_STORE_ID` tiene valor.
  Mientras esté vacío (la app aún no existe en App Store Connect) muestra la ventana de reseña del
  sistema (`SKStoreReviewController`), que Apple limita a 3 veces al año por usuario.

### D14. IDs reales de AdMob solo en release
`local.properties` (Android) y `Secrets.xcconfig` con `[config=Release]` (iOS). Debug sigue con los IDs
de prueba de Google: AdMob sanciona las impresiones y los toques propios sobre anuncios reales.

## 2026-11-16 · Fase 7: calidad

### D9. Sin red no se reintenta
El cliente reintenta 3 veces los errores transitorios (~14 s). Si `NetworkMonitor` dice que no hay red, el
repositorio va directo a la caché (o al error "sin conexión"). Verificado en emulador con modo avión.

### D10. Texto grande (Android 2×, iOS Accesibilidad XL)
- Las etiquetas de la barra de pestañas escalan hasta 1,3× (a 2× "Guardados" no cabe); el ícono y la
  descripción accesible identifican la pestaña.
- Filas "texto + acción" usan `FlowRow`; las cifras de Inicio se apilan con letra grande.

### D11. Release Android
R8 en modo completo eliminaba los campos de `GeneratedMessageLite` que DataStore lee por reflexión y la app
quedaba en blanco: regla de keep en `proguard-rules.pro`. Release verificado en emulador (búsqueda, ficha,
guardado, banner). Firmado con la clave de debug: falta la clave de subida real.

## 2026-11-16 · Fase 5: anuncios

### D7. Consentimiento antes de cualquier anuncio
- Orden: UMP → (iOS) ATT → `MobileAds` → anuncios. Se dispara al mostrar Inicio por primera vez
  (después del onboarding y con una vista en pantalla), nunca en el arranque de la app.
- `AdBanner` no ocupa espacio ni pide anuncios mientras `canRequestAds` sea `false`.
- Debug fuerza la geografía EEE para ver el formulario desde Perú. Ajustes muestra
  "Preferencias de anuncios" solo cuando UMP lo exige (`privacyOptionsRequirementStatus == REQUIRED`).
- iOS: GoogleMobileAds 13.13.0 y UMP 3.1.0 por SPM; Swift implementa `IosAdsBridge` y Kotlin pinta la
  vista con `UIKitView`. Android: play-services-ads 25.5.0 y UMP 4.0.0.
- Verificado en emulador y simulador: formulario UMP → ATT (iOS, texto en español) → banner de prueba,
  y reapertura del formulario desde Ajustes (Android).

### D8. Permisos que agrega el SDK de anuncios
La app declara `INTERNET`, `ACCESS_NETWORK_STATE` y `AD_ID`. El manifiesto final además trae, por
fusión con play-services-ads, `ACCESS_ADSERVICES_*` (Privacy Sandbox), `WAKE_LOCK`,
`FOREGROUND_SERVICE` y `ACCESS_LOCAL_NETWORK`. Son normales del SDK (sin diálogo para el usuario) y
quitarlos con `tools:node="remove"` puede romper la medición de anuncios: se dejan.

## 2026-11-16 · Fase 2: API y TLS (verificado con `curl` y en Android/iOS)

### D1. Paginación: 1-indexed al pedir, 0-indexed al responder
- `pageInfo.page = 0` → HTTP 500 `"Page index must not be less than zero!"`.
- `page = 1` → primera página, y la respuesta trae `number: 0`, `first: true`.
- La UI y el dominio usan páginas 1-indexed: se envía tal cual y la página actual es `number + 1`.
- El bug B1 de Flutter no estaba en lo que enviaba sino en devolver `number` sin sumarle 1 (pedía dos veces la página 1).

### D2. Cabeceras honestas
La API responde igual sin `Origin`/`Referer`/`User-Agent` de recompensas.pe. Se envía
`User-Agent: CazadoresPeru/<versión> (<plataforma>)`, `Accept: application/json`, `Accept-Language: es-PE`.

### D3. Filtros que funcionan y filtros que no
| Campo | Resultado |
|---|---|
| `nombreCompleto` | Funciona, sin distinguir mayúsculas |
| `idDepartamento` (`"15"`) | Funciona |
| `idProvincia` (`"01"`, junto con el departamento) | Funciona; `"1501"` da 0 |
| `idDelito` (número) o `delito` (texto) | Funcionan |
| `sexo` (`"1"`, `"2"`, `1`, `"M"`, `"F"`) | **Siempre 0 resultados** |
| `alias` (con `tipoFilter` `F` o `A`) | **Siempre 0 resultados** |
| `sortBy` `id`/`montoRecompensa` desc, `departamento` asc | Funcionan |

Decisión: la hoja de filtros **no** ofrece sexo y la búsqueda es solo por nombre. Un filtro que siempre
devuelve "0 resultados" engaña al usuario. La lista no trae el sexo, así que tampoco se puede filtrar en el cliente.

### D4. Otros contratos
- `GET /requisitoriados/{hash}` con hash inválido → 404 `{"message":"Datos no válidos."}` → estado "no encontrado".
- `top5` pesa ~830 KB (fotos Base64 JPEG/PNG; algunas sin prefijo `data:`).
- Catálogos: 105 delitos, 25 departamentos, 195 provincias. Se empaquetan completos en
  `composeResources/files/catalogs/` como respaldo (Flutter tenía 20 delitos y 86 provincias).

### D5. TLS sin pinning
- Hoy el servidor envía la cadena completa (hoja → Sectigo OV R36 → R46 → USERTrust RSA) y valida.
- El certificado hoja se **renovó el 2026-11-09** (SHA-256 `F6:0B:96:BE:…:E6:6E:E7:FD`). La app Flutter pinea
  `b7fc7a69…`, así que la versión publicada probablemente ya no conecta (no verificado con la app Flutter).
- Android: `network_security_config.xml` confía en las CA del sistema **y** en la intermedia oficial
  "Sectigo Public Server Authentication CA OV R36" (`res/raw/sectigo_ov_r36.pem`, vence 2036-03-21,
  descargada de `http://crt.sectigo.com/SectigoPublicServerAuthenticationCAOVR36.crt`), solo para ese dominio.
  Si el servidor vuelve a omitir la intermedia, la cadena sigue validando. Nada que renovar con cada certificado hoja.
- iOS: sin `handleChallenge`; el engine Darwin conecta sin cambios.

## 2026-11-16 · Fase 0

### D0. Estructura `androidApp` + `composeApp` + `iosApp`
AGP 9 no permite `com.android.application` y Kotlin Multiplatform en el mismo módulo: el punto de entrada
Android vive en `androidApp` y todo el código compartido en `composeApp` (biblioteca KMP). Se conserva
`applicationId = com.cazadores.cazadores_peru` para reemplazar a la app Flutter en Play (cambiado en D22); versión 2.0.0 (2).
