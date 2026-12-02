package com.example.data

data class GrammarLesson(
    val title: String,
    val ruleSummary: String,
    val examples: List<String>
)

data class FlashcardItem(
    val word: String,
    val meaning: String,
    val synonym: String,
    val exampleSentence: String
)

data class TransformationDrill(
    val prompt: String,
    val answer: String,
    val ruleNote: String
)

data class ComprehensionPassage(
    val title: String,
    val passage: String,
    val questionsAndAnswers: List<Pair<String, String>>
)

object EnglishLearningData {

    val grammarLessons = listOf(
        GrammarLesson(
            title = "Parts of Speech & Determiners",
            ruleSummary = "Identify Nouns, Pronouns, Adjectives, Verbs, Adverbs, Prepositions, Conjunctions, and Articles (a, an, the).",
            examples = listOf(
                "An honest student always succeeds. ('An' before vowel sound)",
                "She spoke confidently during the debate. (Adverb modifies verb)"
            )
        ),
        GrammarLesson(
            title = "Modal Auxiliaries",
            ruleSummary = "Can (ability), May (permission/possibility), Must (compulsion), Should (advice), Used to (past habit).",
            examples = listOf(
                "You must revise formulas daily. (Compulsion)",
                "May I borrow your notebook? (Polite permission)"
            )
        ),
        GrammarLesson(
            title = "Clauses & Transformation",
            ruleSummary = "Noun, Adjective, and Adverb clauses; No sooner...than; Not only...but also; Remove 'too'.",
            examples = listOf(
                "As soon as the bell rang, students entered. -> No sooner did the bell ring than students entered.",
                "The box is too heavy to lift. -> The box is so heavy that it cannot be lifted."
            )
        ),
        GrammarLesson(
            title = "Infinitives, Gerunds & Participles",
            ruleSummary = "Infinitive = to + V1; Gerund = V-ing acting as noun; Present/Past Participle acts as adjective.",
            examples = listOf(
                "Reading books daily improves vocabulary. ('Reading' = Gerund)",
                "He hopes to score 95% in SSC. ('to score' = Infinitive)"
            )
        )
    )

    val tensesChart = listOf(
        GrammarLesson("Simple Present", "Subject + V1 (s/es) + Object", listOf("She studies Science every evening.")),
        GrammarLesson("Present Continuous", "Subject + am/is/are + V-ing + Object", listOf("They are solving Algebra problems.")),
        GrammarLesson("Present Perfect", "Subject + have/has + V3 + Object", listOf("I have completed Chapter 4.")),
        GrammarLesson("Present Perfect Continuous", "Subject + have/has + been + V-ing + since/for", listOf("He has been practising since 6 AM.")),
        GrammarLesson("Simple Past", "Subject + V2 + Object", listOf("We revised all 2024 board papers.")),
        GrammarLesson("Past Continuous", "Subject + was/were + V-ing + Object", listOf("The teacher was explaining Pythagoras theorem.")),
        GrammarLesson("Past Perfect", "Subject + had + V3 + Object", listOf("She had finished the test before the bell rang.")),
        GrammarLesson("Past Perfect Continuous", "Subject + had been + V-ing", listOf("They had been preparing for months.")),
        GrammarLesson("Simple Future", "Subject + will/shall + V1 + Object", listOf("You will achieve your target score.")),
        GrammarLesson("Future Continuous", "Subject + will be + V-ing + Object", listOf("Students will be writing the SSC exam in March.")),
        GrammarLesson("Future Perfect", "Subject + will have + V3 + Object", listOf("By February, we will have revised the full syllabus.")),
        GrammarLesson("Future Perfect Continuous", "Subject + will have been + V-ing", listOf("By next week, I will have been studying here for a year."))
    )

