package com.example.data

import android.util.Log
import com.example.model.DhammaCategory
import com.example.model.DhammaTeachingItem
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * โครงสร้างข้อมูลสำหรับจัดเก็บคำสอนและเอกสารของพ่อครูสมณะโพธิรักษ์ บน Firebase Firestore
 */
@IgnoreExtraProperties
data class BodhirakTeachingDoc(
    @DocumentId
    val id: String = "",
    val title: String = "",
    val subTitle: String = "",
    val categoryCode: String = DhammaCategory.PANITHAN.id,
    val categoryName: String = DhammaCategory.PANITHAN.titleName,
    val summary: String = "",
    val fullParagraphs: List<String> = emptyList(),
    val highlights: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val author: String = "พ่อครูสมณะโพธิรักษ์",
    val sourceText: String = "",
    val docPageNum: Int = 1,
    val createdTimestamp: Long = System.currentTimeMillis(),
    val updatedTimestamp: Long = System.currentTimeMillis(),
    val viewsCount: Int = 0,
    val isPublished: Boolean = true
) {
    fun toDhammaTeachingItem(): DhammaTeachingItem {
        val catEnum = try {
            DhammaCategory.valueOf(categoryCode)
        } catch (e: Exception) {
            DhammaCategory.ALL
        }
        return DhammaTeachingItem(
            id = id,
            category = catEnum,
            title = title,
            subTitle = subTitle,
            summary = summary,
            fullParagraphs = fullParagraphs,
            highlights = highlights,
            sourceText = sourceText,
            docPageNum = docPageNum
        )
    }

    companion object {
        fun fromDhammaTeachingItem(item: DhammaTeachingItem): BodhirakTeachingDoc {
            val autoTags = mutableSetOf<String>()
            autoTags.add("พ่อครู")
            autoTags.add("สมณะโพธิรักษ์")
            autoTags.add(item.category.titleName)
            autoTags.addAll(item.highlights)
            if (item.title.contains("ปณิธาน")) autoTags.add("ปณิธาน")
            if (item.title.contains("นิพพาน")) autoTags.add("นิพพาน")
            if (item.title.contains("โลกุตระ")) autoTags.add("โลกุตระ")
            if (item.title.contains("ศีล")) autoTags.add("ศีล")
            if (item.title.contains("บุญนิยม")) autoTags.add("บุญนิยม")

            return BodhirakTeachingDoc(
                id = item.id,
                title = item.title,
                subTitle = item.subTitle,
                categoryCode = item.category.id,
                categoryName = item.category.titleName,
                summary = item.summary,
                fullParagraphs = item.fullParagraphs,
                highlights = item.highlights,
                tags = autoTags.toList(),
                author = "พ่อครูสมณะโพธิรักษ์",
                sourceText = item.sourceText,
                docPageNum = item.docPageNum,
                createdTimestamp = System.currentTimeMillis(),
                updatedTimestamp = System.currentTimeMillis()
            )
        }
    }
}

/**
 * โครงสร้างหมวดหมู่คำสอนใน Firestore
 */
@IgnoreExtraProperties
data class BodhirakCategoryDoc(
    @DocumentId
    val code: String = "",
    val nameThai: String = "",
    val description: String = "",
    val iconName: String = "",
    val displayOrder: Int = 0,
    val documentCount: Int = 0
)

/**
 * Repository สำหรับจัดการ Firestore Collection "bodhirak_teachings" และ "bodhirak_categories"
 */
object BodhirakFirestoreRepository {
    private const val TAG = "BodhirakFirestoreRepo"
    const val COLLECTION_TEACHINGS = "bodhirak_teachings"
    const val COLLECTION_CATEGORIES = "bodhirak_categories"

