package pe.cazadores.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import org.jetbrains.compose.resources.stringResource
import pe.cazadores.core.config.AppConfig
import pe.cazadores.resources.Res
import pe.cazadores.resources.source_note
import pe.cazadores.ui.theme.Cz

/** Aviso "app no oficial" con las fuentes enlazadas (Play: política de afirmaciones engañosas). */
@Composable
fun SourceNote() {
    val note = stringResource(Res.string.source_note)
    val style = TextLinkStyles(SpanStyle(textDecoration = TextDecoration.Underline))
    Text(
        buildAnnotatedString {
            append(note)
            for (url in listOf(AppConfig.SOURCE_URL, AppConfig.MININTER_URL)) {
                val shown = url.removePrefix("https://").removePrefix("www.")
                val start = note.indexOf(shown)
                if (start >= 0) addLink(LinkAnnotation.Url(url, style), start, start + shown.length)
            }
        },
        style = Cz.type.caption,
        color = Cz.colors.inkMuted,
    )
}
