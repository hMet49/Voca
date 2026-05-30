package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppSettings
import com.example.data.model.Word
import com.example.data.repository.WordRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

// Data structures for the Quiz/Test feature
data class QuizQuestion(
    val word: Word,
    val options: List<String>, // 4 choices (Turkish translations)
    val correctIndex: Int
)

data class QuizState(
    val isRunning: Boolean = false,
    val selectedLevels: Set<String> = setOf("A1", "A2", "B1"),
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null, // null until they select an option
    val isShowingAnswer: Boolean = false, // true after they select, shows correct (green)/wrong (red) states
    val correctCount: Int = 0,
    val totalCount: Int = 0
)

class VocaViewModel(private val repository: WordRepository) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.allWords.first().let { currentWords ->
                if (currentWords.isEmpty()) {
                    seedDefaultWords()
                }
            }
        }
    }

    private suspend fun seedDefaultWords() {
        val a1Words = listOf(
            Pair("Book", "Kitap"),
            Pair("Pen", "Kalem"),
            Pair("Apple", "Elma"),
            Pair("Dog", "Köpek"),
            Pair("Cat", "Kedi"),
            Pair("Water", "Su"),
            Pair("House", "Ev"),
            Pair("Milk", "Süt"),
            Pair("School", "Okul"),
            Pair("Teacher", "Öğretmen"),
            Pair("Student", "Öğrenci"),
            Pair("Friend", "Arkadaş"),
            Pair("Family", "Aile"),
            Pair("Car", "Araba"),
            Pair("Bread", "Ekmek"),
            Pair("Child", "Çocuk"),
            Pair("Name", "İsim"),
            Pair("Day", "Gün"),
            Pair("City", "Şehir"),
            Pair("Clock", "Saat")
        )

        val a2Words = listOf(
            Pair("Window", "Pencere"),
            Pair("Kitchen", "Mutfak"),
            Pair("Journey", "Yolculuk"),
            Pair("Weather", "Hava durumu"),
            Pair("Answer", "Cevap"),
            Pair("Question", "Soru"),
            Pair("Holiday", "Tatil"),
            Pair("Country", "Ülke"),
            Pair("Hospital", "Hastane"),
            Pair("Market", "Market"),
            Pair("Garden", "Bahçe"),
            Pair("Breakfast", "Kahvaltı"),
            Pair("Cinema", "Sinema"),
            Pair("Library", "Kütüphane"),
            Pair("Season", "Mevsim"),
            Pair("Animal", "Hayvan"),
            Pair("Uniform", "Üniforma"),
            Pair("Village", "Köy"),
            Pair("Office", "Ofis"),
            Pair("Custom", "Gelenek")
        )

        val b1Words = listOf(
            Pair("Achieve", "Başarmak"),
            Pair("Behavior", "Davranış"),
            Pair("Challenge", "Zorluk"),
            Pair("Decision", "Karar"),
            Pair("Education", "Eğitim"),
            Pair("Environment", "Çevre"),
            Pair("Government", "Hükümet"),
            Pair("Knowledge", "Bilgi"),
            Pair("Opportunity", "Fırsat"),
            Pair("Persuade", "İkna etmek"),
            Pair("Recommend", "Tavsiye etmek"),
            Pair("Suggestion", "Öneri"),
            Pair("Society", "Toplum"),
            Pair("Substance", "Madde"),
            Pair("Beautiful", "Güzel"),
            Pair("Necessary", "Gerekli"),
            Pair("Volunteer", "Gönüllü"),
            Pair("Translate", "Çevirmek"),
            Pair("Experience", "Deneyim"),
            Pair("Connection", "Bağlantı")
        )

        insertWordsList(a1Words, "A1")
        insertWordsList(a2Words, "A2")
        insertWordsList(b1Words, "B1")
    }

    private suspend fun insertWordsList(words: List<Pair<String, String>>, level: String) {
        for (p in words) {
            repository.insertWord(
                Word(
                    english = p.first.trim(),
                    turkish = p.second.trim(),
                    level = level,
                    isSolved = false,
                    isUserAdded = false
                )
            )
        }
    }

    // --- WORDS FLOW & FILTERING ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedLevelFilter = MutableStateFlow("Tümü") // "Tümü", "A1", "A2", "B1"
    val selectedLevelFilter: StateFlow<String> = _selectedLevelFilter.asStateFlow()

    private val _showOnlySolvedFilter = MutableStateFlow<Boolean?>(null) // null = all, true = only solved, false = only unsolved
    val showSolvedFilter: StateFlow<Boolean?> = _showOnlySolvedFilter.asStateFlow()

    // Fully reactive word list filtered by search query, level, and solved status
    val filteredWords: StateFlow<List<Word>> = combine(
        repository.allWords,
        _searchQuery,
        _selectedLevelFilter,
        _showOnlySolvedFilter
    ) { words, query, level, onlySolved ->
        words.filter { word ->
            // Search filter
            val matchesSearch = query.isBlank() || 
                    word.english.contains(query, ignoreCase = true) || 
                    word.turkish.contains(query, ignoreCase = true)
            
            // Level filter
            val matchesLevel = level == "Tümü" || word.level == level
            
            // Solved status filter
            val matchesSolved = onlySolved == null || word.isSolved == onlySolved

            matchesSearch && matchesLevel && matchesSolved
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Easy access to all loaded words for calculations
    val allWords: StateFlow<List<Word>> = repository.allWords.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )

    // --- LEARNING STATISTICS FLOWS ---
    val learningStats: StateFlow<Map<String, Float>> = repository.allWords.map { words ->
        if (words.isEmpty()) return@map emptyMap()
        
        val stats = mutableMapOf<String, Float>()
        
        // Overall percentage
        val totalSolved = words.count { it.isSolved }
        stats["Genel"] = if (words.isNotEmpty()) totalSolved.toFloat() / words.size else 0f
        
        // Level percentages
        val levels = listOf("A1", "A2", "B1")
        for (lvl in levels) {
            val lvlWords = words.filter { it.level == lvl }
            val lvlSolved = lvlWords.count { it.isSolved }
            stats[lvl] = if (lvlWords.isNotEmpty()) lvlSolved.toFloat() / lvlWords.size else 0f
        }
        
        // Daily goal / today's mock dynamic rate
        // We can base it on solved count in the database
        stats["Günlük"] = if (totalSolved > 0) {
            // A pseudo-completion progress towards a daily goal (e.g. 5 words)
            (totalSolved % 5).toFloat() / 5f
        } else {
            0f
        }

        stats
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())


    // --- APP SETTINGS FLOW ---
    val appSettings: StateFlow<AppSettings> = repository.appSettingsFlow
        .map { it ?: AppSettings() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())


    // --- QUIZ / TEST FLOW ---
    private val _quizState = MutableStateFlow(QuizState())
    val quizState: StateFlow<QuizState> = _quizState.asStateFlow()

    // --- FUNCTIONS ---

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setLevelFilter(level: String) {
        _selectedLevelFilter.value = level
    }

    fun toggleSolvedFilter() {
        _showOnlySolvedFilter.value = when (_showOnlySolvedFilter.value) {
            null -> true      // only solved
            true -> false     // only unsolved
            false -> null     // all
        }
    }

    fun setSolvedFilter(value: Boolean?) {
        _showOnlySolvedFilter.value = value
    }

    // Settings actions
    fun toggleDarkMode() {
        viewModelScope.launch {
            val current = appSettings.value
            repository.updateAppSettings(current.copy(isDarkMode = !current.isDarkMode))
        }
    }

    fun toggleNotifications() {
        viewModelScope.launch {
            val current = appSettings.value
            repository.updateAppSettings(current.copy(isNotificationsEnabled = !current.isNotificationsEnabled))
        }
    }

    // Word CRUD
    fun addWord(english: String, turkish: String, level: String) {
        viewModelScope.launch {
            val newWord = Word(
                english = english.trim(),
                turkish = turkish.trim(),
                level = level,
                isSolved = false,
                isUserAdded = true
            )
            repository.insertWord(newWord)
        }
    }

    fun editWord(word: Word, wordEnglish: String, wordTurkish: String, level: String, isSolved: Boolean) {
        viewModelScope.launch {
            val updated = word.copy(
                english = wordEnglish.trim(),
                turkish = wordTurkish.trim(),
                level = level,
                isSolved = isSolved
            )
            repository.updateWord(updated)
        }
    }

    fun deleteWord(word: Word) {
        viewModelScope.launch {
            repository.deleteWord(word)
        }
    }

    // --- QUIZ MOTOR FUNCTIONS ---

    fun toggleQuizLevelSelection(level: String) {
        val currentSet = _quizState.value.selectedLevels.toMutableSet()
        if (currentSet.contains(level)) {
            if (currentSet.size > 1) { // keep at least one level selected
                currentSet.remove(level)
            }
        } else {
            currentSet.add(level)
        }
        _quizState.value = _quizState.value.copy(selectedLevels = currentSet)
    }

    private fun generateQuestionForWord(target: Word, wordsList: List<Word>): QuizQuestion {
        val correctOption = target.turkish
        val wrongOptions = wordsList
            .filter { it.turkish != correctOption }
            .map { it.turkish }
            .distinct()
            .shuffled()
            .take(3)
        
        // Generate full options (correct + 3 wrong) and shuffle
        val options = (wrongOptions + correctOption).shuffled()
        val correctIndex = options.indexOf(correctOption)

        return QuizQuestion(
            word = target,
            options = options,
            correctIndex = correctIndex
        )
    }

    fun startQuiz() {
        val wordsList = allWords.value
        val selectedLevels = _quizState.value.selectedLevels
        
        // Filter words belonging to chosen levels
        val candidateWords = wordsList.filter { selectedLevels.contains(it.level) }
        
        if (candidateWords.isEmpty()) return

        val targetWord = candidateWords.shuffled().firstOrNull() ?: return
        val question = generateQuestionForWord(targetWord, wordsList)

        _quizState.value = QuizState(
            isRunning = true,
            selectedLevels = selectedLevels,
            questions = listOf(question),
            currentIndex = 0,
            selectedOptionIndex = null,
            isShowingAnswer = false,
            correctCount = 0,
            totalCount = 0
        )
    }

    fun selectQuizOption(choiceIndex: Int) {
        val current = _quizState.value
        if (current.isShowingAnswer) return // cannot change answer once submitted/showing

        val question = current.questions[current.currentIndex]
        val isCorrect = choiceIndex == question.correctIndex

        viewModelScope.launch {
            if (isCorrect) {
                // Instantly update solved status in Room DB!
                repository.updateWordSolvedStatus(question.word.id, true)
            }
        }

        _quizState.value = current.copy(
            selectedOptionIndex = choiceIndex,
            isShowingAnswer = true,
            correctCount = if (isCorrect) current.correctCount + 1 else current.correctCount,
            totalCount = current.totalCount + 1
        )
    }

    fun nextQuizQuestion() {
        val current = _quizState.value
        val wordsList = allWords.value
        val selectedLevels = current.selectedLevels
        val candidateWords = wordsList.filter { selectedLevels.contains(it.level) }
        
        if (candidateWords.isNotEmpty()) {
            val targetWord = candidateWords.shuffled().first()
            val nextQuestion = generateQuestionForWord(targetWord, wordsList)
            
            _quizState.value = current.copy(
                questions = current.questions + nextQuestion,
                currentIndex = current.currentIndex + 1,
                selectedOptionIndex = null,
                isShowingAnswer = false
            )
        }
    }

    fun finishQuiz() {
        _quizState.value = _quizState.value.copy(isRunning = false)
    }
}

// Factory to inject WordRepository into VocaViewModel
class VocaViewModelFactory(private val repository: WordRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VocaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VocaViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
