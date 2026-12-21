package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.net.Uri

/** Plain-text rendering of a table, for sharing through chat apps and SMS. */
fun ReportTable.toPlainText(): String {
  val sb = StringBuilder()
  sb.appendLine(title)
  if (headerNote.isNotBlank()) sb.appendLine(headerNote)
  sb.appendLine("------------------")
  rows.forEach { sb.appendLine(it.filter { c -> c.isNotBlank() }.joinToString(" | ")) }
  totals?.let {
    sb.appendLine("------------------")
    sb.appendLine(it.filter { c -> c.isNotBlank() }.joinToString(" | "))
  }
  return sb.toString().trim()
}

object ShareHelper {
  fun shareText(context: Context, title: String, text: String): Boolean {
    val send = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, title)
      putExtra(Intent.EXTRA_TEXT, text)
    }
    return runCatching { context.startActivity(Intent.createChooser(send, title)) }.isSuccess
  }

  fun dial(context: Context, phone: String): Boolean =
    runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone.trim()))) }.isSuccess

  fun sms(context: Context, phone: String, body: String): Boolean = runCatching {
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + phone.trim()))
    intent.putExtra("sms_body", body)
    context.startActivity(intent)
  }.isSuccess

  /** Opens a WhatsApp chat with [phone] (digits only, international format) and a prefilled message. */
  fun whatsApp(context: Context, phone: String, body: String): Boolean {
    var digits = phone.filter { it.isDigit() }
    if (digits.startsWith("00")) digits = digits.drop(2)
    val url = "https://wa.me/" + digits + "?text=" + Uri.encode(body)
    return runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }.isSuccess
  }
}
