package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BookmarkEntity
import com.example.data.DhammaRepository
import com.example.data.GeminiService
import com.example.data.NoteEntity
import com.example.data.PreceptLogEntity
import com.example.model.BoonNiyomAspect
import com.example.model.DhammaCategory
import com.example.model.DhammaTeachingItem
import com.example.model.DocumentPage
import com.example.model.QuoteReminder
import com.example.ui.theme.AppThemeMode
import com.example.util.TtsManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class DocumentViewMode {
    COLUMNS_3, CARDS_STACK
}

data class ChatMessage(
    val sender: String, // "USER" or "ASSISTANT"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class SearchResultItem(
    val id: String,
    val title: String,
    val snippet: String,
    val category: String,
    val docPage: Int = 1
)

class BodhikijViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val dao = db.bodhikijDao()

    val ttsManager = TtsManager(application)

    // Theme & Reading Settings
    private val _themeMode = MutableStateFlow(AppThemeMode.LIGHT)
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _fontSizeScale = MutableStateFlow(1.0f)
    val fontSizeScale: StateFlow<Float> = _fontSizeScale.asStateFlow()

    // Navigation & View Modes
    private val _activeTab = MutableStateFlow(0)
    val activeTab: StateFlow<Int> = _activeTab.asStateFlow()

    // Login Authentication State
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _userName = MutableStateFlow("ญาติธรรมโพธิกิจ")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userRole = MutableStateFlow("สมาชิกโพธิกิจสภา")
    val userRole: StateFlow<String> = _userRole.asStateFlow()

    private val _selectedPageNum = MutableStateFlow(1)
    val selectedPageNum: StateFlow<Int> = _selectedPageNum.asStateFlow()

    private val _documentViewMode = MutableStateFlow(DocumentViewMode.COLUMNS_3)
    val documentViewMode: StateFlow<DocumentViewMode> = _documentViewMode.asStateFlow()

    // Dhamma Category Filter
    private val _selectedCategory = MutableStateFlow(DhammaCategory.ALL)
    val selectedCategory: StateFlow<DhammaCategory> = _selectedCategory.asStateFlow()

    // Selected Boon Niyom Item for detail dialog
    private val _selectedBoonNiyom = MutableStateFlow<BoonNiyomAspect?>(null)
    val selectedBoonNiyom: StateFlow<BoonNiyomAspect?> = _selectedBoonNiyom.asStateFlow()

    // Daily Quote Card
    private val _dailyQuote = MutableStateFlow(DhammaRepository.quoteReminders.random())
    val dailyQuote: StateFlow<QuoteReminder> = _dailyQuote.asStateFlow()

    // Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SearchResultItem>>(emptyList())
    val searchResults: StateFlow<List<SearchResultItem>> = _searchResults.asStateFlow()

    // Room Persistent Data
    val bookmarks: StateFlow<List<BookmarkEntity>> = dao.getAllBookmarks().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val notes: StateFlow<List<NoteEntity>> = dao.getAllNotes().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val preceptLogs: StateFlow<List<PreceptLogEntity>> = dao.getRecentPreceptLogs().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // AI Chat Messages
    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                sender = "ASSISTANT",
                text = "เจริญธรรมครับ ยินดีต้อนรับสู่ 'โพธิกิจสภา' สอบถามข้อสงสัยเกี่ยวกับ โลกุตรธรรม สัปปุริสธรรม ๗ กิจกรรมบุญนิยม หรือแนวคิดการตื่นรู้ (ชาคริยา) ได้เลยครับ"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    init {
        // Load initial precept log for today
        loadTodayPreceptLog()
    }

    fun setThemeMode(mode: AppThemeMode) {
        _themeMode.value = mode
    }

    fun setFontSizeScale(scale: Float) {
        _fontSizeScale.value = scale
    }

    fun setActiveTab(index: Int) {
        _activeTab.value = index
    }

    fun login(username: String, pin: String): Boolean {
        if (username.isBlank()) return false
        _userName.value = username.trim()
        _userRole.value = "สมาชิกโพธิกิจสภา"
        _isLoggedIn.value = true
        return true
    }

    fun loginAsGuest() {
        _userName.value = "อาคันตุกะสาธุชน"
        _userRole.value = "ผู้เยี่ยมชมทั่วไป"
        _isLoggedIn.value = true
    }

    fun logout() {
        _isLoggedIn.value = false
    }

    fun setSelectedPageNum(pageNum: Int) {
        _selectedPageNum.value = pageNum
    }

    fun setDocumentViewMode(mode: DocumentViewMode) {
        _documentViewMode.value = mode
    }

    fun setSelectedCategory(category: DhammaCategory) {
        _selectedCategory.value = category
    }

    fun selectBoonNiyom(aspect: BoonNiyomAspect?) {
        _selectedBoonNiyom.value = aspect
    }

    fun drawRandomDailyQuote() {
        _dailyQuote.value = DhammaRepository.quoteReminders.random()
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }

        val results = mutableListOf<SearchResultItem>()
        val q = query.trim().lowercase()

        // Search Quotes
        DhammaRepository.quoteReminders.forEach { quote ->
            if (quote.content.lowercase().contains(q) || quote.title.lowercase().contains(q)) {
                results.add(
                    SearchResultItem(
                        id = quote.id,
                        title = "ข้อคิดเตือนใจที่ ${quote.number}: ${quote.title}",
                        snippet = quote.content,
                        category = "ข้อคิดเตือนใจ (ชาคริยา)",
                        docPage = 1
                    )
                )
            }
        }

        // Search Document Pages
        DhammaRepository.documentPages.forEach { page ->
            listOf(page.columnLeft, page.columnMiddle, page.columnRight).forEach { col ->
                col.paragraphs.forEachIndexed { idx, paragraph ->
                    if (paragraph.lowercase().contains(q)) {
                        results.add(
                            SearchResultItem(
                                id = "doc${page.pageNumber}_${col.title}_$idx",
                                title = "${page.title} - ${col.title}",
                                snippet = paragraph,
                                category = "เอกสารฉบับที่ ${page.pageNumber}",
                                docPage = page.pageNumber
                            )
                        )
                    }
                }
            }
        }

        // Search Boon Niyom
        DhammaRepository.boonNiyomAspects.forEach { boon ->
            if (boon.name.lowercase().contains(q) || boon.description.lowercase().contains(q) || boon.corePrinciple.lowercase().contains(q)) {
                results.add(
                    SearchResultItem(
                        id = "boon_${boon.id}",
                        title = "กิจกรรมบุญนิยม ด้านที่ ${boon.id}: ${boon.name}",
                        snippet = boon.description,
                        category = "กิจกรรมบุญนิยม ๑๑ ด้าน",
                        docPage = 2
                    )
                )
            }
        }

        _searchResults.value = results
    }

    fun toggleBookmark(id: String, title: String, content: String, category: String, docId: Int) {
        viewModelScope.launch {
            val isExisting = bookmarks.value.any { it.id == id }
            if (isExisting) {
                dao.deleteBookmarkById(id)
            } else {
                dao.insertBookmark(
                    BookmarkEntity(
                        id = id,
                        docId = docId,
                        title = title,
                        content = content,
                        category = category
                    )
                )
            }
        }
    }

    fun addNote(title: String, content: String, relatedTopic: String = "") {
        viewModelScope.launch {
            dao.insertNote(
                NoteEntity(
                    title = title,
                    content = content,
                    relatedTopic = relatedTopic
                )
            )
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            dao.deleteNote(note)
        }
    }

    private fun getTodayDateIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    private fun loadTodayPreceptLog() {
        viewModelScope.launch {
            val today = getTodayDateIso()
            val existing = dao.getPreceptLogByDate(today)
            if (existing == null) {
                dao.insertPreceptLog(PreceptLogEntity(dateIso = today))
            }
        }
    }

    fun updateTodayPrecept(
        preceptCount: Int,
        p1: Boolean, p2: Boolean, p3: Boolean, p4: Boolean, p5: Boolean,
        p6: Boolean = true, p7: Boolean = true, p8: Boolean = true,
        reflectionText: String
    ) {
        viewModelScope.launch {
            val today = getTodayDateIso()
            dao.insertPreceptLog(
                PreceptLogEntity(
                    dateIso = today,
                    preceptCount = preceptCount,
                    p1Kept = p1,
                    p2Kept = p2,
                    p3Kept = p3,
                    p4Kept = p4,
                    p5Kept = p5,
                    p6Kept = p6,
                    p7Kept = p7,
                    p8Kept = p8,
                    reflectionText = reflectionText
                )
            )
        }
    }

    fun askAiAssistant(question: String) {
        if (question.isBlank() || _isAiLoading.value) return

        val userMessage = ChatMessage("USER", question)
        _chatMessages.value = _chatMessages.value + userMessage
        _isAiLoading.value = true

        viewModelScope.launch {
            val answer = GeminiService.askDhammaAssistant(question)
            val assistantMessage = ChatMessage("ASSISTANT", answer)
            _chatMessages.value = _chatMessages.value + assistantMessage
            _isAiLoading.value = false
        }
    }

    fun speakText(text: String) {
        ttsManager.speak(text)
    }

    fun stopSpeaking() {
        ttsManager.stop()
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.release()
    }
}
