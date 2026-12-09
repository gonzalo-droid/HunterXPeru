# Pendientes

Mejoras detectadas que quedaron para después. Las decisiones tomadas van en `DECISIONES.md`.

## Pruebas de la 2.0.4 (2026-12-07, debug de Android)

- **Pasaron:**
  - Room v2 → v3: se guardó un cartel con la 2.0.2 (versionCode 8), se instaló la 2.0.4 encima y el cartel
    sigue en Carteles, sin cierres.
  - `.maestro/smoke-guardar.yaml` en Android con `disableAds` y `clearState`.
  - Tablet en horizontal (Pixel Tablet, API 37, 2560×1600; TIE-04): Android ignora el `portrait` y la app
    ocupa la pantalla. Se ve estirada (listas y ficha a todo el ancho) pero nada se corta ni se rompe. No hace
    falta retomar TAB-01 para publicar.
  - Accesibilidad en Inicio, Buscar, Ficha, Carteles y Ajustes (teléfono y tablet, letra 2.0 y modo oscuro):
    ningún elemento tocable sin etiqueta y todos miden al menos 48 dp (árbol de `uiautomator`). Ajustes pasa
    el selector de tema a lista con letra grande. TalkBack no se escuchó: solo se revisaron las etiquetas.
- **Fallo encontrado y arreglado (venía de la 2.0.3):** Inicio no se actualizaba si el padrón nuevo llegaba
  con la app abierta (en la tablet decía "649 · Act. 17/11" y Buscar, 703). `HomeViewModel` ahora recarga con
  cada versión nueva (`ObservePadronVersionUseCase`). Probado con un padrón viejo puesto a mano en la base: Inicio
  pasó de "Act. 17/11" a "Act. 06/12" a los 4 s, sin reabrir.

## Después de publicar la 2.0.3

- **Publicada el 2026-12-01** en App Store (Perú, 20:14) y Google Play (primera ficha pública). PR 12 unido a
  `main`, tag `v2.0.3`, fechas en `CHANGELOG.md`. La 2.0.2 nunca llegó a tiendas: no lleva tag (GIT-01 cerrado).
- **Con fecha límite (cerrado el 2026-12-08):**
  - Estado de comerciante en Play Console: la cuenta ya figura como "Comerciante" en Detalles de la cuenta.
  - Clasificación por edad en App Store Connect: "Ubicación compartida" y "Citas y relaciones" respondidas
    con No; sigue en 13+.
- **Ahora que la app está en Play:** poner la URL de la ficha en `stores` (`src/content/apps.ts` de `neko-dojo`)
  para que `/apps/peruxhunter/download` mande Android a Play y la landing deje de decir "llega pronto". La app no
  se toca.
- **Próxima versión de iOS:** capturas nuevas (dicen 649 y la app muestra 677) y el decreto de El Peruano en la
  descripción; las notas para el revisor siguen sin cambios.
- **Data safety de Play (PUB-10):** confirmar que declara Crashlytics como dice D38. App Store ya declara datos
  de fallos (PUB-12).
- **Pruebas que no se hicieron antes de publicar:**
  - Release de Android (R8) y de iOS a mano: modo avión, TalkBack y VoiceOver de oído por el flujo principal
    (PUB-02, A11Y-04), y negar el permiso de fotos y ATT (PERM-02). Claro, oscuro y letra grande en debug de
    Android pasaron el 2026-12-07 (ver abajo).
  - En tienda, iOS saltó de la 2.0.1 a la 2.0.3; ese salto exacto no se probó.
  - Lo del 2026-11-26 en Android: filas Contacto y Licencias, Custom Tabs, `disableAds` y 7 toques en la
    versión, y el respaldo con `adb shell bmgr backupnow com.nekodojo.peruxhunter`.
  - Enlace único al compartir (`nekodojo.app/apps/peruxhunter/download`) desde un mensaje en los dos sistemas.
- **Medidas (PERF-01):** anotar en `DECISIONES.md` el tamaño del AAB y del IPA, el arranque en frío y los datos
  de la primera apertura.
- **Upload de iOS:** faltan los dSYM de `GoogleMobileAds` y `UserMessagingPlatform` (aviso, no bloquea).
- Checkout principal: `docs/BASE-CONOCIMIENTO-KMP.md` tiene sin commit el puntero a la skill `base-kmp-audit`
  (se decidió no versionarlo). Guardarlo o descartarlo antes de cambiar a `main`, o el checkout se detiene.

