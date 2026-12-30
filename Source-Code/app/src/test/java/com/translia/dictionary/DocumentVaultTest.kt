package com.translia.dictionary

import com.translia.dictionary.domain.util.DocumentCategory
import com.translia.dictionary.domain.util.DocumentVault
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DocumentVaultTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun storesAndListsDocumentsByCategory() {
        val vault = DocumentVault(tempFolder.newFolder("vault"))
        val agreement = tempFolder.newFile("agreement.pdf").apply { writeText("agreement-content") }
        val receipt = tempFolder.newFile("receipt.jpg").apply { writeText("receipt-content") }
        val photo = tempFolder.newFile("kitchen.png").apply { writeText("photo-content") }

        val savedAgreement = vault.addDocument(agreement, "Flat Agreement 2026", DocumentCategory.RENTAL_AGREEMENT, 1000L)
        vault.addDocument(receipt, "March Rent Receipt", DocumentCategory.PAYMENT_RECEIPT, 2000L)
        vault.addDocument(photo, "Kitchen Photo", DocumentCategory.PROPERTY_PHOTOGRAPH, 3000L)

        val all = vault.listDocuments()
        val agreements = vault.listDocuments(DocumentCategory.RENTAL_AGREEMENT)
        val receipts = vault.listDocuments(DocumentCategory.PAYMENT_RECEIPT)
        val photos = vault.listDocuments(DocumentCategory.PROPERTY_PHOTOGRAPH)

        assertEquals(3, all.size)
        assertEquals(1, agreements.size)
        assertEquals("Flat Agreement 2026", agreements.first().title)
        assertEquals(savedAgreement.id, agreements.first().id)
        assertEquals(1, receipts.size)
        assertEquals(1, photos.size)
        assertTrue(vault.getDocumentFile(savedAgreement.id)?.readText() == "agreement-content")
    }

    @Test
    fun retrievesAndDeletesDocument() {
        val vault = DocumentVault(tempFolder.newFolder("vault2"))
        val source = tempFolder.newFile("id-proof.pdf").apply { writeText("id-proof") }

        val saved = vault.addDocument(source, "Tenant ID Proof", DocumentCategory.IMPORTANT_DOCUMENT, 500L)
        val fetched = vault.getDocument(saved.id)
        val file = vault.getDocumentFile(saved.id)

        assertNotNull(fetched)
        assertEquals("Tenant ID Proof", fetched?.title)
        assertNotNull(file)
        assertTrue(file!!.exists())

        val deleted = vault.deleteDocument(saved.id)

        assertTrue(deleted)
        assertNull(vault.getDocument(saved.id))
        assertNull(vault.getDocumentFile(saved.id))
        assertEquals(0, vault.documentCount())
    }

    @Test
    fun organizesFilesIntoLocalCategoryFolders() {
        val root = tempFolder.newFolder("vault3")
        val vault = DocumentVault(root)
        val source = tempFolder.newFile("receipt-2.pdf").apply { writeText("paid") }

        val saved = vault.addDocument(source, "April Receipt", DocumentCategory.PAYMENT_RECEIPT, 700L)
        val stored = File(File(root, "payment_receipt"), saved.storedFileName)

        assertTrue(stored.exists())
        assertEquals("paid", stored.readText())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsBlankTitle() {
        val vault = DocumentVault(tempFolder.newFolder("vault4"))
        val source = tempFolder.newFile("note.txt").apply { writeText("x") }
        vault.addDocument(source, "   ", DocumentCategory.IMPORTANT_DOCUMENT, 1L)
    }
}