    val vocabularyFlashcards = listOf(
        FlashcardItem("Perseverance", "Continued effort despite difficulties", "Persistence, Determination", "Perseverance is the secret behind every 95%+ scorer."),
        FlashcardItem("Eloquent", "Fluent and persuasive in speaking or writing", "Articulate, Expressive", "She delivered an eloquent speech on conservation."),
        FlashcardItem("Inevitable", "Certain to happen; unavoidable", "Unavoidable, Assured", "Success is inevitable with disciplined daily revision."),
        FlashcardItem("Compassion", "Sympathetic concern for the suffering of others", "Empathy, Kindness", "Pandit Ravi Shankar showed deep compassion for Anant."),
        FlashcardItem("Prudent", "Acting with care and thought for the future", "Wise, Judicious", "Making a balanced study timetable is a prudent decision."),
        FlashcardItem("Resilience", "Capacity to recover quickly from difficulties", "Toughness, Grit", "The young seagull's flight showed courage and resilience."),
        FlashcardItem("Meticulous", "Showing great attention to detail", "Thorough, Precise", "Meticulous presentation earns full marks in Geometry."),
        FlashcardItem("Alacrity", "Brisk and cheerful readiness", "Eagerness, Readiness", "Students accepted the mock challenge with alacrity.")
    )

    val voiceDrills = listOf(
        TransformationDrill("The teacher praised the diligent student.", "The diligent student was praised by the teacher.", "Simple Past: Object + was/were + V3 + by + Subject"),
        TransformationDrill("She is writing an essay on heritage.", "An essay on heritage is being written by her.", "Present Continuous: is/am/are + being + V3"),
        TransformationDrill("Close the laboratory door.", "Let the laboratory door be closed.", "Imperative: Let + Object + be + V3"),
        TransformationDrill("Who discovered the law of gravitation?", "By whom was the law of gravitation discovered?", "Interrogative 'Who' changes to 'By whom'"),
        TransformationDrill("We must protect our environment.", "Our environment must be protected by us.", "Modal + V1 -> Modal + be + V3")
    )

    val speechDrills = listOf(
        TransformationDrill("Rohan said, \"I am revising Trigonometry today.\"", "Rohan said that he was revising Trigonometry that day.", "Present Continuous -> Past Continuous; today -> that day"),
        TransformationDrill("The teacher said to us, \"Work hard for your dreams.\"", "The teacher advised us to work hard for our dreams.", "Imperative sentence uses 'advised/ordered + to + V1'"),
        TransformationDrill("Meera asked Amit, \"Have you downloaded the 2025 paper?\"", "Meera asked Amit if he had downloaded the 2025 paper.", "Yes/No question uses 'if/whether' and Past Perfect"),
        TransformationDrill("The coach said, \"What a brilliant shot!\"", "The coach exclaimed that it was a very brilliant shot.", "Exclamatory -> Assertive with 'exclaimed' and 'very'")
    )

    val essayTopics = listOf(
        "My Aim in Life — Scoring 95%+ and Beyond",
        "Importance of Discipline and Time Management for Students",
        "Science and Technology: Boon or Bane?",
        "Conservation of Environment Begins at School",
        "Autobiography of a Textbook"
    )

    val letterTemplates = listOf(
        "Formal Letter" to """
            [Sender's Name & Address]
            12, Shivaji Nagar, Pune - 411005
            15th February 2026

            To,
            The Chief Librarian,
            City Central Library, Pune.

            Subject: Request for SSC Reference Books and Study Room Access.

            Respected Sir/Madam,
            I am a Class 10 student preparing for the Maharashtra State Board SSC examinations...
            Thanking you.

            Yours faithfully,
            Aarav Kulkarni
        """.trimIndent(),
        "Informal Letter" to """
            45, Lokmanya Colony, Nashik
            15th February 2026

            Dear Cousin Rohan,
            I hope this letter finds you in great health and high spirits! With our SSC exams approaching, I wanted to share my daily study plan...

            Convey my regards to Uncle and Aunt.

            Yours lovingly,
            Sneha
        """.trimIndent()
    )

