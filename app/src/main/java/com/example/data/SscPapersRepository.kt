package com.example.data

object SscPapersRepository {

    val availableYears: List<Int> = listOf(2025, 2024, 2023, 2022, 2021)

    val allPapers: List<BoardPaper> by lazy {
        SscCurriculumRepository.subjects.flatMap { subject ->
            availableYears.map { year ->
                buildPaperFor(subject, year)
            }
        }
    }

    fun getPaperById(id: String): BoardPaper? = allPapers.firstOrNull { it.id == id }

    private fun buildPaperFor(subject: SscSubject, year: Int): BoardPaper {
        val duration = if (subject.totalBoardMarks >= 80) "3 Hours" else "2 Hours"
        val ch1 = subject.chapters.getOrNull(0)
        val ch2 = subject.chapters.getOrNull(1)
        val ch3 = subject.chapters.getOrNull(2)
        val ch4 = subject.chapters.getOrNull(3) ?: ch1

        val sections = when (subject.id) {
            "math1", "math2" -> listOf(
                BoardPaperSection(
                    sectionTitle = "Q.1 (A) Choose the correct alternative (4 Marks)",
                    instructions = "Attempt all 4 sub-questions. Write only the alphabet of the correct option.",
                    marks = 4,
                    questions = listOf(
                        "1. Objective concept from ${ch1?.title ?: subject.nameEn} (${year} Board Pattern).",
                        "2. Formula application from ${ch2?.title ?: subject.nameEn}.",
                        "3. Property/Theorem verification from ${ch3?.title ?: subject.nameEn}.",
                        "4. Direct numerical MCQ from ${ch4?.title ?: subject.nameEn}."
                    )
                ),
                BoardPaperSection(
                    sectionTitle = "Q.1 (B) Solve the following sub-questions (4 Marks)",
                    instructions = "Attempt all 4 sub-questions (1 mark each).",
                    marks = 4,
                    questions = ch1?.importantQuestions?.take(2).orEmpty() +
                        listOf(
                            "3. State key formula from ${ch2?.title ?: subject.nameEn}: ${ch2?.keyFormulasOrPoints?.firstOrNull().orEmpty()}",
                            "4. Short 1-step calculation based on ${ch3?.title ?: subject.nameEn}."
                        )
                ),
                BoardPaperSection(
                    sectionTitle = "Q.2 (A) Complete the following activities (Any 2) (4 Marks)",
                    instructions = "Fill in the boxes with accurate algebraic/geometric steps.",
                    marks = 4,
                    questions = listOf(
                        "Activity 1 (${ch1?.title}): ${ch1?.practiceExercises?.firstOrNull().orEmpty()}",
                        "Activity 2 (${ch2?.title}): ${ch2?.practiceExercises?.firstOrNull().orEmpty()}",
                        "Activity 3 (${ch3?.title}): ${ch3?.practiceExercises?.firstOrNull().orEmpty()}"
                    )
                ),
                BoardPaperSection(
                    sectionTitle = "Q.2 (B) Solve the following sub-questions (Any 4) (8 Marks)",
                    instructions = "2 marks each. Show complete intermediate steps.",
                    marks = 8,
                    questions = subject.chapters.take(4).mapIndexed { idx, ch ->
                        "${idx + 1}. (${ch.title}) ${ch.importantQuestions.firstOrNull().orEmpty()}"
                    }
                ),
                BoardPaperSection(
                    sectionTitle = "Q.3 (A) Activity (Any 1) & Q.3 (B) Solve (Any 2) (9 Marks)",
                    instructions = "3 marks each. Theorems and multi-step problems.",
                    marks = 9,
                    questions = listOf(
                        "(A) Activity: Prove/derive result from ${ch1?.title}.",
                        "(B) 1. ${ch2?.importantQuestions?.lastOrNull().orEmpty()}",
                        "(B) 2. ${ch3?.importantQuestions?.lastOrNull().orEmpty()}",
                        "(B) 3. ${ch4?.importantQuestions?.lastOrNull().orEmpty()}"
                    )
                ),
                BoardPaperSection(
                    sectionTitle = "Q.4 & Q.5 Challenging / Creative Questions (11 Marks)",
                    instructions = "HOTS questions based on SSC Class 10 syllabus.",
                    marks = 11,
                    questions = listOf(
                        "Q.4 (Any 2, 8 Marks): Application word problem combining ${ch1?.title} and ${ch2?.title}.",
                        "Q.5 (Any 1, 3 Marks): Open-ended problem from ${ch4?.title}: ${ch4?.practiceExercises?.lastOrNull().orEmpty()}"
                    )
                )
            )
            "science1", "science2" -> listOf(
                BoardPaperSection(
                    sectionTitle = "Q.1 (A) Multiple Choice Questions (5 Marks)",
                    instructions = "All 5 questions are compulsory. 1 mark each.",
                    marks = 5,
                    questions = subject.chapters.take(5).mapIndexed { idx, ch ->
                        "${idx + 1}. Concept check from ${ch.title}: ${ch.keyFormulasOrPoints.firstOrNull().orEmpty()}"
                    }
                ),
                BoardPaperSection(
                    sectionTitle = "Q.1 (B) Answer the following (5 Marks)",
                    instructions = "Odd man out, correlation, true/false, match the columns, or name the following.",
                    marks = 5,
                    questions = subject.chapters.drop(5).take(5).mapIndexed { idx, ch ->
                        "${idx + 1}. Identify/Correlate from ${ch.title}: ${ch.summaryNotes.firstOrNull().orEmpty()}"
                    }
                ),
                BoardPaperSection(
                    sectionTitle = "Q.2 (A) Give Scientific Reasons (Any 2) (4 Marks)",
                    instructions = "Write at least 2 valid scientific points per reason.",
                    marks = 4,
                    questions = listOf(
                        "1. (${ch1?.title}) ${ch1?.importantQuestions?.lastOrNull().orEmpty()}",
                        "2. (${ch3?.title}) ${ch3?.importantQuestions?.lastOrNull().orEmpty()}",
                        "3. (${subject.chapters.getOrNull(4)?.title}) ${subject.chapters.getOrNull(4)?.importantQuestions?.lastOrNull().orEmpty()}"
                    )
                ),
                BoardPaperSection(
                    sectionTitle = "Q.2 (B) Answer the following (Any 3) (6 Marks)",
                    instructions = "Short answers, definitions, numericals, or flowcharts (2 marks each).",
                    marks = 6,
                    questions = subject.chapters.take(5).mapIndexed { idx, ch ->
                        "${idx + 1}. ${ch.practiceExercises.firstOrNull().orEmpty()}"
                    }
                ),
                BoardPaperSection(
                    sectionTitle = "Q.3 Answer the following (Any 5) (15 Marks)",
                    instructions = "3 marks each. Paragraph/diagram/equation-based board questions.",
                    marks = 15,
                    questions = subject.chapters.take(7).mapIndexed { idx, ch ->
                        "${idx + 1}. (${ch.title}) ${ch.importantQuestions.firstOrNull().orEmpty()}"
                    }
                ),
                BoardPaperSection(
                    sectionTitle = "Q.4 Answer any one of the following (5 Marks)",
                    instructions = "Long descriptive / diagram-labelled question (5 marks).",
                    marks = 5,
                    questions = listOf(
                        "1. Explain in detail with neat labelled diagram: ${subject.chapters.getOrNull(3)?.importantQuestions?.firstOrNull().orEmpty()}",
                        "2. Comprehensive analysis from ${subject.chapters.getOrNull(7)?.title}: ${subject.chapters.getOrNull(7)?.importantQuestions?.firstOrNull().orEmpty()}"
                    )
                )
            )
            "history", "geography" -> listOf(
                BoardPaperSection(
                    sectionTitle = "Q.1 Choose the correct option & Identify wrong pair (6 Marks)",
                    instructions = "Rewrite full statements with correct alternatives.",
                    marks = 6,
                    questions = subject.chapters.mapIndexed { idx, ch ->
                        "${idx + 1}. Objective / Wrong pair question from ${ch.title}."
                    }
                ),
                BoardPaperSection(
                    sectionTitle = "Q.2 Complete Concept Maps & Short Notes (8 Marks)",
                    instructions = "Draw neat boxes / write 4 crisp points for each short note.",
                    marks = 8,
                    questions = subject.chapters.mapIndexed { idx, ch ->
                        "${idx + 1}. (${ch.title}) ${ch.practiceExercises.firstOrNull().orEmpty()}"
                    }
                ),
                BoardPaperSection(
                    sectionTitle = "Q.3 Explain the statements with reasons (Any 2/3) (8 Marks)",
                    instructions = "Give historical or geographical justification.",
                    marks = 8,
                    questions = subject.chapters.mapIndexed { idx, ch ->
                        "${idx + 1}. ${ch.importantQuestions.firstOrNull().orEmpty()}"
                    }
                ),
                BoardPaperSection(
                    sectionTitle = "Q.4 Passage / Map / Graph Reading (8 Marks)",
                    instructions = "Observe the given source and answer all sub-questions.",
                    marks = 8,
                    questions = listOf(
                        "1. Read passage / map / graph related to ${ch2?.title} & ${ch3?.title}.",
                        "2. Answer 4 analytical sub-questions based on SSC Board pattern ($year)."
                    )
                ),
                BoardPaperSection(
                    sectionTitle = "Q.5 Answer in detail (Any 2) (10 Marks)",
                    instructions = "Write structured answers with introduction and bullet points.",
                    marks = 10,
                    questions = subject.chapters.mapIndexed { idx, ch ->
                        "${idx + 1}. ${ch.importantQuestions.lastOrNull().orEmpty()}"
                    }
                )
            )
            else -> listOf(
                BoardPaperSection(
                    sectionTitle = "Section I: Language Study / भाषाभ्यास (10 Marks)",
                    instructions = "Do as directed: Vocabulary, Grammar transformations, Sentence building.",
                    marks = 10,
                    questions = listOf(
                        "1. Compound words, Infinitive/Gerund, Punctuation, Word chain, Hidden words.",
                        "2. Clauses, Transformation of sentences (Voice / Direct-Indirect / Tense)."
                    )
                ),
                BoardPaperSection(
                    sectionTitle = "Section II: Textual Passages / गद्य विभाग (20 Marks)",
                    instructions = "Read the seen passages and complete A1–A5 activities.",
                    marks = 20,
                    questions = listOf(
                        "Passage 1 (${ch1?.title}): ${ch1?.importantQuestions?.lastOrNull().orEmpty()}",
                        "Passage 2 (${ch2?.title}): ${ch2?.importantQuestions?.firstOrNull().orEmpty()}"
                    )
                ),
                BoardPaperSection(
                    sectionTitle = "Section III: Poetry & Appreciation / पद्य व रसग्रहण (15 Marks)",
                    instructions = "Comprehension + Poem Appreciation in paragraph/point format.",
                    marks = 15,
                    questions = listOf(
                        "1. Poem comprehension from ${ch1?.title}.",
                        "2. Appreciation (${year} Board): ${ch1?.importantQuestions?.firstOrNull().orEmpty()}"
                    )
                ),
                BoardPaperSection(
                    sectionTitle = "Section IV: Non-Textual Passage & Summary (15 Marks)",
                    instructions = "Read unseen passage carefully and write a concise summary with title.",
                    marks = 15,
                    questions = listOf(
                        "1. Unseen passage activities (A1–A5) — 10 Marks.",
                        "2. Summary writing of the same passage — 5 Marks."
                    )
                ),
                BoardPaperSection(
                    sectionTitle = "Section V: Writing Skills / उपयोजित लेखन (20 Marks)",
                    instructions = "Letter Writing, Information Transfer / Dialogue, Speech / Essay.",
                    marks = 20,
                    questions = listOf(
                        "1. Letter Writing (Formal or Informal) — 5 Marks: ${ch3?.practiceExercises?.firstOrNull().orEmpty()}",
                        "2. Information Transfer / View-Counterview / Advertisement — 5 Marks.",
                        "3. Speech Writing / Essay Writing / Expansion of Theme — 10 Marks: ${ch4?.practiceExercises?.firstOrNull().orEmpty()}"
                    )
                )
            )
        }

        return BoardPaper(
            id = "${subject.id}_$year",
            subjectId = subject.id,
            subjectName = subject.nameEn,
            year = year,
            totalMarks = subject.totalBoardMarks,
            durationText = duration,
            boardInstructions = listOf(
                "Maharashtra State Board of Secondary & Higher Secondary Education (SSC) — March $year Pattern.",
                "All questions are compulsory unless internal choice is specified.",
                "Figures to the right indicate full marks. Use clean diagrams and steps wherever necessary."
            ),
            sections = sections
        )
    }