    /**
     * ดึงรายการคำสอนแบบ Real-time Flow
     */
    fun getTeachingsFlow(categoryCode: String = "ALL"): Flow<List<BodhirakTeachingDoc>> = callbackFlow {
        val db = FirebaseService.db
        if (db == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        var query: Query = db.collection(COLLECTION_TEACHINGS)
            .whereEqualTo("isPublished", true)

        if (categoryCode != "ALL") {
            query = query.whereEqualTo("categoryCode", categoryCode)
        }

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Error fetching teachings: ${error.message}")
                trySend(emptyList())
                return@addSnapshotListener
            }

            if (snapshot != null) {
                val list = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(BodhirakTeachingDoc::class.java)
                }
                trySend(list)
            }
        }

        awaitClose { listener.remove() }
    }

    /**
     * ค้นหาคำสอนตามคำค้น (Search Query) ใน Firestore
     */
    suspend fun searchTeachingsInFirestore(searchQuery: String): List<BodhirakTeachingDoc> {
        val db = FirebaseService.db ?: return emptyList()
        if (searchQuery.isBlank()) return emptyList()

        return try {
            val trimmed = searchQuery.trim()
            val snapshot = db.collection(COLLECTION_TEACHINGS)
                .whereEqualTo("isPublished", true)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                doc.toObject(BodhirakTeachingDoc::class.java)
            }.filter { item ->
                item.title.contains(trimmed, ignoreCase = true) ||
                item.summary.contains(trimmed, ignoreCase = true) ||
                item.highlights.any { it.contains(trimmed, ignoreCase = true) } ||
                item.tags.any { it.contains(trimmed, ignoreCase = true) } ||
                item.fullParagraphs.any { it.contains(trimmed, ignoreCase = true) }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error searching teachings in Firestore: ${e.message}")
            emptyList()
        }
    }

    /**
     * อัปโหลด/เมล็ดข้อมูลคำสอนเริ่มต้นลง Firestore Collection "bodhirak_teachings"
     */
    suspend fun seedInitialTeachingsToCloud(): Boolean {
        val db = FirebaseService.db ?: return false
        return try {
            val existingSnapshot = db.collection(COLLECTION_TEACHINGS).limit(1).get().await()
            
            // เมล็ดหมวดหมู่ก่อน
            seedCategoriesToCloud()

            // เมล็ดเอกสารคำสอน
            val batch = db.batch()
            val defaultItems = DhammaRepository.categorizedTeachings.map { 
                BodhirakTeachingDoc.fromDhammaTeachingItem(it) 
            }

            for (item in defaultItems) {
                val docRef = db.collection(COLLECTION_TEACHINGS).document(item.id)
                batch.set(docRef, item)
            }

            batch.commit().await()
            Log.i(TAG, "Successfully seeded ${defaultItems.size} Bodhirak teachings to Firestore")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to seed teachings to Firestore: ${e.message}")
            false
        }
    }

    /**
     * เมล็ดหมวดหมู่ข้อมูล
     */
    private suspend fun seedCategoriesToCloud() {
        val db = FirebaseService.db ?: return
        try {
            val categories = listOf(
                BodhirakCategoryDoc("PANITHAN", "หมวดปณิธาน", "ปณิธานการก่อตั้งโพธิกิจสภา และเป้าหมายสภาเพื่อพาคนไปนิพพาน", "flag", 1, 3),
                BodhirakCategoryDoc("LOKUTTARA", "หมวดโลกุตรธรรม", "สถาปนาโลกุตรธรรม สุญญตานิพพาน และชาคริยาตื่นรู้ตัว", "auto_awesome", 2, 3),
                BodhirakCategoryDoc("BOONNIYOM", "หมวดกิจกรรมบุญนิยม", "ระบบบุญนิยม ๑๑ ด้าน การค้าต่ำกว่าราคาตลาดและวิถีพึ่งตนเอง", "temple_buddhist", 3, 3),
                BodhirakCategoryDoc("PRACTICE", "หมวดสัมมาปฏิบัติ & ศีล", "ศีลนำสู่นิพพาน สัมมาปฏิบัติ และหลักปฏิบัติธรรมในชีวิตประจำวัน", "spa", 4, 3)
            )

            val batch = db.batch()
            for (cat in categories) {
                val ref = db.collection(COLLECTION_CATEGORIES).document(cat.code)
                batch.set(ref, cat)
            }
            batch.commit().await()
        } catch (e: Exception) {
            Log.w(TAG, "Category seed note: ${e.message}")
        }
    }
}
