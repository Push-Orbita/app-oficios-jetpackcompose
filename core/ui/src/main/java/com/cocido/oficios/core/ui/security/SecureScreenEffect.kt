package com.cocido.oficios.core.ui.security

import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import com.cocido.oficios.core.ui.permission.findActivity

/**
 * Aplica [WindowManager.LayoutParams.FLAG_SECURE] mientras el composable está activo
 * (impide capturas/previews del sistema en pantallas con documentos sensibles) y
 * restaura el estado previo al salir.
 */
@Composable
fun SecureScreenEffect(enabled: Boolean = true) {
    val context = LocalContext.current
    DisposableEffect(context, enabled) {
        val window = context.findActivity()?.window
        if (!enabled || window == null) return@DisposableEffect onDispose {}
        val alreadySecure = (window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE) != 0
        if (!alreadySecure) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            if (!alreadySecure) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
    }
}
