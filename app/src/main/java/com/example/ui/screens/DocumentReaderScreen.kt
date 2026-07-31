package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.TempleBuddhist
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DhammaRepository
import com.example.model.DhammaCategory
import com.example.model.DhammaTeachingItem
import com.example.model.DocumentColumn
import com.example.model.DocumentPage
import com.example.ui.BodhikijViewModel
import com.example.ui.DocumentViewMode

fun getCategoryIcon(category: DhammaCategory): ImageVector {
    return when (category) {
        DhammaCategory.ALL -> Icons.Default.Apps
        DhammaCategory.PANITHAN -> Icons.Default.Flag
        DhammaCategory.LOKUTTARA -> Icons.Default.AutoAwesome
        DhammaCategory.BOONNIYOM -> Icons.Default.TempleBuddhist
        DhammaCategory.PRACTICE -> Icons.Default.Spa
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DocumentReaderScreen(
    viewModel: BodhikijViewModel
) {
    val selectedPageNum by viewModel.selectedPageNum.collectAsState()
    val fontSizeScale by viewModel.fontSizeScale.collectAsState()
    val viewMode by viewModel.documentViewMode.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()

    val page = DhammaRepository.documentPages.firstOrNull { it.pageNumber == selectedPageNum }
        ?: DhammaRepository.documentPages.first()

    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 800

    var selectedColumnIndex by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Hero Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_buddha_bodhi_tree_1785454095296),
                contentDescription = "พระพุทธเจ้าประทับใต้ต้นศรีมหาโพธิ์ข้างสระบัว",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.15f),
                                Color.Transparent,
                                MaterialTheme.colorScheme.background.copy(alpha = 0.95f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Category,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "จัดหมวดหมู่คำสอนโพธิกิจสภา",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = page.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${page.locationText} • ${page.dateText}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Category Filter Chips Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                .padding(vertical = 8.dp)
        ) {
            Text(
                text = "เลือกหมวดหมู่เนื้อหาคำสอน:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(DhammaCategory.values()) { category ->
                    val isSelected = selectedCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setSelectedCategory(category) },
                        label = {
                            Text(
                                text = category.titleName,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = getCategoryIcon(category),
                                contentDescription = category.titleName,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("filter_chip_${category.name}")
                    )
                }
            }
        }

        // Content Area based on Selected Category
        if (selectedCategory != DhammaCategory.ALL) {
            // Display Filtered Categorized Teachings List
            val filteredTeachings = DhammaRepository.categorizedTeachings.filter { it.category == selectedCategory }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    // Category Banner Description Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = getCategoryIcon(selectedCategory),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = selectedCategory.titleName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = selectedCategory.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                items(filteredTeachings) { teaching ->
                    CategorizedTeachingCard(
                        teaching = teaching,
                        viewModel = viewModel,
                        fontSizeScale = fontSizeScale,
                        bookmarks = bookmarks
                    )
                }
            }
        } else {
            // ALL Selected: Show Document Page Switcher and 3-Column Document View
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Page Tabs
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DhammaRepository.documentPages.forEach { docPage ->
                        val isPageSelected = selectedPageNum == docPage.pageNumber
                        AssistChip(
                            onClick = { viewModel.setSelectedPageNum(docPage.pageNumber) },
                            label = {
                                Text(
                                    text = "ฉบับที่ ${docPage.pageNumber}",
                                    fontWeight = if (isPageSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (isPageSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                            )
                        )
                    }
                }

                // View Mode Switcher
                Row {
                    IconButton(
                        onClick = { viewModel.setDocumentViewMode(DocumentViewMode.COLUMNS_3) },
                        modifier = Modifier.testTag("view_mode_columns")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ViewColumn,
                            contentDescription = "มุมมอง ๓ คอลัมน์",
                            tint = if (viewMode == DocumentViewMode.COLUMNS_3) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    }
                    IconButton(
                        onClick = { viewModel.setDocumentViewMode(DocumentViewMode.CARDS_STACK) },
                        modifier = Modifier.testTag("view_mode_cards")
                    ) {
                        Icon(
                            imageVector = Icons.Default.GridView,
                            contentDescription = "มุมมองการ์ดสรุป",
                            tint = if (viewMode == DocumentViewMode.CARDS_STACK) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            if (isTablet && viewMode == DocumentViewMode.COLUMNS_3) {
                // Tablet Side-by-Side 3 Columns Layout
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ColumnBox(
                        modifier = Modifier.weight(1f),
                        page = page,
                        column = page.columnLeft,
                        columnTag = "คอลัมน์ซ้าย",
                        categoryBadge = "หมวดโลกุตรธรรม & ชาคริยา",
                        viewModel = viewModel,
                        fontSizeScale = fontSizeScale,
                        bookmarks = bookmarks
                    )
                    ColumnBox(
                        modifier = Modifier.weight(1f),
                        page = page,
                        column = page.columnMiddle,
                        columnTag = "คอลัมน์กลาง",
                        categoryBadge = "หมวดปณิธาน & สภา",
                        viewModel = viewModel,
                        fontSizeScale = fontSizeScale,
                        bookmarks = bookmarks
                    )
                    ColumnBox(
                        modifier = Modifier.weight(1f),
                        page = page,
                        column = page.columnRight,
                        columnTag = "คอลัมน์ขวา",
                        categoryBadge = "หมวดโลกุตรธรรม & บุญนิยม",
                        viewModel = viewModel,
                        fontSizeScale = fontSizeScale,
                        bookmarks = bookmarks
                    )
                }
            } else {
                // Mobile Layout
                if (viewMode == DocumentViewMode.COLUMNS_3) {
                    TabRow(selectedTabIndex = selectedColumnIndex) {
                        Tab(
                            selected = selectedColumnIndex == 0,
                            onClick = { selectedColumnIndex = 0 },
                            text = { Text("ซ้าย: ชาคริยา") }
                        )
                        Tab(
                            selected = selectedColumnIndex == 1,
                            onClick = { selectedColumnIndex = 1 },
                            text = { Text("กลาง: โพธิกิจสภา") }
                        )
                        Tab(
                            selected = selectedColumnIndex == 2,
                            onClick = { selectedColumnIndex = 2 },
                            text = { Text("ขวา: โลกุตรธรรม") }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        when (selectedColumnIndex) {
                            0 -> ColumnBox(
                                page = page,
                                column = page.columnLeft,
                                columnTag = "คอลัมน์ซ้าย",
                                categoryBadge = "หมวดโลกุตรธรรม & ชาคริยา",
                                viewModel = viewModel,
                                fontSizeScale = fontSizeScale,
                                bookmarks = bookmarks
                            )
                            1 -> ColumnBox(
                                page = page,
                                column = page.columnMiddle,
                                columnTag = "คอลัมน์กลาง",
                                categoryBadge = "หมวดปณิธาน & สภา",
                                viewModel = viewModel,
                                fontSizeScale = fontSizeScale,
                                bookmarks = bookmarks
                            )
                            2 -> ColumnBox(
                                page = page,
                                column = page.columnRight,
                                columnTag = "คอลัมน์ขวา",
                                categoryBadge = "หมวดโลกุตรธรรม & บุญนิยม",
                                viewModel = viewModel,
                                fontSizeScale = fontSizeScale,
                                bookmarks = bookmarks
                            )
                        }
                    }
                } else {
                    // Cards Stack View Mode
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ColumnBox(
                            page = page,
                            column = page.columnLeft,
                            columnTag = "คอลัมน์ซ้าย",
                            categoryBadge = "หมวดโลกุตรธรรม & ชาคริยา",
                            viewModel = viewModel,
                            fontSizeScale = fontSizeScale,
                            bookmarks = bookmarks
                        )
                        ColumnBox(
                            page = page,
                            column = page.columnMiddle,
                            columnTag = "คอลัมน์กลาง",
                            categoryBadge = "หมวดปณิธาน & สภา",
                            viewModel = viewModel,
                            fontSizeScale = fontSizeScale,
                            bookmarks = bookmarks
                        )
                        ColumnBox(
                            page = page,
                            column = page.columnRight,
                            columnTag = "คอลัมน์ขวา",
                            categoryBadge = "หมวดโลกุตรธรรม & บุญนิยม",
                            viewModel = viewModel,
                            fontSizeScale = fontSizeScale,
                            bookmarks = bookmarks
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategorizedTeachingCard(
    teaching: DhammaTeachingItem,
    viewModel: BodhikijViewModel,
    fontSizeScale: Float,
    bookmarks: List<com.example.data.BookmarkEntity>
) {
    val isBookmarked = bookmarks.any { it.id == teaching.id }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Category Badge & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = getCategoryIcon(teaching.category),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = teaching.category.titleName,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                Row {
                    IconButton(
                        onClick = {
                            val speechText = "${teaching.title}. ${teaching.summary}. ${teaching.fullParagraphs.joinToString(" ")}"
                            viewModel.speakText(speechText)
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "อ่านออกเสียงคำสอนนี้",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            viewModel.toggleBookmark(
                                id = teaching.id,
                                title = teaching.title,
                                content = teaching.summary,
                                category = teaching.category.titleName,
                                docId = teaching.docPageNum
                            )
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "บุ๊กมาร์กคำสอนนี้",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title & Subtitle
            Text(
                text = teaching.title,
                fontSize = (18 * fontSizeScale).sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            if (teaching.subTitle.isNotBlank()) {
                Text(
                    text = teaching.subTitle,
                    fontSize = (13 * fontSizeScale).sp,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Summary Box
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = teaching.summary,
                    fontSize = (14 * fontSizeScale).sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = (20 * fontSizeScale).sp,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Full Paragraphs
            teaching.fullParagraphs.forEach { para ->
                Text(
                    text = "• $para",
                    fontSize = (14 * fontSizeScale).sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = (22 * fontSizeScale).sp,
                    modifier = Modifier.padding(vertical = 3.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Highlight Tags
            if (teaching.highlights.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    teaching.highlights.forEach { tag ->
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        ) {
                            Text(
                                text = "#$tag",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // Source & Jump Button
            if (teaching.sourceText.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ที่มา: ${teaching.sourceText}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )

                    AssistChip(
                        onClick = {
                            viewModel.setSelectedPageNum(teaching.docPageNum)
                            viewModel.setSelectedCategory(DhammaCategory.ALL)
                        },
                        label = {
                            Text("ดูในฉบับที่ ${teaching.docPageNum}", fontSize = 11.sp)
                        },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ColumnBox(
    modifier: Modifier = Modifier,
    page: DocumentPage,
    column: DocumentColumn,
    columnTag: String,
    categoryBadge: String = "",
    viewModel: BodhikijViewModel,
    fontSizeScale: Float,
    bookmarks: List<com.example.data.BookmarkEntity>
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = columnTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (categoryBadge.isNotBlank()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.secondaryContainer,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = categoryBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                IconButton(
                    onClick = {
                        val fullText = "${column.title}. ${column.paragraphs.joinToString(" ")}"
                        viewModel.speakText(fullText)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "อ่านออกเสียงทั้งคอลัมน์",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = column.title,
                fontSize = (20 * fontSizeScale).sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                lineHeight = (26 * fontSizeScale).sp
            )

            if (column.subTitle.isNotBlank()) {
                Text(
                    text = column.subTitle,
                    fontSize = (14 * fontSizeScale).sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            )

            Spacer(modifier = Modifier.height(12.dp))

            column.paragraphs.forEachIndexed { index, paragraph ->
                val bookmarkId = "doc${page.pageNumber}_${columnTag}_$index"
                val isBookmarked = bookmarks.any { it.id == bookmarkId }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = paragraph,
                                fontSize = (16 * fontSizeScale).sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = (24 * fontSizeScale).sp,
                                modifier = Modifier.weight(1f)
                            )

                            Row {
                                IconButton(
                                    onClick = { viewModel.speakText(paragraph) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VolumeUp,
                                        contentDescription = "อ่านย่อหน้านี้",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        viewModel.toggleBookmark(
                                            id = bookmarkId,
                                            title = column.title,
                                            content = paragraph,
                                            category = columnTag,
                                            docId = page.pageNumber
                                        )
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = "บุ๊กมาร์กย่อหน้านี้",
                                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
