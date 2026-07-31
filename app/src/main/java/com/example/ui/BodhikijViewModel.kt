package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BodhirakFirestoreRepository
import com.example.data.BookmarkEntity
import com.example.data.DhammaRepository
import com.example.data.FirebaseService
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

    // Login Authentication & Firebase State
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _userName = MutableStateFlow("ญาติธรรมโพธิกิจ")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userEmail = MutableStateFlow("")
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    private val _userRole = MutableStateFlow("สมาชิกโพธิกิจสภา")
    val userRole: StateFlow<String> = _userRole.asStateFlow()

    private val _userId = MutableStateFlow("")
    val userId: StateFlow<String> = _userId.asStateFlow()

    private val _firebaseStatusText = MutableStateFlow("พร้อมเชื่อมต่อ Firebase Firestore")
    val firebaseStatusText: StateFlow<String> = _firebaseStatusText.asStateFlow()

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
        checkExistingFirebaseSession()
    }

    private fun checkExistingFirebaseSession() {
        val currentUser = FirebaseService.currentUser
        if (currentUser != null) {
            _userId.value = currentUser.uid
            _userEmail.value = currentUser.email ?: ""
            _userName.value = currentUser.displayName ?: currentUser.email?.substringBefore("@") ?: "ญาติธรรมโพธิกิจ"
            _userRole.value = if (currentUser.isAnonymous) "อาคันตุกะสาธุชน (Anonymous)" else "สมาชิกโพธิกิจสภา"
            _isLoggedIn.value = true
            _firebaseStatusText.value = "เชื่อมต่อ Firebase Firestore เรียบร้อย"
            viewModelScope.launch {
                syncUserDataFromFirestore(currentUser.uid)
                BodhirakFirestoreRepository.seedInitialTeachingsToCloud()
            }
        }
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

    fun register(name: String, email: String, password: String, onComplete: (Boolean, String?) -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            onComplete(false, "กรุณากรอกอีเมลและรหัสผ่านให้ครบถ้วน")
            return
        }
        if (password.length < 6) {
            onComplete(false, "รหัสผ่านต้องมีความยาวอย่างน้อย ๖ ตัวอักษร")
            return
        }

        val auth = FirebaseService.auth
        if (auth != null) {
            auth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener { authResult ->
                    val user = authResult.user
                    if (user != null) {
                        _userId.value = user.uid
                        _userEmail.value = user.email ?: email.trim()
                        _userName.value = name.ifBlank { email.substringBefore("@") }.trim()
                        _userRole.value = "สมาชิกโพธิกิจสภา"
                        _isLoggedIn.value = true
                        _firebaseStatusText.value = "ลงทะเบียนบัญชีใหม่บน Firebase คลาวด์สำเร็จ"

                        viewModelScope.launch {
                            FirebaseService.saveUserProfile(user.uid, _userName.value, _userEmail.value, "สมาชิกโพธิกิจสภา")
                            syncUserDataFromFirestore(user.uid)
                        }
                        onComplete(true, null)
                    } else {
                        onComplete(false, "ไม่สามารถสร้างบัญชีผู้ใช้ได้")
                    }
                }
                .addOnFailureListener { e ->
                    onComplete(false, e.localizedMessage ?: "การลงทะเบียนล้มเหลว กรุณาตรวจสอบอีเมลหรืออินเทอร์เน็ต")
                }
        } else {
            // Local fallback register
            _userId.value = "local_usr_${System.currentTimeMillis()}"
            _userEmail.value = email.trim()
            _userName.value = name.ifBlank { "ญาติธรรมใหม่" }.trim()
            _userRole.value = "สมาชิกโพธิกิจสภา (Local Mode)"
            _isLoggedIn.value = true
            _firebaseStatusText.value = "ลงทะเบียนโหมดท้องถิ่น (Local Room Storage)"
            onComplete(true, null)
        }
    }

    fun forceSyncCloud() {
        val uid = _userId.value
        if (uid.isNotBlank()) {
            _firebaseStatusText.value = "กำลังซิงค์ข้อมูลกับ Firebase คลาวด์..."
            viewModelScope.launch {
                syncUserDataFromFirestore(uid)
                BodhirakFirestoreRepository.seedInitialTeachingsToCloud()
                _firebaseStatusText.value = "ซิงค์คำสอนพ่อครูและข้อมูลผู้ใช้กับ Firebase สำเร็จ"
            }
        }
    }

    fun login(usernameOrEmail: String, pinOrPassword: String, onComplete: (Boolean, String?) -> Unit) {
        if (usernameOrEmail.isBlank()) {
            onComplete(false, "กรุณากรอกอีเมลหรือชื่อผู้ใช้")
            return
        }

        val formattedEmail = if (usernameOrEmail.contains("@")) usernameOrEmail.trim() else "${usernameOrEmail.trim().lowercase().replace(" ", "")}@bodhikij.org"
        val password = if (pinOrPassword.length < 6) "pass123456" else pinOrPassword

        val auth = FirebaseService.auth
        if (auth != null) {
            auth.signInWithEmailAndPassword(formattedEmail, password)
                .addOnSuccessListener { authResult ->
                    val user = authResult.user
                    if (user != null) {
                        _userId.value = user.uid
                        _userEmail.value = user.email ?: formattedEmail
                        _userName.value = usernameOrEmail.trim()
                        _userRole.value = "สมาชิกโพธิกิจสภา"
                        _isLoggedIn.value = true
                        _firebaseStatusText.value = "ซิงค์ข้อมูลกับ Firebase Firestore แล้ว"

                        viewModelScope.launch {
                            FirebaseService.saveUserProfile(user.uid, usernameOrEmail.trim(), user.email ?: formattedEmail, "สมาชิกโพธิกิจสภา")
                            syncUserDataFromFirestore(user.uid)
                        }
                        onComplete(true, null)
                    } else {
                        onComplete(false, "เกิดข้อผิดพลาดในการรับข้อมูลผู้ใช้")
                    }
                }
                .addOnFailureListener { e ->
                    // Fallback create user if account doesn't exist yet
                    auth.createUserWithEmailAndPassword(formattedEmail, password)
                        .addOnSuccessListener { authResult ->
                            val user = authResult.user
                            if (user != null) {
                                _userId.value = user.uid
                                _userEmail.value = user.email ?: formattedEmail
                                _userName.value = usernameOrEmail.trim()
                                _userRole.value = "สมาชิกโพธิกิจสภา"
                                _isLoggedIn.value = true
                                _firebaseStatusText.value = "ลงทะเบียนและเชื่อมต่อ Firebase สำเร็จ"

                                viewModelScope.launch {
                                    FirebaseService.saveUserProfile(user.uid, usernameOrEmail.trim(), user.email ?: formattedEmail, "สมาชิกโพธิกิจสภา")
                                    syncUserDataFromFirestore(user.uid)
                                }
                                onComplete(true, null)
                            }
                        }
                        .addOnFailureListener {
                            // Offline or local fallback login
                            _userId.value = "local_${System.currentTimeMillis()}"
                            _userEmail.value = formattedEmail
                            _userName.value = usernameOrEmail.trim()
                            _userRole.value = "สมาชิกโพธิกิจสภา (Local Mode)"
                            _isLoggedIn.value = true
                            _firebaseStatusText.value = "เข้าใช้งานโหมดท้องถิ่น (Local Persistence)"
                            onComplete(true, null)
                        }
                }
        } else {
            // Local fallback
            _userId.value = "local_usr"
            _userEmail.value = formattedEmail
            _userName.value = usernameOrEmail.trim()
            _userRole.value = "สมาชิกโพธิกิจสภา (Local Mode)"
            _isLoggedIn.value = true
            _firebaseStatusText.value = "เข้าใช้งานโหมดท้องถิ่น (Local Room Persistence)"
            onComplete(true, null)
        }
    }

    fun loginAsGuest() {
        val auth = FirebaseService.auth
        if (auth != null) {
            auth.signInAnonymously().addOnCompleteListener { task ->
                val user = task.result?.user
                _userId.value = user?.uid ?: "guest_local"
                _userEmail.value = "guest@bodhikij.org"
                _userName.value = "อาคันตุกะสาธุชน"
                _userRole.value = "ผู้เยี่ยมชมทั่วไป"
                _isLoggedIn.value = true
                _firebaseStatusText.value = "เข้าใช้งานแบบ Guest (Firebase Anonymous Sync)"
                if (user != null) {
                    syncUserDataFromFirestore(user.uid)
                }
            }
        } else {
            _userId.value = "guest_local"
            _userEmail.value = "guest@bodhikij.org"
            _userName.value = "อาคันตุกะสาธุชน"
            _userRole.value = "ผู้เยี่ยมชมทั่วไป"
            _isLoggedIn.value = true
            _firebaseStatusText.value = "เข้าใช้งานแบบ Guest (Local DB Mode)"
        }
    }

    fun logout() {
        FirebaseService.auth?.signOut()
        _isLoggedIn.value = false
        _userId.value = ""
        _userEmail.value = ""
        _firebaseStatusText.value = "ออกจากระบบแล้ว"
    }

    private fun syncUserDataFromFirestore(uid: String) {
        viewModelScope.launch {
            try {
                val cloudBookmarks = FirebaseService.fetchBookmarksFromFirestore(uid)
                cloudBookmarks.forEach { b -> dao.insertBookmark(b) }

                val cloudNotes = FirebaseService.fetchNotesFromFirestore(uid)
                cloudNotes.forEach { n -> dao.insertNote(n) }

                val cloudPrecepts = FirebaseService.fetchPreceptLogsFromFirestore(uid)
                cloudPrecepts.forEach { p -> dao.insertPreceptLog(p) }

                _firebaseStatusText.value = "ซิงค์ข้อมูลกับ Firebase Firestore สำเร็จ"
            } catch (e: Exception) {
                _firebaseStatusText.value = "ใช้ข้อมูลบันทึกในเครื่อง (Offline Mode)"
            }
        }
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
            val uid = _userId.value
            if (isExisting) {
                dao.deleteBookmarkById(id)
                if (uid.isNotBlank()) {
                    FirebaseService.deleteBookmarkFromFirestore(uid, id)
                }
            } else {
                val entity = BookmarkEntity(
                    id = id,
                    docId = docId,
                    title = title,
                    content = content,
                    category = category
                )
                dao.insertBookmark(entity)
                if (uid.isNotBlank()) {
                    FirebaseService.syncBookmarkToFirestore(uid, entity)
                }
            }
        }
    }

    fun addNote(title: String, content: String, relatedTopic: String = "") {
        viewModelScope.launch {
            val entity = NoteEntity(
                title = title,
                content = content,
                relatedTopic = relatedTopic
            )
            val newId = dao.insertNote(entity)
            val uid = _userId.value
            if (uid.isNotBlank()) {
                FirebaseService.syncNoteToFirestore(uid, entity.copy(id = newId))
            }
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
            val entity = PreceptLogEntity(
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
            dao.insertPreceptLog(entity)
            val uid = _userId.value
            if (uid.isNotBlank()) {
                FirebaseService.syncPreceptLogToFirestore(uid, entity)
            }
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
