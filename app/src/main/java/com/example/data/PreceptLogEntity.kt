package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "precept_logs")
data class PreceptLogEntity(
    @PrimaryKey val dateIso: String, // e.g. "2026-07-30"
    val preceptCount: Int = 5, // 5 or 8 or 10
    val p1Kept: Boolean = true, // เว้นการฆ่าสัตว์
    val p2Kept: Boolean = true, // เว้นการลักทรัพย์
    val p3Kept: Boolean = true, // เว้นการผิดประเวณี / เมถุน
    val p4Kept: Boolean = true, // เว้นการพูดโกหก / มุสา
    val p5Kept: Boolean = true, // เว้นสุรายาเสพติด / สิ่งเสพติด
    val p6Kept: Boolean = true, // เว้นวิกาลโภชนา (ศีล 8)
    val p7Kept: Boolean = true, // เว้นดูการละเล่น / แต่งตัว (ศีล 8)
    val p8Kept: Boolean = true, // เว้นที่นอนสูงใหญ่ (ศีล 8)
    val reflectionText: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
