package com.translia.dictionary.domain.util

import java.io.File
import java.io.IOException
import java.util.UUID

enum class DocumentCategory(val displayName: String) {
    RENTAL_AGREEMENT("Rental Agreements"),
    PAYMENT_RECEIPT("Payment Receipts"),
    PROPERTY_PHOTOGRAPH("Property Photographs"),
    IMPORTANT_DOCUMENT("Important Rental Documents")
}

data class VaultDocument(
    val id: String,
    val title: String,
    val category: DocumentCategory,
    val storedFileName: String,
    val originalFileName: String,
    val addedAtEpochMs: Long
)

class DocumentVault(private val rootDir: File) {

    private val indexFile = File(rootDir, "vault_index.tsv")

    init {
        if (!rootDir.exists() && !rootDir.mkdirs()) {
            throw IOException("Unable to create vault directory")
        }
        DocumentCategory.values().forEach { category ->
            val dir = categoryDir(category)
            if (!dir.exists() && !dir.mkdirs()) {
                throw IOException("Unable to create category directory")
            }
        }
        if (!indexFile.exists()) {
            indexFile.writeText("")
        }
    }

    fun addDocument(
        sourceFile: File,
        title: String,
        category: DocumentCategory,
        addedAtEpochMs: Long = System.currentTimeMillis()
    ): VaultDocument {
        require(title.isNotBlank()) { "Title cannot be blank" }
        require(sourceFile.exists() && sourceFile.isFile) { "Source file does not exist" }

        val id = UUID.randomUUID().toString()
        val safeOriginal = sourceFile.name.ifBlank { "document" }
        val storedFileName = "${id}_${safeOriginal}"
        val target = File(categoryDir(category), storedFileName)
        sourceFile.copyTo(target, overwrite = false)

        val document = VaultDocument(
            id = id,
            title = title.trim(),
            category = category,
            storedFileName = storedFileName,
            originalFileName = safeOriginal,
            addedAtEpochMs = addedAtEpochMs
        )
        appendToIndex(document)
        return document
    }

    fun listDocuments(category: DocumentCategory? = null): List<VaultDocument> {
        val all = readIndex()
        return if (category == null) all else all.filter { it.category == category }
    }

    fun getDocument(id: String): VaultDocument? {
        return readIndex().firstOrNull { it.id == id }
    }

    fun getDocumentFile(id: String): File? {
        val document = getDocument(id) ?: return null
        val file = File(categoryDir(document.category), document.storedFileName)
        return if (file.exists()) file else null
    }

    fun deleteDocument(id: String): Boolean {
        val documents = readIndex()
        val target = documents.firstOrNull { it.id == id } ?: return false
        val file = File(categoryDir(target.category), target.storedFileName)
        if (file.exists() && !file.delete()) {
            throw IOException("Unable to delete document file")
        }
        val remaining = documents.filterNot { it.id == id }
        writeIndex(remaining)
        return true
    }

    fun documentCount(category: DocumentCategory? = null): Int {
        return listDocuments(category).size
    }

    private fun categoryDir(category: DocumentCategory): File = File(rootDir, category.name.lowercase())

    private fun appendToIndex(document: VaultDocument) {
        indexFile.appendText(serialize(document) + "\n")
    }

    private fun readIndex(): List<VaultDocument> {
        if (!indexFile.exists()) return emptyList()
        return indexFile.readLines()
            .filter { it.isNotBlank() }
            .mapNotNull { deserialize(it) }
    }

    private fun writeIndex(documents: List<VaultDocument>) {
        indexFile.writeText(documents.joinToString(separator = "\n", postfix = if (documents.isEmpty()) "" else "\n") { serialize(it) })
    }

    private fun serialize(document: VaultDocument): String {
        return listOf(
            escape(document.id),
            escape(document.title),
            escape(document.category.name),
            escape(document.storedFileName),
            escape(document.originalFileName),
            document.addedAtEpochMs.toString()
        ).joinToString("\t")
    }

    private fun deserialize(line: String): VaultDocument? {
        val parts = line.split("\t")
        if (parts.size != 6) return null
        val category = runCatching { DocumentCategory.valueOf(unescape(parts[2])) }.getOrNull() ?: return null
        val addedAt = parts[5].toLongOrNull() ?: return null
        return VaultDocument(
            id = unescape(parts[0]),
            title = unescape(parts[1]),
            category = category,
            storedFileName = unescape(parts[3]),
            originalFileName = unescape(parts[4]),
            addedAtEpochMs = addedAt
        )
    }

    private fun escape(value: String): String {
        return value
            .replace("\\", "\\\\")
            .replace("\t", "\\t")
            .replace("\n", "\\n")
    }

    private fun unescape(value: String): String {
        val result = StringBuilder()
        var i = 0
        while (i < value.length) {
            val c = value[i]
            if (c == '\\' && i + 1 < value.length) {
                when (val next = value[i + 1]) {
                    '\\' -> {
                        result.append('\\')
                        i += 2
                        continue
                    }
                    't' -> {
                        result.append('\t')
                        i += 2
                        continue
                    }
                    'n' -> {
                        result.append('\n')
                        i += 2
                        continue
                    }
                    else -> {
                        result.append(next)
                        i += 2
                        continue
                    }
                }
            }
            result.append(c)
            i++
        }
        return result.toString()
    }
}
