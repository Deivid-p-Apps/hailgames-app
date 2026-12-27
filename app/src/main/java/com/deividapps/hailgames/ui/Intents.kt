package com.deividapps.hailgames.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.net.URI

/** Abrir link externo (navegador/app do YouTube) e compartilhar nativo.
 *  Nenhuma WebView: link sai do app, como no site. */

/** So https com host de verdade sai do app: URL vinda do servidor/seed
 *  nunca vira intent arbitraria (file:, intent:, javascript: etc.). */
fun isSafeHttpsUrl(url: String): Boolean = runCatching {
    val uri = URI(url.trim())
    uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
}.getOrDefault(false)

fun openUrl(context: Context, url: String) {
    if (!isSafeHttpsUrl(url)) {
        Toast.makeText(
            context,
            "Link bloqueado: só abro endereços https.",
            Toast.LENGTH_SHORT,
        ).show()
        return
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url.trim()))
    runCatching { context.startActivity(intent) }
        .onFailure {
            Toast.makeText(context, "Nenhum app para abrir este link.", Toast.LENGTH_SHORT).show()
        }
}

fun shareText(context: Context, title: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Compartilhar"))
    }.onFailure {
        Toast.makeText(context, "Não consegui abrir o compartilhamento.", Toast.LENGTH_SHORT).show()
    }
}
