package com.example.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.TempleBuddhist
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.TempleBuddhist
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.BodhikijViewModel

data class NavTabItem(
    val title: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val tag: String
)

@Composable
fun AppBottomBar(
    viewModel: BodhikijViewModel
) {
    val activeTab by viewModel.activeTab.collectAsState()

    val tabs = listOf(
        NavTabItem("เอกสาร ๓ คอลัมน์", Icons.Filled.Article, Icons.Outlined.Article, "nav_tab_doc"),
        NavTabItem("๙ ข้อคิดเตือนใจ", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "nav_tab_quotes"),
        NavTabItem("บุญนิยม ๑๑ ด้าน", Icons.Filled.TempleBuddhist, Icons.Outlined.TempleBuddhist, "nav_tab_boon"),
        NavTabItem("ศีล & บันทึกตนเอง", Icons.Filled.AutoStories, Icons.Outlined.AutoStories, "nav_tab_precepts"),
        NavTabItem("ถามตอบ AI", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_tab_ai")
    )

    NavigationBar(
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        tabs.forEachIndexed { index, tab ->
            val isSelected = activeTab == index
            NavigationBarItem(
                selected = isSelected,
                onClick = { viewModel.setActiveTab(index) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.title
                    )
                },
                label = {
                    Text(
                        text = tab.title,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.testTag(tab.tag)
            )
        }
    }
}
