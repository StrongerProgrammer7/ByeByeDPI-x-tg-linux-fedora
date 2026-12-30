package io.github.romanvht.byedpi.utility

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.widget.Toast
import io.github.romanvht.byedpi.R
import io.github.romanvht.byedpi.ewenloy.tgws.EwenloyTgWsServiceExtension
import io.github.romanvht.byedpi.ewenloy.tgws.NativeProxy
import io.github.romanvht.byedpi.ewenloy.tgws.TgWsProxyService

/**
 * Ссылка на MTProto-прокси и её открытие в выбранном клиенте Telegram.
 *
 * Всегда tg://proxy: SOCKS-ссылка на 127.0.0.1:1080 в VPN-режиме не работает
 * (Telegram ходит через VPN, а не через локальный SOCKS).
 *
 * Клиента выбирает система, поэтому подходят любые установленные клиенты,
 * а не только те, чьи пакеты перечислены в приложении.
 */
object TelegramProxyLink {

    fun open(context: Context, prefs: SharedPreferences) {
        if (!TgWsProxyService.isRunning.value) {
            Toast.makeText(context, R.string.ewenloy_tg_not_ready, Toast.LENGTH_SHORT).show()
            return
        }

        val secret = EwenloyTgWsServiceExtension.ensureSecret(prefs)
        // Ядро само знает правильный префикс: dd для обычного MTProto и ee+домен,
        // если включён FakeTLS. Хардкод "dd" ломал бы ссылку при включённом FakeTLS.
        val nativeSecret = try {
            NativeProxy.getSecretWithPrefix()
        } catch (_: Throwable) {
            null
        }
        val fullSecret = nativeSecret?.takeIf { it.length >= 34 } ?: "dd$secret"
        val tgLink = Uri.Builder().scheme("tg").authority("proxy")
            .appendQueryParameter("server", "127.0.0.1")
            .appendQueryParameter("port", EwenloyTgWsServiceExtension.TG_WS_PORT.toString())
            .appendQueryParameter("secret", fullSecret)
            .build().toString()

        val tgIntent = Intent(Intent.ACTION_VIEW, Uri.parse(tgLink))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        // Android 11+ умеет не находить обработчик даже при установленном клиенте,
        // и тогда человек видел просто тост об ошибке. Считаем обработчиков сами.
        val handlers = try {
            context.packageManager.queryIntentActivities(tgIntent, 0)
        } catch (_: Exception) {
            emptyList()
        }

        if (handlers.isNotEmpty()) {
            try {
                // Let the user select the receiving client; any app can register tg://.
                val chooser = Intent.createChooser(tgIntent, context.getString(R.string.ewenloy_tg_choose_client))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(chooser)
                return
            } catch (_: ActivityNotFoundException) {
                // Use a local clipboard fallback rather than sending the secret over HTTP(S).
            }
        }
        fallback(context, tgLink)
    }

    /** No network fallback: a proxy secret must not be sent to a website/browser. */
    private fun fallback(context: Context, tgLink: String) {
        ClipboardUtils.copy(context, tgLink, "MTProto proxy", showToast = false, sensitive = true)
        Toast.makeText(context, R.string.ewenloy_tg_link_copied, Toast.LENGTH_LONG).show()
    }
}