## Auditoría contra la base (2026-11-25)

- **Detectado:** primera auditoría con la Parte 7 de la base (`docs/auditorias/2026-11-25-base-kmp.md`). Lo
  urgente quedó en "Después de publicar la 2.0.3".
- **Resuelto el 2026-11-27:**
  - A11Y-03 revisado en el código: todo lo tocable mide al menos 48 dp (`CazadoresDimens.touchTarget`,
    `TextAction`, `IconButton`, filas de 56 dp). No se midió en pantalla con Accessibility Scanner.
  - OBS-01 no aplica: D38 decidió solo crashes fatales y deja anotado cuándo sumar un `CrashReporter`.
  - Marca "Ya no figura en el padrón" vista en el simulador de iOS (con un guardado de prueba que no está en el
    padrón); al abrir la app, `reconcile` la mantiene, y la quita si la persona sigue en el padrón.
- **Resuelto el 2026-11-26** (PRs 17 a 22 y 24, en `release/2.0.3`):
  - CI-01 hook `pre-push`; DOC-01 `CLAUDE.md` en git; DOC-02 `CHANGELOG.md`; PRIV-01 reglas de respaldo (D41).
  - COD-05 secciones de `DetailScreen` y `SearchScreen` en archivos propios; A11Y-02 revisado (los 20 `null` son
    decorativos o su contenedor ya describe la acción).
  - AJU-01/AJU-02 filas "Contacto y reportar un problema" y "Licencias de código abierto".
  - ADS-06 anuncios apagables en debug sin recompilar; Maestro usa `disableAds`.
  - LNK-01/LNK-02 fuentes oficiales en el navegador in-app; el WebView ya no usa JavaScript (D42).
  - UPD-01/02/04 `minAppVersionCode` en el manifest y pantalla "Actualiza la app" (D43).
  - AJU-04/NEK-02 un solo enlace al compartir: `AppConfig.DOWNLOAD_URL` = `nekodojo.app/apps/peruxhunter/download`,
    que redirige según el dispositivo (neko-dojo #35, en producción).
- **Sigue pendiente:**
  - **Tablets Android (TIE-04):** probado el 2026-12-07 (ver "Pruebas de la 2.0.4"): funciona estirada. El
    diseño por ancho (TAB-01) de `feat/ipad-adaptativo` queda como mejora, sin declarar iPad.
  - **Respaldo de llaves (SEC-04):** anotar en un lugar privado dónde están la keystore de subida y su
    contraseña, la `.p8` de App Store Connect, `google-services.json`, `GoogleService-Info.plist` y los IDs de
    AdMob; referenciarlo en `CLAUDE.md`.
  - **Confirmar Play App Signing (SEC-03)** en Play Console.

## Revisión de arquitectura (2026-11-25)

- **Detectado:** al armar `docs/BASE-CONOCIMIENTO-KMP.md`. Lo general pasó a ese documento; aquí quedan
  solo los puntos propios de esta app.
- **Resuelto el 2026-11-25** (ya en `release/2.0.3`):
  - Guardados desactualizados: `FavoritesRepositoryImpl.reconcile` los actualiza con cada padrón nuevo y
    marca "Ya no figura en el padrón" a quien salió (Room v3, columna `delistedAt`).
  - Fotos: si faltan ≤ 30 miniaturas se bajan sueltas; si no, el zip (`PadronStore.syncThumbs`).
  - Lógica en Composables: compartir el cartel pasó a `PosterShare.kt`, con tests. `DetailScreen` y
    `SearchScreen` ya estaban en secciones privadas; no se dividieron más.
  - Versión de iOS: `./gradlew check` falla si `Config.xcconfig` no coincide con el catálogo
    (`checkIosVersion`). El desfase anotado antes era falsa alarma: ambos estaban en 2.0.2 (8).
  - Tests de UI: `.maestro/smoke-guardar.yaml` (Inicio → Buscar → Ficha → Guardar → Carteles) pasa en el
    emulador Android con `ADS_ENABLED=false`.
- **Sigue pendiente:**
  - **Sin CI en la nube.** Hay hook `pre-push` local (CI-01). Si se suma CI, que corra solo en PRs a
    `release/**` (CI-02).
  - Maestro en Android con `disableAds`: ver "Después de publicar la 2.0.3".

## iPad (retirado de la 2.0.3)

- **Detectado:** 2026-11-25. El PR 9 (`feat/ipad-adaptativo`: contenido centrado a 720 dp, 3 columnas de
  carteles, hoja de compartir anclada, `TARGETED_DEVICE_FAMILY = "1,2"`) se unió a `release/2.0.3` y se
  revirtió el mismo día: la 2.0.3 sigue solo para iPhone.
- **Por qué:** publicar con iPad no tiene vuelta atrás (App Store no deja retirarlo) y faltaba la prueba
  manual en iPad (letra 2×, oscuro, Stage Manager) y las capturas de iPad 13".
- **Para retomarlo en una release propia (p. ej. `release/2.1.0`):** como el merge se revirtió, volver a unir
  la rama no trae nada. Hay que revertir el commit de reversión ("Revert \"Merge pull request #9…\"")
  en una rama nueva desde la release, o hacer cherry-pick de los commits del PR. La decisión iba como D40 y
  el plan en `docs/superpowers/plans/2026-11-19-ipad-adaptativo.md` (ambos vuelven con la reversión).

## Compilar iOS con Xcode 27 antes de abril de 2027

- **Detectado:** 2026-11-18, al subir el primer build (2.0.0 (2)) a TestFlight.
- **Aviso de App Store Connect:** el build se hizo con el SDK de iOS 26.2. Desde abril de 2027, Apple solo
  acepta builds hechos con el SDK de iOS 27 o posterior (Xcode 27). Hoy no bloquea nada.
- **Qué hacer:** instalar Xcode 27 cuando salga, compilar y probar en el simulador, y subir los builds
  siguientes con esa versión. No requiere cambios de código previstos.

## Versión premium con comunidad (idea)

- **Detectado:** 2026-11-18, al hablar de ocultar anuncios.
- **Idea:** una opción de pago que quite los anuncios y abra una sección de comunidad, donde los usuarios
  agreguen información sobre cada persona del padrón.
- **Antes de diseñarla, decidir:**
  - Moderación y riesgo legal: es información sobre personas reales buscadas. Hace falta revisar qué se
    publica, cómo se reporta y quién responde por ello.
  - Backend para los aportes (cuentas, almacenamiento y moderación); hoy la app solo lee.
  - Cobro: compras dentro de la app en Google Play y App Store, y cómo se valida la compra.
- El flag `ADS_ENABLED` de D35 no es esto: solo sirve para pruebas y capturas en un equipo.

## Sincronización semanal: huecos al cambiar datos o fotos

- **Detectado:** 2026-11-18, revisando cómo llega una versión nueva del padrón.
- **Lo que ya funciona:**
  - `sync/sync_requisitoriados.py` sube la versión solo si cambió algo (`dataHash`) y publica
    `data/thumbs-v<N>.zip`.
  - Las fotos se nombran por contenido (`thumbs/<hash>-<sha>.jpg`). Si cambia la foto, cambia el nombre:
    nunca se muestra una foto vieja con un nombre que ya existía.
  - La app revisa el manifest cada 6 h al usarse (`PadronStore.refresh`), reemplaza todos los datos si la
    versión es mayor, borra las miniaturas que ya no están y baja las que faltan.
  - Si el zip falla, se reintenta al volver la red (D31).
- **Huecos:**
  1. **(Resuelto 2026-11-25)** **Se baja el zip entero aunque cambien pocas fotos.** Si en la semana cambian 5 miniaturas, se bajan
     igual los 3,8 MB. Arreglo: si faltan pocas (por ejemplo menos de 30), bajarlas una a una con
     `download(key)`; si faltan muchas, el zip.
  2. **(Resuelto 2026-11-25)** **Los guardados son una copia.** `FavoritesRepositoryImpl` guarda la persona como estaba (monto,
     foto en Base64). Por confirmar: si el padrón cambia el monto o la foto, o la persona sale del padrón,
     Guardados sigue mostrando lo viejo. Arreglo posible: al llegar una versión nueva, actualizar cada
     guardado por su `hash`. Si la persona ya no está, marcarla "ya no figura en el padrón" en vez de borrarla.
  3. **Sin aviso de datos nuevos.** Solo se revisa con la app abierta. Basta con eso (la fecha de los
     datos ya se ve en Inicio). Una tarea en segundo plano (WorkManager / BGTaskScheduler) solo hace falta
     si más adelante se quieren notificaciones.
