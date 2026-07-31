package com.example.model

enum class DhammaCategory(
    val id: String,
    val titleName: String,
    val iconName: String,
    val description: String
) {
    ALL("ALL", "ทั้งหมด", "apps", "เนื้อหาคำสอนทั้งหมดของโพธิกิจสภา"),
    PANITHAN("PANITHAN", "หมวดปณิธาน", "flag", "ปณิธานการก่อตั้งโพธิกิจสภา และเป้าหมายสภาเพื่อพาคนไปนิพพาน"),
    LOKUTTARA("LOKUTTARA", "หมวดโลกุตรธรรม", "auto_awesome", "สถาปนาโลกุตรธรรม สุญญตานิพพาน และชาคริยาตื่นรู้ตัว"),
    BOONNIYOM("BOONNIYOM", "หมวดกิจกรรมบุญนิยม", "temple_buddhist", "ระบบบุญนิยม ๑๑ ด้าน การค้าต่ำกว่าราคาตลาดและวิถีพึ่งตนเอง"),
    PRACTICE("PRACTICE", "หมวดสัมมาปฏิบัติ & ศีล", "spa", "ศีลนำสู่นิพพาน สัมมาปฏิบัติ และหลักปฏิบัติธรรมในชีวิตประจำวัน")
}

data class DhammaTeachingItem(
    val id: String,
    val category: DhammaCategory,
    val title: String,
    val subTitle: String = "",
    val summary: String,
    val fullParagraphs: List<String>,
    val highlights: List<String> = emptyList(),
    val sourceText: String = "",
    val docPageNum: Int = 1
)

data class QuoteReminder(
    val id: String,
    val number: Int,
    val title: String,
    val content: String,
    val dateText: String = "๑๕ มี.ค. ๓๑",
    val author: String = "พระโพธิรักษ์"
)

data class BoonNiyomAspect(
    val id: Int,
    val name: String,
    val iconName: String,
    val tagLine: String,
    val description: String,
    val corePrinciple: String
)

data class DocumentColumn(
    val title: String,
    val subTitle: String = "",
    val paragraphs: List<String>,
    val highlights: List<String> = emptyList()
)

data class DocumentPage(
    val pageNumber: Int,
    val title: String,
    val dateText: String,
    val locationText: String = "",
    val columnLeft: DocumentColumn,
    val columnMiddle: DocumentColumn,
    val columnRight: DocumentColumn
)
