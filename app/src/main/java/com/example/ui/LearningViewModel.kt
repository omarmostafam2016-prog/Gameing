package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.AdaptiveQuizQuestion
import com.example.data.curriculum.CurriculumBook
import com.example.data.curriculum.CurriculumLesson
import com.example.data.curriculum.DragDropExercise
import com.example.data.curriculum.DragDropPair
import com.example.data.curriculum.EducationalVideo
import com.example.data.curriculum.FillBlankExercise
import com.example.data.curriculum.InteractiveExerciseSet
import com.example.data.curriculum.McqExercise
import com.example.data.curriculum.QuestionDifficulty
import com.example.data.curriculum.SaudiCurriculumCatalog
import com.example.data.local.LocalStudentRepository
import com.example.data.model.AssessmentAttempt
import com.example.data.model.StudentProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "LearningViewModel"

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

sealed interface AiGenerationState<out T> {
    data object Idle : AiGenerationState<Nothing>
    data object Loading : AiGenerationState<Nothing>
    data class Success<T>(val data: T) : AiGenerationState<T>
    data class Error(val message: String) : AiGenerationState<Nothing>
}

class LearningViewModel(
    private val localRepository: LocalStudentRepository
) : ViewModel() {

    val profileState: StateFlow<DataUiState<StudentProfile>> = localRepository.profileFlow
        .map<StudentProfile, DataUiState<StudentProfile>> { DataUiState.Success(it) }
        .catch { e ->
            Log.w(TAG, "Error observing local profile", e)
            emit(DataUiState.Error(e.message ?: "تعذر تحميل ملف الطالب"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = DataUiState.Loading
        )

    val hasSelectedGrade: StateFlow<Boolean> = localRepository.hasSelectedGradeFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = true
        )

    val assessmentsState: StateFlow<DataUiState<List<AssessmentAttempt>>> = localRepository.assessmentsFlow
        .map<List<AssessmentAttempt>, DataUiState<List<AssessmentAttempt>>> { DataUiState.Success(it) }
        .catch { e ->
            Log.w(TAG, "Error observing local assessments", e)
            emit(DataUiState.Error(e.message ?: "تعذر تحميل سجل الاختبارات"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = DataUiState.Loading
        )

    private val _selectedGradeId = MutableStateFlow("grade_7")
    val selectedGradeId: StateFlow<String> = _selectedGradeId.asStateFlow()

    private val _selectedLesson = MutableStateFlow<CurriculumLesson>(
        SaudiCurriculumCatalog.grade7SciencePhotosynthesisLesson
    )
    val selectedLesson: StateFlow<CurriculumLesson> = _selectedLesson.asStateFlow()

    private val _aiQuizState = MutableStateFlow<AiGenerationState<List<AdaptiveQuizQuestion>>>(AiGenerationState.Idle)
    val aiQuizState: StateFlow<AiGenerationState<List<AdaptiveQuizQuestion>>> = _aiQuizState.asStateFlow()

    private val _aiExercisesState = MutableStateFlow<AiGenerationState<InteractiveExerciseSet>>(AiGenerationState.Idle)
    val aiExercisesState: StateFlow<AiGenerationState<InteractiveExerciseSet>> = _aiExercisesState.asStateFlow()

    private val _aiVideosState = MutableStateFlow<AiGenerationState<List<EducationalVideo>>>(AiGenerationState.Idle)
    val aiVideosState: StateFlow<AiGenerationState<List<EducationalVideo>>> = _aiVideosState.asStateFlow()

    private val _rewardBannerMessage = MutableStateFlow<String?>(null)
    val rewardBannerMessage: StateFlow<String?> = _rewardBannerMessage.asStateFlow()

    // Structured JSON Schemas for Firebase AI Logic (gemini-3.8-flash)
    private val quizJsonSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "difficulty" to Schema.enumeration(listOf("easy", "medium", "hard")),
                        "skillTag" to Schema.string(description = "المهارة المقاسة بالعربية"),
                        "question" to Schema.string(description = "نص السؤال باللغة العربية"),
                        "options" to Schema.array(items = Schema.string(), description = "أربع خيارات باللغة العربية"),
                        "correctIndex" to Schema.integer(description = "رقم الإجابة الصحيحة من 0 إلى 3"),
                        "explanation" to Schema.string(description = "شرح تعليمي مبسط للإجابة الصحيحة")
                    )
                )
            )
        )
    )

    private val exerciseJsonSchema = Schema.obj(
        properties = mapOf(
            "topicTitle" to Schema.string(),
            "mcqs" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string(),
                        "options" to Schema.array(items = Schema.string()),
                        "correctIndex" to Schema.integer(),
                        "correctFeedback" to Schema.string(),
                        "incorrectFeedback" to Schema.string()
                    )
                )
            ),
            "fillBlanks" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "sentenceWithBlank" to Schema.string(description = "جملة تحتوي على ____ مكان الفراغ"),
                        "wordBank" to Schema.array(items = Schema.string()),
                        "correctWord" to Schema.string(),
                        "correctFeedback" to Schema.string(),
                        "incorrectFeedback" to Schema.string()
                    )
                )
            ),
            "dragDropPairs" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "itemText" to Schema.string(),
                        "targetCategory" to Schema.string()
                    )
                )
            )
        )
    )

    private val videoCatalogSchema = Schema.obj(
        properties = mapOf(
            "videos" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(),
                        "category" to Schema.string(),
                        "channelName" to Schema.string(),
                        "durationText" to Schema.string(),
                        "description" to Schema.string(),
                        "keyTakeaways" to Schema.array(items = Schema.string()),
                        "searchTopic" to Schema.string()
                    )
                )
            )
        )
    )

    private val quizAiModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizJsonSchema
            }
        )
    }

    private val exerciseAiModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = exerciseJsonSchema
            }
        )
    }

    private val videoAiModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = videoCatalogSchema
            }
        )
    }

    init {
        viewModelScope.launch {
            localRepository.ensureInitialized()
            localRepository.profileFlow.collect { profile ->
                if (profile.gradeId.isNotBlank()) {
                    _selectedGradeId.value = profile.gradeId
                }
            }
        }
    }

    fun selectGrade(gradeId: String, studentName: String? = null) {
        _selectedGradeId.value = gradeId
        val books = SaudiCurriculumCatalog.getBooksForGrade(gradeId)
        val preferredLesson = when (gradeId) {
            "grade_7" -> SaudiCurriculumCatalog.grade7SciencePhotosynthesisLesson
            "grade_5" -> SaudiCurriculumCatalog.grade5MathFractionsLesson
            "grade_4" -> SaudiCurriculumCatalog.grade4IslamicStudiesLesson
            else -> books.firstOrNull()?.lessons?.firstOrNull() ?: SaudiCurriculumCatalog.grade7SciencePhotosynthesisLesson
        }
        _selectedLesson.value = preferredLesson
        viewModelScope.launch {
            localRepository.updateGradeAndName(gradeId, studentName)
        }
    }

    fun selectLesson(lesson: CurriculumLesson) {
        _selectedLesson.value = lesson
        _aiQuizState.value = AiGenerationState.Idle
        _aiExercisesState.value = AiGenerationState.Idle
        _aiVideosState.value = AiGenerationState.Idle
    }

    fun selectPresetHighlight(preset: String) {
        when (preset) {
            "sci_7_photosynthesis" -> {
                _selectedGradeId.value = "grade_7"
                _selectedLesson.value = SaudiCurriculumCatalog.grade7SciencePhotosynthesisLesson
            }
            "math_5_fractions" -> {
                _selectedGradeId.value = "grade_5"
                _selectedLesson.value = SaudiCurriculumCatalog.grade5MathFractionsLesson
            }
            "isl_4_mosque_prayer" -> {
                _selectedGradeId.value = "grade_4"
                _selectedLesson.value = SaudiCurriculumCatalog.grade4IslamicStudiesLesson
            }
        }
        _aiQuizState.value = AiGenerationState.Idle
        _aiExercisesState.value = AiGenerationState.Idle
        _aiVideosState.value = AiGenerationState.Idle
    }

    fun clearRewardBanner() {
        _rewardBannerMessage.value = null
    }

    fun recordCompletedActivity(
        activityType: String,
        score: Int,
        totalQuestions: Int,
        maxDifficultyReached: String,
        earnedStars: Int,
        earnedXp: Int,
        improvementSummary: String,
        badgeToUnlock: String? = null
    ) {
        val lesson = _selectedLesson.value
        viewModelScope.launch {
            localRepository.recordActivity(
                gradeId = lesson.gradeId,
                subjectId = lesson.subjectId,
                lessonId = lesson.id,
                lessonTitle = lesson.title,
                activityType = activityType,
                score = score,
                totalQuestions = totalQuestions,
                maxDifficultyReached = maxDifficultyReached,
                earnedStars = earnedStars,
                earnedXp = earnedXp,
                improvementSummary = improvementSummary,
                badgeToUnlock = badgeToUnlock
            )
            _rewardBannerMessage.value = "أحسنت يا بطل! حصلت على +$earnedStars نجمة و +$earnedXp نقطة خبرة في (${lesson.title})!"
        }
    }

    fun generateSmartAdaptiveQuizWithAi(customTopic: String = "") {
        val lesson = _selectedLesson.value
        val topicToUse = customTopic.trim().ifBlank { "${lesson.bookTitle} - ${lesson.title}" }
        viewModelScope.launch {
            _aiQuizState.value = AiGenerationState.Loading
            try {
                val prompt = """
                    أنت معلم خبير في المنهج السعودي بوزارة التعليم.
                    قم بإنشاء اختبار قياس مستوى ذكي متكيف (6 أسئلة: سؤالان easy، سؤالان medium، سؤالان hard)
                    حول الموضوع التالي: "$topicToUse".
                    يجب أن يحتوي كل سؤال على 4 خيارات واضحة ومهارة محددة (skillTag) وشرح تعليمي (explanation).
                """.trimIndent()

                val response = withTimeout(60_000L) {
                    quizAiModel.generateContent(prompt)
                }
                val jsonText = response.text ?: throw IllegalStateException("استجابة النموذج فارغة")
                val root = JSONObject(jsonText)
                val arr = root.getJSONArray("questions")
                val parsed = mutableListOf<AdaptiveQuizQuestion>()
                for (i in 0 until arr.length()) {
                    val item = arr.getJSONObject(i)
                    val diffStr = item.optString("difficulty", "medium")
                    val diff = when (diffStr) {
                        "easy" -> QuestionDifficulty.EASY
                        "hard" -> QuestionDifficulty.HARD
                        else -> QuestionDifficulty.MEDIUM
                    }
                    val optsJson = item.getJSONArray("options")
                    val opts = (0 until optsJson.length()).map { optsJson.getString(it) }
                    if (opts.isNotEmpty()) {
                        parsed.add(
                            AdaptiveQuizQuestion(
                                id = "ai_q_$i",
                                difficulty = diff,
                                skillTag = item.optString("skillTag", "مهارة الدرس"),
                                question = item.getString("question"),
                                options = opts,
                                correctIndex = item.optInt("correctIndex", 0).coerceIn(0, opts.size - 1),
                                explanation = item.optString("explanation", "")
                            )
                        )
                    }
                }
                if (parsed.isNotEmpty()) {
                    _aiQuizState.value = AiGenerationState.Success(parsed)
                } else {
                    _aiQuizState.value = AiGenerationState.Error("لم يتم توليد أسئلة كافية، يرجى المحاولة مرة أخرى.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Quiz generation timed out", e)
                _aiQuizState.value = AiGenerationState.Error("انتهت مهلة التوليد (60 ثانية). حاول مجدداً.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Quiz generation failed", e)
                _aiQuizState.value = AiGenerationState.Error(e.localizedMessage ?: "تعذر توليد الاختبار الذكي.")
            }
        }
    }

    fun generateInteractiveExercisesWithAi(customTopic: String = "") {
        val lesson = _selectedLesson.value
        val topicToUse = customTopic.trim().ifBlank { "${lesson.bookTitle} - ${lesson.title}" }
        viewModelScope.launch {
            _aiExercisesState.value = AiGenerationState.Loading
            try {
                val prompt = """
                    أنت معلم خبير في المنهج السعودي.
                    قم بتوليد تمارين تفاعلية شاملة مع التغذية الراجعة الفورية للإجابات الصحيحة والخاطئة حول:
                    "$topicToUse"
                    تشمل:
                    1. أسئلة اختيار من متعدد (mcqs)
                    2. أسئلة أكمل الفراغ باستخدام ____ داخل الجملة مع بنك كلمات (fillBlanks)
                    3. أزواج السحب والإفلات والمطابقة (dragDropPairs: 4 أزواج)
                """.trimIndent()

                val response = withTimeout(60_000L) {
                    exerciseAiModel.generateContent(prompt)
                }
                val jsonText = response.text ?: throw IllegalStateException("استجابة النموذج فارغة")
                val root = JSONObject(jsonText)
                val title = root.optString("topicTitle", topicToUse)

                val mcqArr = root.getJSONArray("mcqs")
                val mcqs = (0 until mcqArr.length()).mapNotNull { i ->
                    val obj = mcqArr.getJSONObject(i)
                    val optsArr = obj.getJSONArray("options")
                    val opts = (0 until optsArr.length()).map { optsArr.getString(it) }
                    if (opts.isEmpty()) null else McqExercise(
                        id = "ai_mcq_$i",
                        question = obj.getString("question"),
                        options = opts,
                        correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, opts.size - 1),
                        correctFeedback = obj.optString("correctFeedback", "إجابة صحيحة! أحسنت."),
                        incorrectFeedback = obj.optString("incorrectFeedback", "حاول مرة أخرى وراجع قاعدة الدرس.")
                    )
                }

                val fibArr = root.getJSONArray("fillBlanks")
                val fibs = (0 until fibArr.length()).map { i ->
                    val obj = fibArr.getJSONObject(i)
                    val wbArr = obj.getJSONArray("wordBank")
                    val wb = (0 until wbArr.length()).map { wbArr.getString(it) }
                    val correctWord = obj.getString("correctWord")
                    val finalWb = if (wb.contains(correctWord)) wb else (wb + correctWord)
                    val sentence = obj.getString("sentenceWithBlank").let {
                        if (it.contains("____")) it else "$it ____"
                    }
                    FillBlankExercise(
                        id = "ai_fib_$i",
                        sentenceWithBlank = sentence,
                        wordBank = finalWb,
                        correctWord = correctWord,
                        correctFeedback = obj.optString("correctFeedback", "ممتاز! الكلمة صحيحة."),
                        incorrectFeedback = obj.optString("incorrectFeedback", "الكلمة الصحيحة هي: $correctWord")
                    )
                }

                val ddArr = root.getJSONArray("dragDropPairs")
                val pairs = (0 until ddArr.length()).map { i ->
                    val obj = ddArr.getJSONObject(i)
                    DragDropPair(
                        itemText = obj.getString("itemText"),
                        targetCategory = obj.getString("targetCategory")
                    )
                }

                _aiExercisesState.value = AiGenerationState.Success(
                    InteractiveExerciseSet(
                        topicTitle = title,
                        multipleChoiceList = mcqs.ifEmpty { lesson.exercises.multipleChoiceList },
                        fillInBlankList = fibs.ifEmpty { lesson.exercises.fillInBlankList },
                        dragAndDropList = if (pairs.isNotEmpty()) {
                            listOf(
                                DragDropExercise(
                                    id = "ai_dd_1",
                                    instruction = "اسحب وطابق كل عنصر بما يناسبه:",
                                    pairs = pairs,
                                    correctFeedback = "أحسنت! جميع المطابقات صحيحة 100%!",
                                    incorrectFeedback = "بعض المطابقات تحتاج إلى مراجعة، حاول مجدداً!"
                                )
                            )
                        } else lesson.exercises.dragAndDropList
                    )
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Exercises timed out", e)
                _aiExercisesState.value = AiGenerationState.Error("انتهت مهلة التوليد (60 ثانية). حاول مجدداً.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Exercises failed", e)
                _aiExercisesState.value = AiGenerationState.Error(e.localizedMessage ?: "تعذر توليد التمارين التفاعلية.")
            }
        }
    }

    fun generateCategorizedVideosWithAi(customTopic: String = "") {
        val lesson = _selectedLesson.value
        val topicToUse = customTopic.trim().ifBlank { "${lesson.bookTitle} - ${lesson.title}" }
        viewModelScope.launch {
            _aiVideosState.value = AiGenerationState.Loading
            try {
                val prompt = """
                    أنت خبير مصادر تعليمية في المنهج السعودي (قناة عين التعليمية ومنصة مدرستي).
                    قم بتصنيف واقتراح 4 دروس فيديو تعليمية مقسمة بحسب المحاور العلمية حول:
                    "$topicToUse"
                    مع وصف مختصر لكل فيديو وأهم النقاط المستفادة (keyTakeaways).
                """.trimIndent()

                val response = withTimeout(60_000L) {
                    videoAiModel.generateContent(prompt)
                }
                val jsonText = response.text ?: throw IllegalStateException("استجابة النموذج فارغة")
                val root = JSONObject(jsonText)
                val vArr = root.getJSONArray("videos")
                val list = (0 until vArr.length()).map { i ->
                    val obj = vArr.getJSONObject(i)
                    val ktArr = obj.getJSONArray("keyTakeaways")
                    val takeaways = (0 until ktArr.length()).map { ktArr.getString(it) }
                    val searchTopic = obj.optString("searchTopic", obj.getString("title"))
                    EducationalVideo(
                        id = "ai_vid_$i",
                        title = obj.getString("title"),
                        category = obj.optString("category", "دروس المنهج السعودي"),
                        channelName = obj.optString("channelName", "قناة عين التعليمية - وزارة التعليم"),
                        durationText = obj.optString("durationText", "08:45"),
                        description = obj.getString("description"),
                        keyTakeaways = takeaways,
                        searchQueryUrl = "https://www.youtube.com/results?search_query=" +
                            android.net.Uri.encode("عين الدروس $searchTopic")
                    )
                }
                if (list.isNotEmpty()) {
                    _aiVideosState.value = AiGenerationState.Success(list)
                } else {
                    _aiVideosState.value = AiGenerationState.Error("لم يتم العثور على تصنيفات فيديو.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Videos timed out", e)
                _aiVideosState.value = AiGenerationState.Error("انتهت مهلة البحث والتصنيف.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Videos failed", e)
                _aiVideosState.value = AiGenerationState.Error(e.localizedMessage ?: "تعذر تصنيف الفيديوهات.")
            }
        }
    }
}
