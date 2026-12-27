package com.example.data.curriculum

data class SaudiGrade(
    val id: String,
    val title: String,
    val stageName: String,
    val badgeEmoji: String
)

data class CurriculumBook(
    val id: String,
    val subjectId: String,
    val title: String,
    val subtitle: String,
    val gradeId: String,
    val colorHex: Long,
    val lessons: List<CurriculumLesson>
)

data class CurriculumLesson(
    val id: String,
    val gradeId: String,
    val subjectId: String,
    val bookTitle: String,
    val unitTitle: String,
    val title: String,
    val summary: String,
    val keyConcepts: List<String>,
    val videos: List<EducationalVideo>,
    val exercises: InteractiveExerciseSet,
    val adaptiveQuestions: List<AdaptiveQuizQuestion>,
    val memoryPairs: List<GameMemoryPair>
)

data class EducationalVideo(
    val id: String,
    val title: String,
    val category: String,
    val channelName: String,
    val durationText: String,
    val description: String,
    val keyTakeaways: List<String>,
    val searchQueryUrl: String
)

data class InteractiveExerciseSet(
    val topicTitle: String,
    val multipleChoiceList: List<McqExercise>,
    val fillInBlankList: List<FillBlankExercise>,
    val dragAndDropList: List<DragDropExercise>
)

data class McqExercise(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val correctFeedback: String,
    val incorrectFeedback: String
)

data class FillBlankExercise(
    val id: String,
    val sentenceWithBlank: String, // Uses "____" for the blank
    val wordBank: List<String>,
    val correctWord: String,
    val correctFeedback: String,
    val incorrectFeedback: String
)

data class DragDropPair(
    val itemText: String,
    val targetCategory: String
)

data class DragDropExercise(
    val id: String,
    val instruction: String,
    val pairs: List<DragDropPair>,
    val correctFeedback: String,
    val incorrectFeedback: String
)

enum class QuestionDifficulty(val key: String, val arabicLabel: String, val points: Int) {
    EASY("easy", "مستوى مبتدئ (سهل)", 10),
    MEDIUM("medium", "مستوى متوسط", 20),
    HARD("hard", "مستوى متقدم (ذكي)", 30)
}

