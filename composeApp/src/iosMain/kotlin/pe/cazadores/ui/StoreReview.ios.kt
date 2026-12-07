package pe.cazadores.ui.components

import androidx.compose.runtime.Composable
import platform.StoreKit.SKStoreReviewController
import platform.UIKit.UIApplication
import platform.UIKit.UISceneActivationStateForegroundActive
import platform.UIKit.UIWindowScene

@Composable
internal actual fun rememberStoreReviewRequester(): () -> Unit = ::requestStoreReview

@Suppress("DEPRECATION")
private fun requestStoreReview() {
    val scene = UIApplication.sharedApplication.connectedScenes
        .filterIsInstance<UIWindowScene>()
        .firstOrNull { it.activationState == UISceneActivationStateForegroundActive }
        ?: return
    // shortcut: API de StoreKit 1 (deprecada en iOS 18, sigue funcionando); AppStore.requestReview es solo Swift.
    SKStoreReviewController.requestReviewInScene(scene)
}
