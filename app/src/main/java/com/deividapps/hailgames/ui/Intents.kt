package com.deividapps.hailgames.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/** Abrir link externo (navegador/app do YouTube) e compartilhar nativo.
 *  Nenhuma WebView: link sai do app, como no site. */
fun openUrl(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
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
