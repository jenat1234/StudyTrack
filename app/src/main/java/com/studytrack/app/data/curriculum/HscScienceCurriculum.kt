package com.studytrack.app.data.curriculum

data class HscSubjectSpec(
    val name: String,
    val colorHex: Long,
    val aliases: List<String> = emptyList(),
    val chapters: List<String>
)

object HscScienceCurriculum {

    val subjects: List<HscSubjectSpec> = listOf(
        HscSubjectSpec(
            name = "Physics",
            colorHex = 0xFF1565C0L,
            chapters = listOf(
                "1st Paper - Ch 1: Physical World and Measurement",
                "1st Paper - Ch 2: Vector",
                "1st Paper - Ch 3: Dynamics",
                "1st Paper - Ch 4: Newtonian Mechanics",
                "1st Paper - Ch 5: Work, Energy and Power",
                "1st Paper - Ch 6: Gravitation and Gravity",
                "1st Paper - Ch 7: Structural Properties of Matter",
                "1st Paper - Ch 8: Periodic Motion",
                "1st Paper - Ch 9: Waves",
                "1st Paper - Ch 10: Ideal Gas and Kinetic Theory of Gases",
                "2nd Paper - Ch 1: Thermodynamics",
                "2nd Paper - Ch 2: Static Electricity",
                "2nd Paper - Ch 3: Current Electricity",
                "2nd Paper - Ch 4: Magnetic Effect of Current and Magnetism",
                "2nd Paper - Ch 5: Electromagnetic Induction and Alternating Current",
                "2nd Paper - Ch 6: Geometrical Optics",
                "2nd Paper - Ch 7: Physical Optics",
                "2nd Paper - Ch 8: Introduction to Modern Physics",
                "2nd Paper - Ch 9: Atomic Model and Nuclear Physics",
                "2nd Paper - Ch 10: Semiconductor and Electronics",
                "2nd Paper - Ch 11: Astronomy"
            )
        ),
        HscSubjectSpec(
            name = "Chemistry",
            colorHex = 0xFF00838FL,
            chapters = listOf(
                "1st Paper - Ch 1: Safe Use of Laboratory",
                "1st Paper - Ch 2: Qualitative Chemistry",
                "1st Paper - Ch 3: Periodic Properties and Chemical Bonding",
                "1st Paper - Ch 4: Chemical Changes",
                "1st Paper - Ch 5: Vocational Chemistry",
                "2nd Paper - Ch 1: Environmental Chemistry",
                "2nd Paper - Ch 2: Organic Chemistry",
                "2nd Paper - Ch 3: Quantitative Chemistry",
                "2nd Paper - Ch 4: Electrochemistry",
                "2nd Paper - Ch 5: Economic Chemistry"
            )
        ),
        HscSubjectSpec(
            name = "Biology",
            colorHex = 0xFF2E7D32L,
            chapters = listOf(
                "1st Paper - Ch 1: Cell and Its Structure",
                "1st Paper - Ch 2: Cell Division",
                "1st Paper - Ch 3: Cell Chemistry",
                "1st Paper - Ch 4: Microorganisms",
                "1st Paper - Ch 5: Algae and Fungi",
                "1st Paper - Ch 6: Bryophyta and Pteridophyta",
                "1st Paper - Ch 7: Gymnosperms and Angiosperms",
                "1st Paper - Ch 8: Tissue and Tissue System",
                "1st Paper - Ch 9: Plant Physiology",
                "1st Paper - Ch 10: Plant Reproduction",
                "1st Paper - Ch 11: Biotechnology",
                "1st Paper - Ch 12: Environment, Extension and Conservation of Organisms",
                "2nd Paper - Ch 1: Animal Diversity and Classification",
                "2nd Paper - Ch 2: Animal's Identity (Hydra, Grasshopper, Rui Fish)",
                "2nd Paper - Ch 3: Human Physiology: Digestion and Absorption",
                "2nd Paper - Ch 4: Human Physiology: Blood and Circulation",
                "2nd Paper - Ch 5: Human Physiology: Breathing and Respiration",
                "2nd Paper - Ch 6: Human Physiology: Wastes and Excretion",
                "2nd Paper - Ch 7: Human Physiology: Locomotion and Organelles",
                "2nd Paper - Ch 8: Human Physiology: Coordination and Control",
                "2nd Paper - Ch 9: Continuation of Human Life",
                "2nd Paper - Ch 10: Defense of Human Body (Immunity)",
                "2nd Paper - Ch 11: Genetics and Evolution",
                "2nd Paper - Ch 12: Animal Behavior"
            )
        ),
        HscSubjectSpec(
            name = "Higher Mathematics",
            colorHex = 0xFF5E35B1L,
            aliases = listOf("Higher Math", "Math", "Mathematics"),
            chapters = listOf(
                "1st Paper - Ch 1: Matrices and Determinants",
                "1st Paper - Ch 2: Vectors",
                "1st Paper - Ch 3: Straight Lines",
                "1st Paper - Ch 4: Circle",
                "1st Paper - Ch 5: Permutations and Combinations",
                "1st Paper - Ch 6: Trigonometric Ratios",
                "1st Paper - Ch 7: Trigonometric Ratios of Associated Angles",
                "1st Paper - Ch 8: Functions and Graphs of Functions",
                "1st Paper - Ch 9: Differentiation",
                "1st Paper - Ch 10: Integration",
                "2nd Paper - Ch 1: Real Numbers and Inequalities",
                "2nd Paper - Ch 2: Linear Programming",
                "2nd Paper - Ch 3: Complex Numbers",
                "2nd Paper - Ch 4: Polynomials and Polynomial Equations",
                "2nd Paper - Ch 5: Binomial Expansion",
                "2nd Paper - Ch 6: Conics",
                "2nd Paper - Ch 7: Inverse Trigonometric Functions and Equations",
                "2nd Paper - Ch 8: Statics",
                "2nd Paper - Ch 9: Motion of Particles in a Plane",
                "2nd Paper - Ch 10: Measures of Dispersion and Probability"
            )
        ),
        HscSubjectSpec(
            name = "ICT",
            colorHex = 0xFF0277BDL,
            aliases = listOf(
                "Information and Communication Technology",
                "Information & Communication Technology"
            ),
            chapters = listOf(
                "Ch 1: ICT: World and Bangladesh Perspective",
                "Ch 2: Communication Systems and Networking",
                "Ch 3: Number Systems and Digital Devices",
                "Ch 4: Introduction to Web Design and HTML",
                "Ch 5: Programming Language",
                "Ch 6: Database Management System"
            )
        ),
        HscSubjectSpec(
            name = "Bangla 1st Paper",
            colorHex = 0xFFC62828L,
            chapters = listOf(
                "Gadya 1: অপরিচিতা (Aparichita)",
                "Gadya 2: বিলাসী (Bilashi)",
                "Gadya 3: আমার পথ (Amar Path)",
                "Gadya 4: মানব-কল্যাণ (Manab-Kallyan)",
                "Gadya 5: মাসি-পিসি (Mashi-Pishi)",
                "Gadya 6: বায়ান্নর দিনগুলো (Bayannor Dingulo)",
                "Gadya 7: রেইনকোট (Raincoat)",
                "Gadya 8: নেকলেস (Necklace)",
                "Gadya 9: আহ্বান (Ahban)",
                "Gadya 10: জীবন ও বৃক্ষ (Jibon O Brikkho)",
                "Gadya 11: মহাজাগতিক কিউরেটর (Mohajagotik Curator)",
                "Gadya 12: চাষার দুক্ষু (Chashar Dukkhu)",
                "Padya 1: সোনার তরী (Sonar Tori)",
                "Padya 2: বিদ্রোহী (Bidrohi)",
                "Padya 3: প্রতিদান (Protidan)",
                "Padya 4: তাহারেই পড়ে মনে (Taharei Pore Mone)",
                "Padya 5: পদ্মা (Padma)",
                "Padya 6: আঠারো বছর বয়স (Atharo Bochor Boyosh)",
                "Padya 7: ফেব্রুয়ারি ১৯৬৯ (February 1969)",
                "Padya 8: আমি কিংবদন্তির কথা বলছি (Ami Kingbodontir Kotha Bolchi)",
                "Padya 9: বিভীষণের প্রতি মেঘনাদ (Bibhishoner Proti Meghnad)",
                "Padya 10: ঐকতান (Oikotan)",
                "Padya 11: সাম্যবাদী (Samyabadi)",
                "Padya 12: নূরলদীনের কথা মনে পড়ে যায় (Nuruldiner Kotha)",
                "Sahapatha 1: লালসালু (Lalsalu - Novel)",
                "Sahapatha 2: সিরাজউদ্দৌলা (Sirajuddaula - Drama)"
            )
        ),
        HscSubjectSpec(
            name = "Bangla 2nd Paper",
            colorHex = 0xFFAD1457L,
            chapters = listOf(
                "Ch 1: বাংলা উচ্চারণের নিয়ম (Pronunciation Rules)",
                "Ch 2: বাংলা বানানের নিয়ম (Spelling Rules)",
                "Ch 3: বাংলা ভাষার ব্যাকরণিক শব্দশ্রেণি (Parts of Speech)",
                "Ch 4: বাংলা শব্দ গঠন: উপসর্গ, প্রত্যয় ও সমাস (Word Formation)",
                "Ch 5: বাক্যতত্ত্ব (Syntax & Sentence Transformation)",
                "Ch 6: বাংলা ভাষার অপপ্রয়োগ ও শুদ্ধ প্রয়োগ (Correction)",
                "Nirmiti 1: পারিভাষিক শব্দ ও অনুবাদ (Terminology & Translation)",
                "Nirmiti 2: দিনলিপি, অভিজ্ঞতা বর্ণন ও ভাষণ (Diary & Speech)",
                "Nirmiti 3: বৈদ্যুতিন চিঠি, ক্ষুদেবার্তা ও আবেদনপত্র (Email & Application)",
                "Nirmiti 4: প্রতিবেদন ও সংবাদ প্রতিবেদন (Report Writing)",
                "Nirmiti 5: ভাব-সম্প্রসারণ ও সারাংশ/সারমর্ম (Amplification & Summary)",
                "Nirmiti 6: সংলাপ ও খুদে গল্প রচনা (Dialogue & Short Story)",
                "Nirmiti 7: প্রবন্ধ রচনা (Essay / Composition)"
            )
        ),
        HscSubjectSpec(
            name = "English 1st Paper",
            colorHex = 0xFFD84315L,
            chapters = listOf(
                "Unit 1: People or Institutions Making History",
                "Unit 2: Dreams",
                "Unit 3: Lifestyle",
                "Unit 4: Adolescence",
                "Unit 5: Youthful Achievers",
                "Unit 6: Relationships",
                "Unit 7: Human Rights",
                "Unit 8: Peace and Conflict",
                "Unit 9: Environment and Nature",
                "Unit 10: Art and Music",
                "Unit 11: Tours and Travels",
                "Unit 12: Education and Life"
            )
        ),
        HscSubjectSpec(
            name = "English 2nd Paper",
            colorHex = 0xFFEF6C00L,
            chapters = listOf(
                "Grammar 1: Articles & Prepositions",
                "Grammar 2: Special Uses of Words & Phrases",
                "Grammar 3: Completing Sentences",
                "Grammar 4: Right Form of Verbs",
                "Grammar 5: Narrative Style (Direct & Indirect Speech)",
                "Grammar 6: Use of Modifiers",
                "Grammar 7: Sentence Connectors",
                "Grammar 8: Synonym and Antonym",
                "Grammar 9: Pronoun Reference & Punctuation",
                "Composition 1: Formal Letter & Email Writing",
                "Composition 2: Report Writing",
                "Composition 3: Paragraph Writing",
                "Composition 4: Short Composition / Essay"
            )
        )
    )

    fun HscSubjectSpec.matchesSubjectName(existingName: String): Boolean {
        val normalized = existingName.trim()
        if (normalized.equals(name, ignoreCase = true)) return true
        return aliases.any { it.equals(normalized, ignoreCase = true) }
    }
}
