package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String, // e.g. "doc1_col_left_1"
    val docId: Int, // 1 or 2
    val title: String,
    val content: String,
    val category: String, // "ข้อคิดเตือนใจ", "นิยามสภา", "โลกุตรธรรม", "ปณิธาน", "บุญนิยม"
    val timestamp: Long = System.currentTimeMillis()
)
