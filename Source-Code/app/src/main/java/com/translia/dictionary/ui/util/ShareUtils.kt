package com.translia.dictionary.ui.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.translia.dictionary.domain.model.DictionaryEntry

object ShareUtils {

    fun formatEntryForShare(entry: DictionaryEntry): String {
        val builder = StringBuilder()
        builder.appendLine("${entry.englishWord} — ${entry.tamilWord}")
        if (entry.transliteration.isNotBlank()) {
            builder.appendLine("Pronunciation: ${entry.transliteration} ${entry.ipa}")
        }
        builder.appendLine("(${entry.partOfSpeech.displayName} • ${entry.category})")
        builder.appendLine()
        builder.appendLine("Meaning: ${entry.englishDefinition}")
        builder.appendLine("பொருள்: ${entry.tamilDefinition}")
        entry.examples.firstOrNull()?.let { ex ->
            builder.appendLine()
            builder.appendLine("Example:")
            builder.appendLine(ex.tamil)
            builder.appendLine(ex.english)
        }
        builder.appendLine()
        builder.append("— Shared via TRANSLIA Tamil ↔ English Dictionary")
        return builder.toString()
    }

    fun shareEntry(context: Context, entry: DictionaryEntry) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "${entry.englishWord} (${entry.tamilWord})")
            putExtra(Intent.EXTRA_TEXT, formatEntryForShare(entry))
        }
        context.startActivity(Intent.createChooser(intent, "Share word"))
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "Copied \"$text\"", Toast.LENGTH_SHORT).show()
    }
}
