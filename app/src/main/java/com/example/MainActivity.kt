package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.BodhikijViewModel
import com.example.ui.components.AppBottomBar
import com.example.ui.components.AppTopBar
import com.example.ui.screens.BoonNiyomScreen
import com.example.ui.screens.BookmarksSheet
import com.example.ui.screens.DhammaAssistantScreen
import com.example.ui.screens.DocumentReaderScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.PreceptsScreen
import com.example.ui.screens.QuoteRemindersScreen
import com.example.ui.screens.SearchSheet
import com.example.data.FirebaseService
import com.example.ui.theme.BodhikijTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseService.initialize(this)
        enableEdgeToEdge()
        setContent {
            val viewModel: BodhikijViewModel = viewModel()
            val themeMode by viewModel.themeMode.collectAsState()
            val isLoggedIn by viewModel.isLoggedIn.collectAsState()

            var showSearchSheet by remember { mutableStateOf(false) }
            var showBookmarksSheet by remember { mutableStateOf(false) }

            BodhikijTheme(themeMode = themeMode) {
                if (!isLoggedIn) {
                    LoginScreen(viewModel = viewModel)
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        topBar = {
                            AppTopBar(
                                viewModel = viewModel,
                                onOpenSearch = { showSearchSheet = true },
                                onOpenBookmarks = { showBookmarksSheet = true }
                            )
                        },
                        bottomBar = {
                            AppBottomBar(viewModel = viewModel)
                        }
                    ) { innerPadding ->
                        val activeTab by viewModel.activeTab.collectAsState()

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (activeTab) {
                                0 -> DocumentReaderScreen(viewModel = viewModel)
                                1 -> QuoteRemindersScreen(viewModel = viewModel)
                                2 -> BoonNiyomScreen(viewModel = viewModel)
                                3 -> PreceptsScreen(viewModel = viewModel)
                                4 -> DhammaAssistantScreen(viewModel = viewModel)
                            }
                        }

                        if (showSearchSheet) {
                            SearchSheet(
                                viewModel = viewModel,
                                onDismiss = { showSearchSheet = false }
                            )
                        }

                        if (showBookmarksSheet) {
                            BookmarksSheet(
                                viewModel = viewModel,
                                onDismiss = { showBookmarksSheet = false }
                            )
                        }
                    }
                }
            }
        }
    }
}
