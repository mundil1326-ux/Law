package com.example.data

import com.example.model.LocalizedText
import com.example.model.ReadingPassage
import com.example.model.ReadingQuestion

object ReadingData {
    val passages: List<ReadingPassage> = listOf(
        ReadingPassage(
            id = "read_a2",
            level = "A2",
            title = "A Patrol Officer's Morning Shift",
            subtitle = LocalizedText(
                "Everyday duties and community trust",
                "Ежедневные задачи и доверие общества",
                "Kundalik vazifalar va jamoatchilik ishonchi"
            ),
            paragraphs = listOf(
                "Every morning at the station, a patrol sergeant checks the team's equipment. Each officer carries a two-way radio, a flashlight, a notebook, and a body camera. Before walking their beat, officers review local safety notices and traffic updates.",
                "During the patrol, officers greet shopkeepers, talk with citizens, and watch busy intersections. When a lost tourist asks for directions, a polite officer gives clear help. Friendly contact builds public trust and helps prevent street theft.",
                "If dispatch sends an emergency call, the patrol car moves quickly to the scene. First, officers make sure the victim is safe and call medical aid if needed. Next, they speak with any witness and write a factual report."
            ),
            questions = listOf(
                ReadingQuestion(
                    id = "r1_q1",
                    prompt = "What does the sergeant check before the patrol begins?",
                    options = listOf("Court verdicts", "The team's equipment", "Bank accounts", "Border visas"),
                    correctIndex = 1,
                    explanation = LocalizedText(
                        "The text states the sergeant checks the team's equipment every morning.",
                        "В тексте указано, что сержант проверяет снаряжение команды.",
                        "Matnda serjant jamoaning jihozlarini tekshirishi aytilgan."
                    )
                ),
                ReadingQuestion(
                    id = "r1_q2",
                    prompt = "True or False: Officers avoid talking to shopkeepers so they stay hidden.",
                    options = listOf("True", "False", "Not Given"),
                    correctIndex = 1,
                    explanation = LocalizedText(
                        "False. Officers greet shopkeepers and talk with citizens to build trust.",
                        "Неверно. Офицеры общаются с гражданами для укрепления доверия.",
                        "Noto'g'ri. Ofitserlar ishonchni mustahkamlash uchun fuqarolar bilan suhbatlashadilar."
                    )
                ),
                ReadingQuestion(
                    id = "r1_q3",
                    prompt = "What is the officers' first priority when arriving at an emergency scene?",
                    options = listOf("Writing a long report", "Checking if the victim is safe", "Giving a fine", "Searching every car"),
                    correctIndex = 1,
                    explanation = LocalizedText(
                        "First, officers make sure the victim is safe and call medical help if required.",
                        "Сначала офицеры убеждаются в безопасности потерпевшего.",
                        "Birinchi navbatda ofitserlar jabrlanuvchining xavfsizligini tekshiradilar."
                    )
                ),
                ReadingQuestion(
                    id = "r1_q4",
                    prompt = "True, False, or Not Given: The patrol unit uses electric patrol bicycles.",
                    options = listOf("True", "False", "Not Given"),
                    correctIndex = 2,
                    explanation = LocalizedText(
                        "Not Given. The passage mentions walking a beat and using a patrol car, not bicycles.",
                        "Нет информации. В тексте упоминаются пеший патруль и патрульная машина, но не велосипеды.",
                        "Berilmagan. Matnda piyoda patrul va patrul avtomobili haqida yozilgan, velosiped emas."
                    )
                ),
                ReadingQuestion(
                    id = "r1_q5",
                    prompt = "Why do officers keep a friendly attitude toward the community?",
                    options = listOf("It builds public trust and prevents crime", "It shortens their shift", "It replaces traffic rules", "It avoids using radios"),
                    correctIndex = 0,
                    explanation = LocalizedText(
                        "Friendly contact builds public trust and helps prevent street theft.",
                        "Доброжелательное общение укрепляет доверие и помогает профилактике.",
                        "Do'stona munosabat jamoatchilik ishonchini oshiradi va jinoyatlarning oldini oladi."
                    )
                )
            )
        ),
        ReadingPassage(
            id = "read_b1",
            level = "B1",
            title = "Cooperation Across Law Enforcement Bodies",
            subtitle = LocalizedText(
                "How different agencies work together under the law",
                "Взаимодействие различных ведомств по закону",
                "Turli organlarning qonun doirasidagi hamkorligi"
            ),
            paragraphs = listOf(
                "Modern public safety depends on clear teamwork among specialized agencies. No single body can handle every challenge alone. While patrol officers maintain daily public order on city streets, criminal investigators gather forensic evidence and interview witnesses.",
                "At the national frontier, border guards inspect travel documents while customs officers scan commercial cargo to detect smuggling. When a complex financial case arises, economic crime specialists audit records and cooperate with the Prosecutor's Office.",
                "Meanwhile, courts and defense lawyers ensure that every step follows legal rules. Judges review requests for search warrants, and defense counsel protects a suspect's right to a fair trial. This balance keeps law enforcement accountable and effective."
            ),
            questions = listOf(
                ReadingQuestion(
                    id = "r2_q1",
                    prompt = "Why must law enforcement agencies cooperate?",
                    options = listOf("Because one agency cannot handle every specialized task alone", "Because laws forbid patrol cars", "Because courts manage traffic stops", "Because customs patrols city parks"),
                    correctIndex = 0,
                    explanation = LocalizedText(
                        "The passage explains that no single body can handle every challenge alone.",
                        "В тексте говорится, что ни один орган не может справиться со всеми задачами в одиночку.",
                        "Matnda hech bir organ barcha vazifalarni yolg'iz bajara olmasligi tushuntirilgan."
                    )
                ),
                ReadingQuestion(
                    id = "r2_q2",
                    prompt = "Which two groups work closely at national border checkpoints?",
                    options = listOf("Traffic police and judges", "Border guards and customs officers", "K-9 handlers and school teachers", "Defense lawyers and shopkeepers"),
                    correctIndex = 1,
                    explanation = LocalizedText(
                        "Border guards check travel documents while customs officers scan cargo.",
                        "Пограничники проверяют документы, а таможенники досматривают грузы.",
                        "Chegarachilar hujjatlarni tekshiradi, bojxonachilar esa yuklarni skanerlaydi."
                    )
                ),
                ReadingQuestion(
                    id = "r2_q3",
                    prompt = "True or False: Search warrants are approved by courts.",
                    options = listOf("True", "False", "Not Given"),
                    correctIndex = 0,
                    explanation = LocalizedText(
                        "True. Judges review requests for search warrants.",
                        "Верно. Судьи рассматривают запросы на выдачу ордеров на обыск.",
                        "To'g'ri. Sudyalar tintuv orderlari bo'yicha so'rovlarni ko'rib chiqadilar."
                    )
                ),
                ReadingQuestion(
                    id = "r2_q4",
                    prompt = "What role does defense counsel play in the justice process?",
                    options = listOf("Issuing traffic fines", "Protecting a suspect's right to a fair trial", "Scanning luggage", "Leading patrol shifts"),
                    correctIndex = 1,
                    explanation = LocalizedText(
                        "Defense counsel protects a suspect's right to a fair trial.",
                        "Адвокат защищает право подозреваемого на справедливый суд.",
                        "Himoyachi gumonlanuvchining adolatli sud huquqini himoya qiladi."
                    )
                ),
                ReadingQuestion(
                    id = "r2_q5",
                    prompt = "True, False, or Not Given: All agencies use identical uniforms.",
                    options = listOf("True", "False", "Not Given"),
                    correctIndex = 2,
                    explanation = LocalizedText(
                        "Not Given. Uniform design is not discussed in this passage.",
                        "Нет информации. Вопрос о форме одежды в тексте не упоминается.",
                        "Berilmagan. Matnda xizmat kiyimlari haqida ma'lumot yo'q."
                    )
                )
            )
        ),
        ReadingPassage(
            id = "read_b1_plus",
            level = "B1+",
            title = "Digital Policing & Transparent Accountability",
            subtitle = LocalizedText(
                "Technology and ethics in modern law enforcement",
                "Технологии и этика в современной полиции",
                "Zamonaviy huquq-tartibotda texnologiya va etika"
            ),
            paragraphs = listOf(
                "Digital tools have transformed how cadets and officers train and serve. Body cameras record traffic stops and street encounters, creating an objective record that protects both citizens and honest officers from false claims.",
                "In forensic laboratories, specialists examine digital traces alongside traditional fingerprints. Modern radio dispatch systems help teams coordinate rapidly when an emergency occurs across multiple districts.",
                "However, technology is only as reliable as the ethics behind it. Officers must treat confidential data carefully, respect citizens' privacy, and communicate calmly in plain language. Professional English helps cadets cooperate in international training and assist foreign visitors."
            ),
            questions = listOf(
                ReadingQuestion(
                    id = "r3_q1",
                    prompt = "How do body cameras benefit both citizens and officers?",
                    options = listOf("They replace written laws", "They create an objective record of interactions", "They unlock patrol cars", "They translate languages automatically"),
                    correctIndex = 1,
                    explanation = LocalizedText(
                        "Body cameras provide an objective record that protects both sides from false claims.",
                        "Нательные камеры создают объективную запись, защищающую обе стороны.",
                        "Bodi-kameralar ikkala tomonni ham asossiz da'volardan himoya qiluvchi xolis yozuv beradi."
                    )
                ),
                ReadingQuestion(
                    id = "r3_q2",
                    prompt = "True or False: Digital tools make professional ethics unnecessary.",
                    options = listOf("True", "False", "Not Given"),
                    correctIndex = 1,
                    explanation = LocalizedText(
                        "False. Technology is only as reliable as the ethics behind it.",
                        "Неверно. Технологии надёжны лишь настолько, насколько высока этика сотрудников.",
                        "Noto'g'ri. Texnologiya uning ortidagi xizmat etikasiga tayanadi."
                    )
                ),
                ReadingQuestion(
                    id = "r3_q3",
                    prompt = "Why is professional English useful for cadets according to the text?",
                    options = listOf("For international training and assisting foreign visitors", "For writing traffic laws", "For repairing radio batteries", "For issuing visas"),
                    correctIndex = 0,
                    explanation = LocalizedText(
                        "English helps cadets in international training and when assisting foreign visitors.",
                        "Английский помогает в международной подготовке и при общении с иностранными гостями.",
                        "Ingliz tili xalqaro mashg'ulotlarda va xorijiy mehmonlarga yordam berishda kerak."
                    )
                ),
                ReadingQuestion(
                    id = "r3_q4",
                    prompt = "What should officers do with confidential data?",
                    options = listOf("Post it online", "Treat it carefully and respect privacy", "Share it with witnesses", "Delete it immediately"),
                    correctIndex = 1,
                    explanation = LocalizedText(
                        "Officers must handle confidential data carefully and respect privacy.",
                        "Офицеры обязаны бережно обращаться с конфиденциальными данными.",
                        "Ofitserlar maxfiy ma'lumotlarga ehtiyotkorona munosabatda bo'lishlari kerak."
                    )
                ),
                ReadingQuestion(
                    id = "r3_q5",
                    prompt = "True, False, or Not Given: Every patrol car has a built-in fingerprint printer.",
                    options = listOf("True", "False", "Not Given"),
                    correctIndex = 2,
                    explanation = LocalizedText(
                        "Not Given. Fingerprints are mentioned in forensic labs, not printers inside patrol cars.",
                        "Нет информации. В тексте говорится о лабораториях, а не о принтерах в машинах.",
                        "Berilmagan. Matnda laboratoriyalar tilga olingan, patrul mashinasidagi printer emas."
                    )
                )
            )
        )
    )
}
