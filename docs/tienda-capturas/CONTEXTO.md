# Capturas de tienda (App Store y Google Play)

Estado al 2026-12-07: una sola serie para las dos tiendas, definida en `guion-play.json`.
- **Play:** publicada con la 2.0.3 (D44).
- **iOS:** generada para la 2.0.4, todavía no se sube.

## Qué hay aquí
`capturas/` y `salida/` están en `.gitignore`: las imágenes viven solo en local y se regeneran con el guion.

| Ruta | Qué es |
|---|---|
| `guion-play.json` | Fuente de verdad: textos, composición y captura por tienda de cada imagen. Es lo único que se edita a mano. |
| `capturas/android-2.0.3/` | Capturas de Play: Pixel, sin anuncios, modo demo 12:00. |
| `capturas/ios-2.0.4/` | Capturas de iOS: iPhone 17 (1206×2622), sin anuncios, barra 9:41. |
| `guion.json`, `capturas/android/`, `capturas/ios/`, `salida/play-2026-11-19/` | Serie 2.0.0 (con la cifra 649). Solo como historial. |
| `salida/` | Imágenes generadas: `play/1080x1920`, `play/grafico-1024x500.png`, `ios/1206x2622` (la que se sube) e `ios/1320x2868` (opcional). Las hojas `_revision-*.png` sirven para revisar. |

## Cómo regenerar
Con la skill `store-screenshots` (`~/.claude/skills/store-screenshots/`), desde `docs/`:

```bash
node ~/.claude/skills/store-screenshots/scripts/build.js tienda-capturas/guion-play.json --tienda ios
```

Para generar la serie de Play, cambia a `--tienda play`. Sin `--tienda` genera las dos.

Para volver a capturar sin AdMob:
1. Pon `ADS_ENABLED=false` en `local.properties` (D35).
2. Compila y captura.
3. Vuelve a poner `true` antes de publicar.

## Decisiones
- **Sin cifras que caducan ni puestos (D44):**
  - Ningún titular dice cuántas personas hay.
  - Las capturas no muestran estrellas, montos de recompensa ni el "Puesto N de M".
  - La ficha 03 de iOS se capturó al final de una ficha de extorsión, para que la tarjeta del puesto quede
    fuera de la imagen.
  - Se aceptan estos números que muestra la propia interfaz:
    - El botón "Ver N resultados" en la 02, como en la serie de Play ya aprobada.
    - El tope legal del régimen especial (S/ 500 000) en la 03.
- **Diseño:**
  - Cada imagen tiene una composición distinta: portada, teléfono abajo, teléfono arriba y lista de cierre.
  - Una cinta roja une toda la serie.
  - Los textos son los mismos en las dos tiendas.
- **Sin conexión** no tiene imagen propia: con el padrón (D21) la app no muestra ningún indicador. Va en la
  lista de cierre.
- **App Store:** el tamaño obligatorio es "iPhone con Dynamic Island (pantalla mediana)", 1206×2622.
- **Aviso:** "App no oficial · datos públicos del MININTER" va en la primera y en la última imagen
  (CLAUDE.md).
- **Datos:** no hay datos inventados; 0-800-40-007 y S/ 500 000 salen de la app.
- **Datos personales:** las imágenes muestran nombres y carteles reales del padrón público.
