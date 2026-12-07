package pe.cazadores.ui.components

import androidx.compose.runtime.Composable

/**
 * Pide la ventana de reseña nativa de la tienda (D45). La tienda decide si la muestra; no avisa el resultado.
 * Quién y cuándo lo decide `ReviewPromptUseCase`, nunca la pantalla.
 */
@Composable
internal expect fun rememberStoreReviewRequester(): () -> Unit