data class AdaptiveQuizQuestion(
    val id: String,
    val difficulty: QuestionDifficulty,
    val skillTag: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class GameMemoryPair(
    val id: String,
    val concept: String,
    val matchText: String
)

data class RewardBadge(
    val id: String,
    val title: String,
    val description: String,
    val requiredStars: Int,
    val iconName: String
)

object SaudiCurriculumCatalog {

    val grades: List<SaudiGrade> = listOf(
        SaudiGrade("grade_1", "الصف الأول الابتدائي", "المرحلة الابتدائية", "🌱"),
        SaudiGrade("grade_2", "الصف الثاني الابتدائي", "المرحلة الابتدائية", "🌿"),
        SaudiGrade("grade_3", "الصف الثالث الابتدائي", "المرحلة الابتدائية", "🌟"),
        SaudiGrade("grade_4", "الصف الرابع الابتدائي", "المرحلة الابتدائية العليا", "🕌"),
        SaudiGrade("grade_5", "الصف الخامس الابتدائي", "المرحلة الابتدائية العليا", "📐"),
        SaudiGrade("grade_6", "الصف السادس الابتدائي", "المرحلة الابتدائية العليا", "🚀"),
        SaudiGrade("grade_7", "الصف الأول المتوسط (السابع)", "المرحلة المتوسطة", "🔬"),
        SaudiGrade("grade_8", "الصف الثاني المتوسط (الثامن)", "المرحلة المتوسطة", "🧪"),
        SaudiGrade("grade_9", "الصف الثالث المتوسط (التاسع)", "المرحلة المتوسطة", "🎓")
    )

    val rewardBadges: List<RewardBadge> = listOf(
        RewardBadge("welcome_hero", "بطل البداية", "انضم إلى منصة منهجي الذكي وبدأ رحلة التعلم", 0, "star"),
        RewardBadge("math_genius", "عبقري الرياضيات", "أتقن تمارين الرياضيات التفاعلية والكسور", 25, "calculate"),
        RewardBadge("science_star", "مستكشف البناء الضوئي", "اجتاز الاختبار الذكي المتكيف في العلوم", 45, "science"),
        RewardBadge("islamic_light", "نور الهداية", "أتم مشاهدة دروس وفيديوهات الدراسات الإسلامية", 70, "menu_book"),
        RewardBadge("game_champion", "بطل الألعاب التعليمية", "فاز في تحدي الذاكرة والسرعة بدون أخطاء", 100, "emoji_events"),
        RewardBadge("saudi_scholar", "عالم المستقبل السعودي", "جمع أكثر من 150 نجمة في كتب المنهج السعودي", 150, "workspace_premium")
    )

    // 1. Featured Lesson: 7th Grade Science - Photosynthesis (البناء الضوئي)
    val grade7SciencePhotosynthesisLesson = CurriculumLesson(
        id = "sci_7_photosynthesis",
        gradeId = "grade_7",
        subjectId = "science",
        bookTitle = "كتاب العلوم - الصف الأول المتوسط (السابع)",
        unitTitle = "الوحدة الثالثة: الخلايا والعمليات الحيوية",
        title = "البناء الضوئي والتنفس الخلوي (Photosynthesis)",
        summary = "تتعلم في هذا الدرس كيف تصنع النباتات غذاءها (سكر الجلوكوز) داخل البلاستيدات الخضراء باستخدام الطاقة الضوئية من الشمس والماء وثاني أكسيد الكربون، وإطلاق غاز الأكسجين في الهواء.",
        keyConcepts = listOf(
            "البلاستيدات الخضراء وصبغة الكلوروفيل (اليخضور)",
            "المدخلات: ضوء الشمس + الماء (H2O) + ثاني أكسيد الكربون (CO2)",
            "المخرجات: سكر الجلوكوز (C6H12O6) + غاز الأكسجين (O2)",
            "العلاقة التكاملية بين البناء الضوئي والتنفس الخلوي"
        ),
        videos = listOf(
            EducationalVideo(
                id = "vid_sci7_1",
                title = "شرح عملية البناء الضوئي في النباتات الخضراء - قناة عين",
                category = "العمليات الحيوية في النبات",
                channelName = "قناة عين التعليمية - وزارة التعليم",
                durationText = "09:45",
                description = "شرح تفصيلي مصور يوضح كيف تمتص البلاستيدات الخضراء ضوء الشمس لتحويل الماء وثاني أكسيد الكربون إلى غذاء وأكسجين.",
                keyTakeaways = listOf(
                    "الكلوروفيل يمنح النبات لونه الأخضر ويمتص الضوء",
                    "يدخل ثاني أكسيد الكربون عبر الثغور في الأوراق",
                    "ينتج الجلوكوز لتغذية النبات والأكسجين لتنفس الكائنات"
                ),
                searchQueryUrl = "https://www.youtube.com/results?search_query=عين+الدروس+علوم+اول+متوسط+البناء+الضوئي"
            ),
            EducationalVideo(
                id = "vid_sci7_2",
                title = "معادلة البناء الضوئي ومقارنتها بالتنفس الخلوي",
                category = "المعادلات الكيميائية الحيوية",
                channelName = "منصة مدرستي - العلوم",
                durationText = "07:20",
                description = "فيديو تفاعلي يشرح معادلة البناء الضوئي الكيميائية الموزونة وكيف تتكامل مع عملية التنفس الخلوي في الميتوكندريا.",
                keyTakeaways = listOf(
                    "6CO2 + 6H2O + طاقة ضوئية -> C6H12O6 + 6O2",
                    "البناء الضوئي يخزن الطاقة بينما التنفس الخلوي يحررها"
                ),
                searchQueryUrl = "https://www.youtube.com/results?search_query=معادلة+البناء+الضوئي+والتنفس+الخلوي+علوم"
            ),
            EducationalVideo(
                id = "vid_sci7_3",
                title = "تجربة عملية: أثر الضوء في إنتاج النشا والأكسجين في الأوراق",
                category = "التجارب المعملية",
                channelName = "مختبر العلوم التفاعلي",
                durationText = "06:15",
                description = "تجربة معملية شيقة لنبات مائي تحت الضوء توضح تصاعد فقاعات غاز الأكسجين.",
                keyTakeaways = listOf(
                    "تزداد فقاعات الأكسجين كلما اقترب مصدر الضوء",
                    "يتحول فائض الجلوكوز إلى نشا مخزن في الورقة"
                ),
                searchQueryUrl = "https://www.youtube.com/results?search_query=تجربة+البناء+الضوئي+تحت+الضوء+علوم"
            )
        ),
        exercises = InteractiveExerciseSet(
            topicTitle = "تمارين تفاعلية: البناء الضوئي (علوم - الصف السابع)",
            multipleChoiceList = listOf(
                McqExercise(
                    id = "sci7_mcq_1",
                    question = "أين تحدث عملية البناء الضوئي داخل الخلية النباتية؟",
                    options = listOf("البلاستيدات الخضراء", "النواة", "الفجوة العصارية", "الجدار الخلوي"),
                    correctIndex = 0,
                    correctFeedback = "أحسنت يا بطل! البلاستيدات الخضراء تحتوي على صبغة الكلوروفيل التي تمتص ضوء الشمس.",
                    incorrectFeedback = "حاول مجدداً! تذكر العضية الخضراء التي تحتوي على صبغة الكلوروفيل (البلاستيدات الخضراء)."
                ),
                McqExercise(
                    id = "sci7_mcq_2",
                    question = "ما الغاز الذي يطلقه النبات في الهواء كنتيجة لعملية البناء الضوئي؟",
                    options = listOf("غاز النيتروجين", "غاز الأكسجين (O2)", "غاز ثاني أكسيد الكربون", "غاز الهيدروجين"),
                    correctIndex = 1,
                    correctFeedback = "إجابة رائعة! النبات ينتج غاز الأكسجين الضروري لتنفس الإنسان والحيوان.",
                    incorrectFeedback = "ليست دقيقة! النبات يمتص ثاني أكسيد الكربون ويطلق غاز الأكسجين (O2)."
                )
            ),
            fillInBlankList = listOf(
                FillBlankExercise(
                    id = "sci7_fib_1",
                    sentenceWithBlank = "تسمى الصبغة الخضراء التي تمتص الطاقة الضوئية في أوراق النبات صبغة ____.",
                    wordBank = listOf("الكلوروفيل", "الميتوكندريا", "الجلوكوز", "السيتوبلازم"),
                    correctWord = "الكلوروفيل",
                    correctFeedback = "ممتاز! صبغة الكلوروفيل (اليخضور) هي المسؤولة عن امتصاص الضوء.",
                    incorrectFeedback = "انتبه! الصبغة الخضراء في البلاستيدات تُسمى الكلوروفيل."
                ),
                FillBlankExercise(
                    id = "sci7_fib_2",
                    sentenceWithBlank = "يصنع النبات غذاءه على شكل سكر يُسمى ____ ويخزنه على هيئة نشا.",
                    wordBank = listOf("الجلوكوز", "الملح", "الكربون", "الحديد"),
                    correctWord = "الجلوكوز",
                    correctFeedback = "رائع! سكر الجلوكوز (C6H12O6) هو الغذاء الذي يصنعه النبات.",
                    incorrectFeedback = "تذكر: الغذاء الناتج عن البناء الضوئي هو سكر الجلوكوز."
                )
            ),
            dragAndDropList = listOf(
                DragDropExercise(
                    id = "sci7_dd_1",
                    instruction = "اسحب وطابق كل عنصر بدوره الصحيح في عملية البناء الضوئي:",
                    pairs = listOf(
                        DragDropPair("ثاني أكسيد الكربون والماء", "مدخلات البناء الضوئي"),
                        DragDropPair("سكر الجلوكوز والأكسجين", "مخرجات البناء الضوئي"),
                        DragDropPair("الثغور في الورقة", "بوابة تبادل الغازات"),
                        DragDropPair("البلاستيدة الخضراء", "مصنع الغذاء في الخلية")
                    ),
                    correctFeedback = "عمل مذهل! لقد طابقت مدخلات ومخرجات وأجزاء البناء الضوئي بدقة 100%!",
                    incorrectFeedback = "بعض المطابقات غير صحيحة، تذكر أن الماء وثاني أكسيد الكربون مدخلات والجلوكوز والأكسجين مخرجات."
                )
            )
        ),
        adaptiveQuestions = listOf(
            // Easy Tier
            AdaptiveQuizQuestion(
                id = "sci7_q_e1",
                difficulty = QuestionDifficulty.EASY,
                skillTag = "فهم المدخلات الأساسية للبناء الضوئي",
                question = "ما المصدر الرئيسي للطاقة الذي يحتاج إليه النبات للقيام بعملية البناء الضوئي؟",
                options = listOf("ضوء الشمس", "الرياح", "التربة الرملية", "الظلام"),
                correctIndex = 0,
                explanation = "ضوء الشمس يمد النبات بالطاقة الضوئية اللازمة لتحويل الماء وثاني أكسيد الكربون إلى غذاء."
            ),
            AdaptiveQuizQuestion(
                id = "sci7_q_e2",
                difficulty = QuestionDifficulty.EASY,
                skillTag = "تمييز أجزاء الورقة والغازات",
                question = "أي جزء من النبات يقوم بالدور الأكبر في عملية البناء الضوئي؟",
                options = listOf("الأوراق الخضراء", "الجذور العميقة", "البذور الجافة", "اللحاء الخشبي"),
                correctIndex = 0,
                explanation = "الأوراق الخضراء غنية بالبلاستيدات الخضراء المعرضة لضوء الشمس."
            ),
            // Medium Tier
            AdaptiveQuizQuestion(
                id = "sci7_q_m1",
                difficulty = QuestionDifficulty.MEDIUM,
                skillTag = "تركيب الخلية النباتية والكلوروفيل",
                question = "ما وظيفة الفتحات الصغيرة الموجودة على سطح ورقة النبات والتي تُسمى (الثغور)؟",
                options = listOf(
                    "السماح بدخول ثاني أكسيد الكربون وخروج الأكسجين وبخار الماء",
                    "امتصاص الأملاح المعدنية من التربة",
                    "تثبيت النبات في الأرض",
                    "تخزين البذور داخل الزهرة"
                ),
                correctIndex = 0,
                explanation = "الثغور تعمل كبوابات مجهرية لتبادل الغازات (دخول CO2 وخروج O2) والنتح."
            ),
            AdaptiveQuizQuestion(
                id = "sci7_q_m2",
                difficulty = QuestionDifficulty.MEDIUM,
                skillTag = "نواتج عملية البناء الضوئي",
                question = "كيف يستفيد النبات من سكر الجلوكوز الذي ينتجه أثناء البناء الضوئي؟",
                options = listOf(
                    "يستخدمه للحصول على الطاقة للنمو ويخزن الفائض منه على شكل نشا",
                    "يتخلص منه فوراً عبر الجذور",
                    "يحوله إلى غاز النيتروجين",
                    "يستخدمه فقط لتبريد الأوراق"
                ),
                correctIndex = 0,
                explanation = "الجلوكوز هو وقود النمو للخلية النباتية، ويُخزن الفائض منه كنشا أو سليلوز."
            ),
            // Hard Tier
            AdaptiveQuizQuestion(
                id = "sci7_q_h1",
                difficulty = QuestionDifficulty.HARD,
                skillTag = "المعادلة الكيميائية والتكامل مع التنفس الخلوي",
                question = "في المعادلة الكيميائية الموزونة للبناء الضوئي (6CO2 + 6H2O -> C6H12O6 + 6O2)، ما العلاقة بينها وبين معادلة التنفس الخلوي؟",
                options = listOf(
                    "عمليتان متعاكستان؛ نواتج البناء الضوئي هي نفسها المواد المتفاعلة في التنفس الخلوي",
                    "العمليتان متطابقتان تماماً وتحدثان في البلاستيدات الخضراء فقط",
                    "البناء الضوئي يستهلك الأكسجين بينما التنفس الخلوي ينتجه",
                    "لا توجد أي علاقة بين العمليتين في الطبيعة"
                ),
                correctIndex = 0,
                explanation = "ينتج البناء الضوئي الجلوكوز والأكسجين، وهما المدخلان الأساسيان لعملية التنفس الخلوي في الميتوكندريا."
            ),
            AdaptiveQuizQuestion(
                id = "sci7_q_h2",
                difficulty = QuestionDifficulty.HARD,
                skillTag = "التفكير الناقد والتجارب العلمية",
                question = "إذا وضعنا نباتاً أخضر في غرفة مظلمة تماماً لمدة أسبوع مع توفير الماء وثاني أكسيد الكربون، ماذا يحدث لمعدل إنتاج الجلوكوز؟",
                options = listOf(
                    "يتوقف إنتاج الجلوكوز لغياب الطاقة الضوئية اللازمة لبدء التفاعل الكيميائي",
                    "يزداد إنتاج الجلوكوز إلى الضعف بسبب البرودة",
                    "يستمر البناء الضوئي بنفس المعدل اعتماداً على الماء فقط",
                    "يتحول النبات إلى إنتاج الحديد بدلاً من الجلوكوز"
                ),
                correctIndex = 0,
                explanation = "الطاقة الضوئية شرط أساسي لتفاعلات البناء الضوئي، وبدونها تتوقف العملية ويستهلك النبات مخزونه."
            )
        ),
        memoryPairs = listOf(
            GameMemoryPair("m1", "الكلوروفيل", "الصبغة الخضراء الممتصة للضوء"),
            GameMemoryPair("m2", "الثغور", "فتحات تبادل الغازات بالورقة"),
            GameMemoryPair("m3", "الجلوكوز", "السكر الناتج كغذاء للنبات"),
            GameMemoryPair("m4", "الأكسجين O2", "الغاز المنطلق لتنفس الكائنات")
        )
    )

    // 2. Featured Lesson: 5th Grade Math - Fractions & Operations (رياضيات الصف الخامس الابتدائي)
    val grade5MathFractionsLesson = CurriculumLesson(
        id = "math_5_fractions",
        gradeId = "grade_5",
        subjectId = "math",
        bookTitle = "كتاب الرياضيات - الصف الخامس الابتدائي",
        unitTitle = "الفصل التاسع: جمع الكسور وطرحها والعمليات الحسابية",
        title = "جمع الكسور المتشابهة وغير المتشابهة ومقارنتها",
        summary = "نتعلم في هذا الدرس كيفية تمثيل الكسور الاعتيادية والعشرية، وجمع وطرح الكسور ذات المقامات المتشابهة والمختلفة خطوة بخطوة مع تبسيط الناتج في أبسط صورة.",
        keyConcepts = listOf(
            "الكسر يتكون من بسط (أعلى) ومقام (أسفل)",
            "عند جمع كسرين متشابهين نجمع البسطين ويبقى المقام كما هو",
            "عند اختلاف المقامات نوحّد المقامات باستعمال المضاعف المشترك الأصغر (م.م.أ)",
            "تبسيط الكسر بقسمة البسط والمقام على القاسم المشترك الأكبر (ق.م.أ)"
        ),
        videos = listOf(
            EducationalVideo(
                id = "vid_math5_1",
                title = "جمع الكسور المتشابهة وطرحها - رياضيات خامس ابتدائي (قناة عين)",
                category = "الكسور الاعتيادية",
                channelName = "قناة عين التعليمية - وزارة التعليم",
                durationText = "10:15",
                description = "شرح مبسط بالرسوم والنماذج لكيفية جمع وطرح الكسور التي لها المقام نفسه مع أمثلة من كتاب الطالب.",
                keyTakeaways = listOf(
                    "المقام يمثل عدد الأجزاء الكلية المتطابقة لذلك لا يُجمع",
                    "نجمع أو نطرح البسط فقط ثم نضع الناتج في أبسط صورة"
                ),
                searchQueryUrl = "https://www.youtube.com/results?search_query=عين+الدروس+رياضيات+خامس+ابتدائي+جمع+الكسور+المتشابهة"
            ),
            EducationalVideo(
                id = "vid_math5_2",
                title = "جمع الكسور غير المتشابهة وتوحيد المقامات بسهولة",
                category = "توحيد المقامات (م.م.أ)",
                channelName = "قناة عين التعليمية - وزارة التعليم",
                durationText = "11:40",
                description = "خطوات إيجاد المضاعف المشترك الأصغر للمقامات لتحويل الكسور غير المتشابهة إلى كسور متشابهة ثم جمعها.",
                keyTakeaways = listOf(
                    "إيجاد المضاعف المشترك الأصغر للمقامين",
                    "ضرب البسط والمقام في نفس العدد للحصول على كسر مكافئ"
                ),
                searchQueryUrl = "https://www.youtube.com/results?search_query=عين+الدروس+رياضيات+خامس+جمع+الكسور+غير+المتشابهة"
            )
        ),
        exercises = InteractiveExerciseSet(
            topicTitle = "تمارين تفاعلية: الكسور والعمليات الحسابية (رياضيات - الصف الخامس)",
            multipleChoiceList = listOf(
                McqExercise(
                    id = "math5_mcq_1",
                    question = "ما ناتج جمع الكسرين المتشابهين: (2 / 7) + (3 / 7) ؟",
                    options = listOf("5 / 7", "5 / 14", "6 / 7", "1 / 7"),
                    correctIndex = 0,
                    correctFeedback = "إجابة صحيحة يا عبقري! نجمع البسطين (2 + 3 = 5) ويبقى المقام (7) كما هو.",
                    incorrectFeedback = "تذكر القاعدة: عند جمع كسرين لهما نفس المقام، نجمع البسطين فقط ولا نجمع المقامين! الناتج هو 5 / 7."
                ),
                McqExercise(
                    id = "math5_mcq_2",
                    question = "ما الكسر المكافئ للكسر (1 / 2) عندما نجعل مقامه يساوي 8 ؟",
                    options = listOf("2 / 8", "4 / 8", "6 / 8", "1 / 8"),
                    correctIndex = 1,
                    correctFeedback = "أحسنت! ضربنا البسط والمقام في 4 فأصبح الكسر (4 / 8).",
                    incorrectFeedback = "لتحويل المقام من 2 إلى 8 نضرب في 4، لذا نضرب البسط (1 × 4 = 4) فيكون الكسر 4 / 8."
                ),
                McqExercise(
                    id = "math5_mcq_3",
                    question = "ما ناتج جمع الكسرين غير المتشابهين: (1 / 4) + (1 / 2) في أبسط صورة؟",
                    options = listOf("3 / 4", "2 / 6", "2 / 4", "1 / 6"),
                    correctIndex = 0,
                    correctFeedback = "ممتاز! الكسر (1 / 2) يكافئ (2 / 4)، وعند جمعه مع (1 / 4) يصبح الناتج (3 / 4).",
                    incorrectFeedback = "نوحّد المقام أولاً: (1 / 2) = (2 / 4)، ثم نجمع: (1 / 4) + (2 / 4) = (3 / 4)."
                )
            ),
            fillInBlankList = listOf(
                FillBlankExercise(
                    id = "math5_fib_1",
                    sentenceWithBlank = "عند تبسيط الكسر (4 / 8) إلى أبسط صورة بقسمة البسط والمقام على 4 يصبح الناتج ____.",
                    wordBank = listOf("1 / 2", "2 / 4", "1 / 4", "3 / 4"),
                    correctWord = "1 / 2",
                    correctFeedback = "رائع! 4 ÷ 4 = 1 و 8 ÷ 4 = 2، إذن أبسط صورة هي (1 / 2).",
                    incorrectFeedback = "اقسم كلاً من البسط (4) والمقام (8) على القاسم المشترك الأكبر (4) لتحصل على (1 / 2)."
                ),
                FillBlankExercise(
                    id = "math5_fib_2",
                    sentenceWithBlank = "المضاعف المشترك الأصغر (م.م.أ) للمقامين 3 و 6 لتوحيد المقامات هو العدد ____.",
                    wordBank = listOf("6", "9", "12", "18"),
                    correctWord = "6",
                    correctFeedback = "بطل! لأن 6 من مضاعفات العدد 3 (3 × 2 = 6)، فهو المضاعف المشترك الأصغر.",
                    incorrectFeedback = "مضاعفات 3 هي (3، 6، 9...) ومضاعفات 6 هي (6، 12...)، فأصغر مضاعف مشترك هو 6."
                )
            ),
            dragAndDropList = listOf(
                DragDropExercise(
                    id = "math5_dd_1",
                    instruction = "اسحب وطابق كل مسألة كسور بالناتج الصحيح في أبسط صورة:",
                    pairs = listOf(
                        DragDropPair("(3 / 5) + (1 / 5)", "4 / 5"),
                        DragDropPair("(7 / 9) - (4 / 9)", "1 / 3"),
                        DragDropPair("(1 / 3) + (1 / 6)", "1 / 2"),
                        DragDropPair("الكسر العشري المكافئ لـ (3 / 10)", "0.3")
                    ),
                    correctFeedback = "مذهل! أتقنت جمع وطرح وتبسيط الكسور وتحويلها إلى كسور عشرية ببراعة!",
                    incorrectFeedback = "راجع توحيد المقامات وتبسيط الكسور؛ مثلاً (7/9 - 4/9 = 3/9) وبعد التبسيط تساوي (1/3)."
                )
            )
        ),
        adaptiveQuestions = listOf(
            AdaptiveQuizQuestion(
                id = "m5_q_e1",
                difficulty = QuestionDifficulty.EASY,
                skillTag = "طرح الكسور المتشابهة",
                question = "ما ناتج طرح: (5 / 6) - (1 / 6) قبل التبسيط؟",
                options = listOf("4 / 6", "4 / 0", "6 / 6", "5 / 12"),
                correctIndex = 0,
                explanation = "نطرح البسطين (5 - 1 = 4) ويبقى المقام 6 كما هو."
            ),
            AdaptiveQuizQuestion(
                id = "m5_q_e2",
                difficulty = QuestionDifficulty.EASY,
                skillTag = "تمثيل الكسور الاعتيادية",
                question = "إذا أكل خالد قطعتين من فطيرة مقسمة إلى 5 قطع متساوية، فما الكسر الذي يمثل ما أكله؟",
                options = listOf("2 / 5", "5 / 2", "3 / 5", "1 / 5"),
                correctIndex = 0,
                explanation = "الجزء المأكول في البسط (2) والعدد الكلي للأجزاء في المقام (5)."
            ),
            AdaptiveQuizQuestion(
                id = "m5_q_m1",
                difficulty = QuestionDifficulty.MEDIUM,
                skillTag = "تبسيط الكسور الاعتيادية",
                question = "ما أبسط صورة للكسر (6 / 9)؟",
                options = listOf("2 / 3", "3 / 6", "1 / 3", "6 / 9"),
                correctIndex = 0,
                explanation = "بقسمة البسط والمقام على القاسم المشترك الأكبر (3) نحصل على (2 / 3)."
            ),
            AdaptiveQuizQuestion(
                id = "m5_q_m2",
                difficulty = QuestionDifficulty.MEDIUM,
                skillTag = "جمع الكسور غير المتشابهة",
                question = "ما ناتج: (2 / 5) + (1 / 10) ؟",
                options = listOf("1 / 2", "3 / 15", "3 / 10", "2 / 10"),
                correctIndex = 0,
                explanation = "(2 / 5) تكافئ (4 / 10)، وعند جمعها مع (1 / 10) نحصل على (5 / 10) أي (1 / 2)."
            ),
            AdaptiveQuizQuestion(
                id = "m5_q_h1",
                difficulty = QuestionDifficulty.HARD,
                skillTag = "المسائل اللفظية متعددة الخطوات في الكسور",
                question = "قرأت هند (1 / 4) كتاب يوم السبت، وقرأت (3 / 8) الكتاب يوم الأحد. ما الكسر الذي يمثل الجزء المتبقي من الكتاب لم تقرأه بعد؟",
                options = listOf("3 / 8", "5 / 8", "4 / 12", "1 / 8"),
                correctIndex = 0,
                explanation = "ما قرأته = (2 / 8) + (3 / 8) = (5 / 8). الجزء المتبقي = 1 - (5 / 8) = (3 / 8)."
            )
        ),
        memoryPairs = listOf(
            GameMemoryPair("mm1", "1 / 2 + 1 / 4", "3 / 4"),
            GameMemoryPair("mm2", "أبسط صورة لـ 6 / 8", "3 / 4"),
            GameMemoryPair("mm3", "5 / 7 - 2 / 7", "3 / 7"),
            GameMemoryPair("mm4", "الكسر العشري لـ 1 / 2", "0.5")
        )
    )

    // 3. Featured Lesson: 4th Grade Islamic Studies (الدراسات الإسلامية - الصف الرابع الابتدائي)
    val grade4IslamicStudiesLesson = CurriculumLesson(
        id = "isl_4_mosque_prayer",
        gradeId = "grade_4",
        subjectId = "islamic",
        bookTitle = "كتاب الدراسات الإسلامية - الصف الرابع الابتدائي",
        unitTitle = "قسم الفقه والسلوك والتوحيد والحديث",
        title = "آداب المسجد وفضل صلاة الجماعة والأذكار المشروعة",
        summary = "يتناول الدرس مكانة المسجد في الإسلام، وآداب الذهاب إليه والمكوث فيه، ودعاء الدخول والخروج، وفضل صلاة الجماعة، مع تصنيف مرئي شامل لفيديوهات المنهج السعودي.",
        keyConcepts = listOf(
            "المشي إلى المسجد بسكينة ووقار والتبكير للصلاة",
            "دخول المسجد بالرجل اليمنى وقول: اللهم افتح لي أبواب رحمتك",
            "أداء ركعتي تحية المسجد قبل الجلوس",
            "الخروج بالرجل اليسرى وقول: اللهم إني أسألك من فضلك"
        ),
        videos = listOf(
            EducationalVideo(
                id = "vid_isl4_1",
                title = "آداب المسجد ودعاء الدخول والخروج - الدراسات الإسلامية رابع ابتدائي",
                category = "الفقه والسلوك - آداب المسجد",
                channelName = "قناة عين التعليمية - وزارة التعليم",
                durationText = "08:30",
                description = "يوضح الفيديو الآداب الشرعية التي يتحلى بها المسلم عند التوجه إلى المسجد، وكيفية تقديم الرجل اليمنى عند الدخول واليسرى عند الخروج مع الأدعية المأثورة.",
                keyTakeaways = listOf(
                    "التجمل ولبس الثياب النظيفة عند الذهاب للمسجد",
                    "تقديم الرجل اليمنى عند الدخول وأداء تحية المسجد ركعتين"
                ),
                searchQueryUrl = "https://www.youtube.com/results?search_query=عين+الدروس+دراسات+اسلامية+رابع+ابتدائي+اداب+المسجد"
            ),
            EducationalVideo(
                id = "vid_isl4_2",
                title = "مكانة الصلاة وفضل صلاة الجماعة في الإسلام",
                category = "الفقه والسلوك - الصلاة",
                channelName = "قناة عين التعليمية - وزارة التعليم",
                durationText = "09:10",
                description = "شرح فضل صلاة الجماعة وأنها تفضل صلاة الفذ بسبع وعشرين درجة، وأهمية المحافظة على الصلوات الخمس في أوقاتها.",
                keyTakeaways = listOf(
                    "الصلاة عمود الدين وأول ما يحاسب عليه العبد",
                    "صلاة الجماعة تزيد المحبة والتآخي بين المسلمين"
                ),
                searchQueryUrl = "https://www.youtube.com/results?search_query=عين+الدروس+دراسات+اسلامية+رابع+فضل+صلاة+الجماعة"
            ),
            EducationalVideo(
                id = "vid_isl4_3",
                title = "أنواع التوحيد (توحيد الربوبية والألوهية والأسماء والصفات)",
                category = "قسم التوحيد - أصول العقيدة",
                channelName = "منصة مدرستي - الدراسات الإسلامية",
                durationText = "10:05",
                description = "درس مرئي مبسط لطلاب الصف الرابع الابتدائي يشرح أقسام التوحيد الثلاثة مع أمثلة واضحة من القرآن الكريم.",
                keyTakeaways = listOf(
                    "توحيد الربوبية: الإقرار بأن الله هو الخالق الرازق المدبر",
                    "توحيد الألوهية: إفراد الله وحده بالعبادة كالصلاة والدعاء"
                ),
                searchQueryUrl = "https://www.youtube.com/results?search_query=عين+الدروس+توحيد+رابع+ابتدائي+انواع+التوحيد"
            ),
            EducationalVideo(
                id = "vid_isl4_4",
                title = "هدي النبي ﷺ في السلام والاستئذان وبشاشة الوجه",
                category = "قسم الحديث والسيرة",
                channelName = "قناة عين التعليمية - وزارة التعليم",
                durationText = "07:50",
                description = "يستعرض الفيديو أحاديث النبي ﷺ في آداب السلام والاستئذان ثلاثاً، وتبسم المسلم في وجه أخيه كصدقة.",
                keyTakeaways = listOf(
                    "الاستئذان ثلاث مرات فإن أُذن لك وإلا فارجع",
                    "تبسمك في وجه أخيك لك صدقة"
                ),
                searchQueryUrl = "https://www.youtube.com/results?search_query=عين+الدروس+حديث+رابع+ابتدائي+اداب+الاستئذان"
            )
        ),
        exercises = InteractiveExerciseSet(
            topicTitle = "تمارين تفاعلية: الدراسات الإسلامية (الصف الرابع الابتدائي)",
            multipleChoiceList = listOf(
                McqExercise(
                    id = "isl4_mcq_1",
                    question = "ماذا يفعل المسلم أول دخوله المسجد وقبل أن يجلس؟",
                    options = listOf(
                        "يصلي ركعتين تحية المسجد",
                        "يجلس مباشرة ويتحدث بصوت مرتفع",
                        "يركض بين الصفوف",
                        "ينام في وسط الصف"
                    ),
                    correctIndex = 0,
                    correctFeedback = "بارك الله فيك! صلاة ركعتين (تحية المسجد) قبل الجلوس سنة مؤكدة.",
                    incorrectFeedback = "تذكر حديث النبي ﷺ: (إذا دخل أحدكم المسجد فليركع ركعتين قبل أن يجلس)."
                ),
                McqExercise(
                    id = "isl4_mcq_2",
                    question = "ما الدعاء المشروع عند الدخول إلى المسجد بالرجل اليمنى؟",
                    options = listOf(
                        "اللهم افتح لي أبواب رحمتك",
                        "اللهم إني أسألك من فضلك",
                        "الحمد لله الذي أطعمنا وسقانا",
                        "باسمك اللهم أموت وأحيا"
                    ),
                    correctIndex = 0,
                    correctFeedback = "أحسنت يا بطل! عند الدخول نقول: (اللهم افتح لي أبواب رحمتك).",
                    incorrectFeedback = "عند الدخول نقول (اللهم افتح لي أبواب رحمتك)، أما عند الخروج فنقول (اللهم إني أسألك من فضلك)."
                )
            ),
            fillInBlankList = listOf(
                FillBlankExercise(
                    id = "isl4_fib_1",
                    sentenceWithBlank = "تفضل صلاة الجماعة على صلاة الفرد بـ ____ درجة.",
                    wordBank = listOf("سبع وعشرين", "خمس", "ثلاث", "عشر"),
                    correctWord = "سبع وعشرين",
                    correctFeedback = "ممتاز! صلاة الجماعة تفضل صلاة الفذ بسبع وعشرين درجة.",
                    incorrectFeedback = "تذكر الحديث الشريف: صلاة الجماعة تفضل صلاة الفذ بسبع وعشرين درجة."
                )
            ),
            dragAndDropList = listOf(
                DragDropExercise(
                    id = "isl4_dd_1",
                    instruction = "اسحب وطابق كل عمل بالحكم أو الأدب المناسب له في الدراسات الإسلامية:",
                    pairs = listOf(
                        DragDropPair("دخول المسجد بالرجل اليمنى", "اللهم افتح لي أبواب رحمتك"),
                        DragDropPair("الخروج من المسجد بالرجل اليسرى", "اللهم إني أسألك من فضلك"),
                        DragDropPair("إفراد الله بالعبادة كالدعاء والصلاة", "توحيد الألوهية"),
                        DragDropPair("الإقرار بأن الله هو الخالق الرازق", "توحيد الربوبية")
                    ),
                    correctFeedback = "رائع جداً! لقد طابقت الأدعية وأقسام التوحيد بشكل صحيح تماماً!",
                    incorrectFeedback = "راجع الفرق بين دعاء الدخول والخروج وأقسام التوحيد وحاول مرة أخرى."
                )
            )
        ),
        adaptiveQuestions = listOf(
            AdaptiveQuizQuestion(
                id = "isl4_q_e1",
                difficulty = QuestionDifficulty.EASY,
                skillTag = "آداب دخول المسجد",
                question = "بأي قدم يدخل المسلم المسجد؟",
                options = listOf("بالرجل اليمنى", "بالرجل اليسرى", "بالقفز بالقدمين", "لا فرق"),
                correctIndex = 0,
                explanation = "من السنة تقديم الرجل اليمنى عند دخول المسجد وتقديم اليسرى عند الخروج منه."
            ),
            AdaptiveQuizQuestion(
                id = "isl4_q_m1",
                difficulty = QuestionDifficulty.MEDIUM,
                skillTag = "أقسام التوحيد",
                question = "صرف العبادة لله وحده مثل الصلاة والدعاء والنذر يُسمى:",
                options = listOf("توحيد الألوهية", "توحيد الربوبية", "توحيد الأسماء والصفات", "الإحسان"),
                correctIndex = 0,
                explanation = "توحيد الألوهية (توحيد العبادة) هو إفراد الله بأفعال العباد كالصلاة والدعاء."
            ),
            AdaptiveQuizQuestion(
                id = "isl4_q_h1",
                difficulty = QuestionDifficulty.HARD,
                skillTag = "أحكام تحية المسجد والاستئذان",
                question = "كم عدد المرات المشروعة للاستئذان عند طرق الباب كما أمرنا النبي ﷺ؟",
                options = listOf("ثلاث مرات فإن أُذن لك وإلا فارجع", "مرة واحدة فقط", "سبع مرات متواصلة", "عشر مرات"),
                correctIndex = 0,
                explanation = "الاستئذان ثلاثاً، فإن أُذن للمسلم دخل، وإن لم يُؤذن له رجع."
            )
        ),
        memoryPairs = listOf(
            GameMemoryPair("im1", "دخول المسجد", "اللهم افتح لي أبواب رحمتك"),
            GameMemoryPair("im2", "خروج المسجد", "اللهم إني أسألك من فضلك"),
            GameMemoryPair("im3", "تحية المسجد", "ركعتان قبل الجلوس"),
            GameMemoryPair("im4", "الاستئذان", "ثلاث مرات فقط")
        )
    )

    // 4. Additional Arabic Language Lesson (لغتي الجميلة)
    val arabicGrammarLesson = CurriculumLesson(
        id = "ara_general_sentence",
        gradeId = "grade_5",
        subjectId = "arabic",
        bookTitle = "كتاب لغتي الجميلة - المنهج السعودي",
        unitTitle = "الوظيفة النحوية والظاهرة الإملائية",
        title = "الجملة الاسمية والفعلية والمبتدأ والخبر",
        summary = "يميز الطالب في هذا الدرس بين الجملة الاسمية التي تبدأ باسم وتتكون من مبتدأ وخبر مرفوعين، والجملة الفعلية التي تبدأ بفعل وتتكون من فعل وفاعل.",
        keyConcepts = listOf(
            "الجملة الاسمية تتكون من ركنين أساسيين: المبتدأ والخبر",
            "المبتدأ والخبر مرفوعان دائماً (بالضمة أو الألف أو الواو)",
            "الجملة الفعلية تبدأ بفعل (ماضٍ، مضارع، أمر) ولكل فعل فاعل"
        ),
        videos = listOf(
            EducationalVideo(
                id = "vid_ara_1",
                title = "المبتدأ والخبر وعلامات رفعهما - لغتي الجميلة (قناة عين)",
                category = "الوظيفة النحوية",
                channelName = "قناة عين التعليمية - وزارة التعليم",
                durationText = "09:20",
                description = "شرح ممتع بالأمثلة الملونة للجملة الاسمية وإعراب المبتدأ والخبر بالحركات الأصلية والفرعية.",
                keyTakeaways = listOf(
                    "علامة الرفع الأصلية هي الضمة للمفرد وجمع التكسير وجمع المؤنث السالم",
                    "يرفع المثنى بالألف وجمع المذكر السالم بالواو"
                ),
                searchQueryUrl = "https://www.youtube.com/results?search_query=عين+الدروس+لغتي+المبتدأ+والخبر"
            )
        ),
        exercises = InteractiveExerciseSet(
            topicTitle = "تمارين تفاعلية: الجملة الاسمية والفعلية (لغتي الجميلة)",
            multipleChoiceList = listOf(
                McqExercise(
                    id = "ara_mcq_1",
                    question = "ما نوع الجملة الآتية: (العلمُ نورٌ يضيءُ العقولَ)؟",
                    options = listOf("جملة اسمية", "جملة فعلية", "شبه جملة", "جملة استفهامية"),
                    correctIndex = 0,
                    correctFeedback = "أحسنت! بدأت الجملة باسم (العلمُ) فهي جملة اسمية.",
                    incorrectFeedback = "انظر إلى الكلمة الأولى (العلمُ)؛ إنها اسم وليست فعلاً، لذلك هي جملة اسمية."
                )
            ),
            fillInBlankList = listOf(
                FillBlankExercise(
                    id = "ara_fib_1",
                    sentenceWithBlank = "في جملة (الطالبان مجتهدان)، علامة رفع المبتدأ (الطالبان) هي ____ لأنه مثنى.",
                    wordBank = listOf("الألف", "الضمة", "الواو", "الفتحة"),
                    correctWord = "الألف",
                    correctFeedback = "ممتاز! المثنى يُرفع وعلامة رفعه الألف.",
                    incorrectFeedback = "تذكر: المثنى يدل على اثنين ويُرفع بالألف."
                )
            ),
            dragAndDropList = listOf(
                DragDropExercise(
                    id = "ara_dd_1",
                    instruction = "اسحب كل كلمة إلى إعرابها أو علامة رفعها الصحيحة:",
                    pairs = listOf(
                        DragDropPair("المعلمُ مخلصٌ", "مرفوع بالضمة (مفرد)"),
                        DragDropPair("المهندسون بارعون", "مرفوع بالواو (جمع مذكر سالم)"),
                        DragDropPair("الطبيبتان ماهرتان", "مرفوع بالألف (مثنى)"),
                        DragDropPair("تشرقُ الشمسُ صباحاً", "جملة فعلية")
                    ),
                    correctFeedback = "إعراب ممتاز يا بطل اللغة العربية!",
                    incorrectFeedback = "راجع علامات رفع المفرد والمثنى وجمع المذكر السالم."
                )
            )
        ),
        adaptiveQuestions = listOf(
            AdaptiveQuizQuestion(
                id = "ara_q_e1",
                difficulty = QuestionDifficulty.EASY,
                skillTag = "تمييز المبتدأ والخبر",
                question = "ما الخبر في جملة: (الوطنُ عزيزٌ)؟",
                options = listOf("عزيزٌ", "الوطنُ", "الـ", "لا يوجد خبر"),
                correctIndex = 0,
                explanation = "كلمة (عزيزٌ) أخبرت عن المبتدأ (الوطنُ) وتممت معنى الجملة."
            ),
            AdaptiveQuizQuestion(
                id = "ara_q_m1",
                difficulty = QuestionDifficulty.MEDIUM,
                skillTag = "علامات الرفع الفرعية",
                question = "ما علامة رفع الفاعل في جملة: (صلى المسلمون في المسجد)؟",
                options = listOf("الواو لأنه جمع مذكر سالم", "الضمة الظاهرة", "الألف", "النون"),
                correctIndex = 0,
                explanation = "(المسلمون) فاعل مرفوع وعلامة رفعه الواو لأنه جمع مذكر سالم."
            ),
            AdaptiveQuizQuestion(
                id = "ara_q_h1",
                difficulty = QuestionDifficulty.HARD,
                skillTag = "التمييز الدقيق بين العلامات الإعرابية",
                question = "أي الجمل الآتية كُتبت بشكل صحيح نحوياً؟",
                options = listOf(
                    "المتسابقان فائزان في السباق",
                    "المتسابقين فائزان في السباق",
                    "المتسابقان فائزين في السباق",
                    "المتسابقون فائزين في السباق"
                ),
                correctIndex = 0,
                explanation = "كلا المبتدأ والخبر مثنى مرفوع وعلامة رفعه الألف: (المتسابقان فائزان)."
            )
        ),
        memoryPairs = listOf(
            GameMemoryPair("am1", "المفرد", "يرفع بالضمة"),
            GameMemoryPair("am2", "المثنى", "يرفع بالألف"),
            GameMemoryPair("am3", "جمع المذكر السالم", "يرفع بالواو"),
            GameMemoryPair("am4", "الجملة الفعلية", "تبدأ بفعل")
        )
    )

    fun getBooksForGrade(gradeId: String): List<CurriculumBook> {
        val gradeTitle = grades.find { it.id == gradeId }?.title ?: "المنهج السعودي"
        return listOf(
            CurriculumBook(
                id = "book_math_$gradeId",
                subjectId = "math",
                title = "كتاب الرياضيات",
                subtitle = "$gradeTitle - الفصل الدراسي الحالي",
                gradeId = gradeId,
                colorHex = 0xFF2563EB,
                lessons = listOf(
                    grade5MathFractionsLesson.copy(
                        id = "math_${gradeId}_fractions",
                        gradeId = gradeId,
                        bookTitle = "كتاب الرياضيات - $gradeTitle"
                    )
                )
            ),
            CurriculumBook(
                id = "book_science_$gradeId",
                subjectId = "science",
                title = "كتاب العلوم",
                subtitle = "$gradeTitle - التجارب والعمليات الحيوية",
                gradeId = gradeId,
                colorHex = 0xFF059669,
                lessons = listOf(
                    grade7SciencePhotosynthesisLesson.copy(
                        id = "sci_${gradeId}_photosynthesis",
                        gradeId = gradeId,
                        bookTitle = "كتاب العلوم - $gradeTitle"
                    )
                )
            ),
            CurriculumBook(
                id = "book_islamic_$gradeId",
                subjectId = "islamic",
                title = "كتاب الدراسات الإسلامية",
                subtitle = "$gradeTitle - التوحيد والفقه والحديث",
                gradeId = gradeId,
                colorHex = 0xFFD97706,
                lessons = listOf(
                    grade4IslamicStudiesLesson.copy(
                        id = "isl_${gradeId}_mosque",
                        gradeId = gradeId,
                        bookTitle = "كتاب الدراسات الإسلامية - $gradeTitle"
                    )
                )
            ),
            CurriculumBook(
                id = "book_arabic_$gradeId",
                subjectId = "arabic",
                title = "كتاب لغتي",
                subtitle = "$gradeTitle - القراءة والوظيفة النحوية",
                gradeId = gradeId,
                colorHex = 0xFF7C3AED,
                lessons = listOf(
                    arabicGrammarLesson.copy(
                        id = "ara_${gradeId}_grammar",
                        gradeId = gradeId,
                        bookTitle = "كتاب لغتي - $gradeTitle"
                    )
                )
            )
        )
    }
}
