package pe.cazadores.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.google.android.play.core.review.ReviewManagerFactory

@Composable
internal actual fun rememberStoreReviewRequester(): () -> Unit {
    val context = LocalContext.current
    return remember(context) {
        {
            val activity = context.findActivity()
            if (activity != null) {
                val manager = ReviewManagerFactory.create(activity)
                // Sin Play Store o sin red la tarea falla: no se muestra nada y la app sigue igual.
                manager.requestReviewFlow().addOnCompleteListener { task ->
                    if (task.isSuccessful && !activity.isFinishing && !activity.isDestroyed) manager.launchReviewFlow(activity, task.result)
                }
            }
        }
    }
}
