package com.lupawktu.possqlite.productcategory

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.lupawktu.possqlite.FakeResponseView
import com.lupawktu.possqlite.db.DBApps
import com.lupawktu.possqlite.db.TableClass
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Phase-02 spec: "PCProses: saveCategory/showCategory/editCategory/
 * deleteCategory round-trip."
 *
 * Note: saveCategory's failure branch (code 422 delivered through
 * view.success — a legacy quirk) is unreachable because addCategory always
 * returns true; it is preserved as-is in the conversion and deliberately not
 * tested. Also note the category table's `primary_text` typo means
 * id_category is NOT a unique key, so two categories saved within the same
 * second can share an id_category without colliding.
 */
@RunWith(RobolectricTestRunner::class)
class PCProsesTest {

    private lateinit var context: Context
    private lateinit var db: DBApps
    private lateinit var view: FakeResponseView

    private val storeId = "pc-STORE-${System.currentTimeMillis()}"

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = DBApps(context)
        view = FakeResponseView()
    }

    @After
    fun tearDown() {
        db.writableDatabase.delete(TableClass.category, "id_store = ?", arrayOf(storeId))
    }

    private fun saveCategory(name: String) {
        PCProses(view).saveCategory(name, storeId, db)
    }

    private fun queryCategories() =
        db.readableDatabase.rawQuery(
            "select id_category, name, create_at from ${TableClass.category} where id_store = ?",
            arrayOf(storeId),
        )

    private fun idOf(name: String): String {
        val cursor = queryCategories()
        var id = ""
        while (cursor.moveToNext()) {
            if (cursor.getString(1) == name) id = cursor.getString(0)
        }
        cursor.close()
        return id
    }

    @Test
    fun `saveCategory inserts a C-prefixed category and reports success`() {
        saveCategory("Fruits")

        assertEquals(1, view.successCount)
        assertNull(view.failureModel)
        val model = view.successModel!!
        assertEquals(200, model.code)
        assertEquals("success", model.pesan)
        assertNull(model.data)

        val cursor = queryCategories()
        assertTrue(cursor.moveToFirst())
        assertTrue("expected C- prefix, got ${cursor.getString(0)}", cursor.getString(0).startsWith("C-"))
        assertEquals("Fruits", cursor.getString(1))
        assertTrue(
            "create_at should use the GetDateNow format",
            cursor.getString(2).matches(Regex("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}")),
        )
        cursor.close()
    }

    @Test
    fun `showCategory round-trips saved categories`() {
        saveCategory("Fruits")
        saveCategory("Vegetables")

        val data = arrayListOf<CategoryModel>()
        val showView = FakeResponseView()
        PCProses(showView).showCategory(data, storeId, db)

        assertEquals(1, showView.successCount)
        val model = showView.successModel!!
        assertEquals(200, model.code)
        assertEquals("success", model.pesan)
        assertTrue("the callback data must be the caller's list", model.data === data)

        assertEquals(2, data.size)
        val names = data.map { it.name }.toSet()
        assertEquals(setOf("Fruits", "Vegetables"), names)
        data.forEach {
            assertEquals(storeId, it.id_store)
            // id_category is String? in Kotlin (legacy platform type); it is
            // always set by the insert, so !! is a test-side assertion aid.
            assertTrue(it.id_category!!.startsWith("C-"))
            assertTrue(it.create_at!!.isNotEmpty())
        }
    }

    @Test
    fun `showCategory with no categories for the store reports the 422 failure`() {
        val data = arrayListOf<CategoryModel>()
        PCProses(view).showCategory(data, "STORE-unknown", db)

        assertEquals(1, view.failureCount)
        val model = view.failureModel!!
        assertEquals(422, model.code)
        assertEquals("No data category.", model.pesan)
        assertNull(model.data)
        assertTrue(data.isEmpty())
    }

    @Test
    fun `editCategory updates the name and always reports true`() {
        saveCategory("Fruits")
        val id = idOf("Fruits")

        assertTrue(PCProses(view).editCategory(id, "Tropical", db))

        val cursor = db.readableDatabase.rawQuery(
            "select name from ${TableClass.category} where id_category = ?", arrayOf(id),
        )
        cursor.moveToFirst()
        assertEquals("Tropical", cursor.getString(0))
        cursor.close()

        // Legacy: the update result is ignored, so an unknown id still
        // reports true. Preserved behaviour-identically.
        assertTrue(PCProses(view).editCategory("C-does-not-exist", "X", db))
    }

    @Test
    fun `deleteCategory removes the row and always reports true`() {
        saveCategory("Fruits")
        val id = idOf("Fruits")

        assertTrue(PCProses(view).deleteCategory(id, db))

        val cursor = db.readableDatabase.rawQuery(
            "select count(*) from ${TableClass.category} where id_category = ?", arrayOf(id),
        )
        cursor.moveToFirst()
        assertEquals(0, cursor.getInt(0))
        cursor.close()

        // Legacy: the delete result is ignored, so an unknown id still
        // reports true. Preserved behaviour-identically.
        assertTrue(PCProses(view).deleteCategory("C-does-not-exist", db))
    }
}