    val comprehensions = listOf(
        ComprehensionPassage(
            title = "The Discipline of Daily Practice",
            passage = "Consistent daily effort often outperforms last-minute cramming. When students break a vast syllabus into manageable 45-minute study blocks, the brain consolidates concepts far more effectively. Reviewing mistakes after every mock test transforms weak topics into scoring strengths before the final board examination.",
            questionsAndAnswers = listOf(
                "A1. What outperforms last-minute cramming?" to "Consistent daily effort outperforms last-minute cramming.",
                "A2. How long should manageable study blocks be?" to "45-minute study blocks help the brain consolidate concepts effectively.",
                "A3. Find synonym from passage for 'huge/large'." to "Vast.",
                "A4. Rewrite using 'Not only...but also': Daily practice builds clarity and boosts confidence." to "Daily practice not only builds clarity but also boosts confidence.",
                "A5. Personal Response: How do you revise weak topics?" to "I solve chapter-wise tests, note down errors, and practice similar questions until confident."
            )
        )
    )

    val speakingPrompts = listOf(
        "Good morning everyone. Today I will speak about the importance of consistent hard work for the SSC board examination.",
        "Science teaches us to question, observe, and verify facts through experimentation.",
        "Time management means prioritizing important chapters before urgent distractions.",
        "Reading English newspapers daily improves both vocabulary and comprehension speed."
    )

    val englishMcqQuestions = listOf(
        GeneratedQuestion(0, "Grammar - Clauses", "MCQ", "Identify the modal auxiliary showing compulsion: 'Students ___ submit the journal tomorrow.'", listOf("may", "might", "must", "could"), 2, "must", "'Must' expresses strong obligation or compulsion.", 1),
        GeneratedQuestion(1, "Active & Passive Voice", "MCQ", "Choose correct passive voice: 'She solved the puzzle.'", listOf("The puzzle is solved by her.", "The puzzle was solved by her.", "The puzzle had solved by her.", "The puzzle was solving by her."), 1, "The puzzle was solved by her.", "Simple past active becomes 'was/were + V3'.", 1),
        GeneratedQuestion(2, "Direct & Indirect Speech", "MCQ", "He said, \"I will study tonight.\" Choose indirect form:", listOf("He said that he would study that night.", "He said that he will study tonight.", "He told he would study tonight.", "He asked if he would study that night."), 0, "He said that he would study that night.", "'will' -> 'would', 'tonight' -> 'that night'.", 1),
        GeneratedQuestion(3, "Tenses", "MCQ", "Identify the tense: 'By March, we will have completed revision.'", listOf("Simple Future", "Future Continuous", "Future Perfect", "Present Perfect"), 2, "Future Perfect", "'will have + V3' is Future Perfect tense.", 1),
        GeneratedQuestion(4, "Figures of Speech", "MCQ", "'Where the mind is without fear and the head is held high' features:", listOf("Alliteration", "Onomatopoeia", "Oxymoron", "Hyperbole"), 0, "Alliteration", "Repetition of 'h' sound in 'head' and 'held high' is Alliteration.", 1),
        GeneratedQuestion(5, "Vocabulary", "MCQ", "Choose the antonym of 'Optimistic':", listOf("Hopeful", "Pessimistic", "Cheerful", "Diligent"), 1, "Pessimistic", "Pessimistic means expecting the worst, opposite of optimistic.", 1),
        GeneratedQuestion(6, "Transformation", "MCQ", "Add question tag: 'Let us start the revision, ___?'", listOf("isn't it", "shall we", "will you", "don't we"), 1, "shall we", "Sentences starting with 'Let us / Let's' take 'shall we?' as question tag.", 1),
        GeneratedQuestion(7, "Grammar", "MCQ", "Pick the gerund in: 'Swimming is great exercise.'", listOf("is", "great", "exercise", "Swimming"), 3, "Swimming", "'Swimming' is a verb+ing acting as the subject noun (gerund).", 1),
        GeneratedQuestion(8, "Articles", "MCQ", "Choose correct article: 'He is ___ university topper.'", listOf("a", "an", "the", "no article"), 0, "a", "'University' begins with a consonant 'yoo' sound, so 'a' is used.", 1),
        GeneratedQuestion(9, "Prepositions", "MCQ", "Fill in blank: 'She congratulated me ___ my 96% score.'", listOf("for", "on", "at", "with"), 1, "on", "The verb 'congratulate' is always followed by the preposition 'on'.", 1)
    )
}