    fun getQuickOfflineMockQuestions(subject: SscSubject): List<GeneratedQuestion> {
        return when (subject.id) {
            "math1" -> listOf(
                GeneratedQuestion(0, "Linear Equations", "MCQ", "For simultaneous equations in x and y, if Dx = 49, Dy = -63 and D = 7, what is x?", listOf("7", "-7", "1/7", "-9"), 0, "x = Dx / D = 49 / 7 = 7", "By Cramer's rule, x = Dx / D = 49 / 7 = 7.", 1),
                GeneratedQuestion(1, "Quadratic Equations", "MCQ", "Which of the following is a quadratic equation?", listOf("5/x - 3 = x²", "x(x + 5) = 2", "n - 1 = 2n", "(1/x²)(x+2) = x"), 1, "x(x + 5) = 2 -> x² + 5x - 2 = 0", "Expanding x(x + 5) = 2 gives x² + 5x - 2 = 0, which has degree 2.", 1),
                GeneratedQuestion(2, "Arithmetic Progression", "MCQ", "In an AP, if d = -4, n = 7, tn = 4, then what is a?", listOf("6", "7", "20", "28"), 3, "a = 28", "tn = a + (n-1)d => 4 = a + 6(-4) => 4 = a - 24 => a = 28.", 1),
                GeneratedQuestion(3, "Financial Planning", "MCQ", "What is the rate of GST on essential goods like foodgrains?", listOf("0%", "5%", "12%", "18%"), 0, "0%", "Essential commodities like unwrapped foodgrains attract 0% GST.", 1),
                GeneratedQuestion(4, "Probability", "MCQ", "Which number cannot represent a probability?", listOf("2/3", "1.5", "15%", "0.7"), 1, "1.5", "Probability always lies between 0 and 1 (inclusive); 1.5 > 1.", 1),
                GeneratedQuestion(5, "Statistics", "MCQ", "If the central angle for an item in a pie chart is 90°, what percentage of total does it represent?", listOf("15%", "20%", "25%", "30%"), 2, "25%", "(90 / 360) × 100 = 25%.", 1),
                GeneratedQuestion(6, "Quadratic Equations", "MCQ", "What is the discriminant Δ of x² + 10x - 7 = 0?", listOf("72", "128", "-128", "28"), 1, "128", "Δ = b² - 4ac = 10² - 4(1)(-7) = 100 + 28 = 128.", 1),
                GeneratedQuestion(7, "Linear Equations", "MCQ", "To draw graph of 4x + 5y = 19, find y when x = 1.", listOf("4", "3", "2", "-3"), 1, "3", "4(1) + 5y = 19 => 5y = 15 => y = 3.", 1),
                GeneratedQuestion(8, "Arithmetic Progression", "MCQ", "Find the sum of the first 10 natural numbers.", listOf("45", "50", "55", "65"), 2, "55", "Sn = n(n+1)/2 = 10 × 11 / 2 = 55.", 1),
                GeneratedQuestion(9, "Probability", "MCQ", "A die is rolled. What is the probability of getting an even prime number?", listOf("1/2", "1/3", "1/6", "5/6"), 2, "1/6", "2 is the only even prime number on a die, so P = 1/6.", 1)
            )
            "science1" -> listOf(
                GeneratedQuestion(0, "Gravitation", "MCQ", "The SI unit of Universal Gravitational Constant G is:", listOf("N·m²/kg²", "N·kg²/m²", "m/s²", "N·m/kg"), 0, "N·m²/kg²", "From F = G m1 m2 / r², G = F r² / (m1 m2) -> N·m²/kg².", 1),
                GeneratedQuestion(1, "Periodic Classification", "MCQ", "Halogens belong to which group of the Modern Periodic Table?", listOf("Group 1", "Group 2", "Group 17", "Group 18"), 2, "Group 17", "F, Cl, Br, I are Halogens placed in Group 17.", 1),
                GeneratedQuestion(2, "Chemical Reactions", "MCQ", "Rusting of iron is which type of chemical process?", listOf("Reduction", "Oxidation", "Neutralization", "Sublimation"), 1, "Oxidation", "Iron reacts with oxygen and moisture to form hydrated ferric oxide (oxidation).", 1),
                GeneratedQuestion(3, "Effects of Electric Current", "MCQ", "Which rule determines the direction of force on a current-carrying conductor in a magnetic field?", listOf("Fleming's Right-Hand Rule", "Fleming's Left-Hand Rule", "Right-Hand Thumb Rule", "Ohm's Law"), 1, "Fleming's Left-Hand Rule", "Electric motors use Fleming's Left-Hand Rule for force direction.", 1),
                GeneratedQuestion(4, "Heat", "MCQ", "Water exhibits maximum density at:", listOf("0°C", "4°C", "10°C", "100°C"), 1, "4°C", "Due to anomalous expansion, water is densest at 4°C.", 1),
                GeneratedQuestion(5, "Refraction of Light", "MCQ", "When light travels from rarer to denser medium, it:", listOf("Bends away from normal", "Bends towards normal", "Goes undeviated", "Reflects completely"), 1, "Bends towards normal", "Speed decreases in denser medium, bending the ray towards the normal.", 1),
                GeneratedQuestion(6, "Lenses", "MCQ", "Myopia (nearsightedness) is corrected using a:", listOf("Convex lens", "Concave lens", "Bifocal lens", "Plane glass"), 1, "Concave lens", "Concave lens diverges rays so the image focuses cleanly on the retina.", 1),
                GeneratedQuestion(7, "Metallurgy", "MCQ", "The chief ore of Aluminium is:", listOf("Cinnabar", "Haematite", "Bauxite", "Calamine"), 2, "Bauxite", "Bauxite (Al2O3·nH2O) is the primary ore of Aluminium.", 1),
                GeneratedQuestion(8, "Carbon Compounds", "MCQ", "The functional group in Ethanol (CH3-CH2-OH) is:", listOf("-CHO", "-COOH", "-OH", "-CO-"), 2, "-OH", "Alcohols contain the hydroxyl (-OH) functional group.", 1),
                GeneratedQuestion(9, "Space Missions", "MCQ", "At what approximate height do Geostationary satellites orbit Earth?", listOf("400 km", "2,000 km", "35,780 km", "100,000 km"), 2, "35,780 km", "High Earth Orbit geostationary satellites orbit at ~35,780 km.", 1)
            )
            else -> subject.chapters.take(5).flatMapIndexed { idx, ch ->
                listOf(
                    GeneratedQuestion(
                        index = idx * 2,
                        topic = ch.title,
                        type = "MCQ",
                        questionText = "In ${subject.nameEn} (${ch.title}), which key concept carries ${ch.weightageMarks} board weightage?",
                        options = listOf(
                            ch.keyFormulasOrPoints.firstOrNull() ?: ch.summaryNotes.firstOrNull() ?: "Core concept",
                            "Unrelated historical theorem",
                            "Out-of-syllabus topic",
                            "None of the above"
                        ),
                        correctOptionIndex = 0,
                        modelAnswer = ch.keyFormulasOrPoints.firstOrNull() ?: ch.summaryNotes.firstOrNull().orEmpty(),
                        explanation = ch.summaryNotes.joinToString(" "),
                        maxMarks = 1
                    ),
                    GeneratedQuestion(
                        index = idx * 2 + 1,
                        topic = ch.title,
                        type = "MCQ",
                        questionText = "Which statement accurately describes '${ch.title}' in the Maharashtra SSC Class 10 syllabus?",
                        options = listOf(
                            "It is not part of SSC Board evaluation",
                            ch.summaryNotes.firstOrNull() ?: "Essential SSC unit",
                            "Applies only to Class 8",
                            "Excludes board writing practice"
                        ),
                        correctOptionIndex = 1,
                        modelAnswer = ch.summaryNotes.firstOrNull().orEmpty(),
                        explanation = ch.summaryNotes.joinToString(" "),
                        maxMarks = 1
                    )
                )
            }
        }
    }
}
