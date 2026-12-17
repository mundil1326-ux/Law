package com.example.data

import com.example.model.DialogueNode
import com.example.model.DialogueOption
import com.example.model.DialogueScenario
import com.example.model.LocalizedText
import com.example.model.PhraseItem

object DialoguesData {
    val scenarios: List<DialogueScenario> = listOf(
        DialogueScenario(
            id = "dlg_traffic",
            title = LocalizedText("Traffic Stop", "Остановка автомобиля", "Avtomobilni to'xtatish"),
            contextNote = LocalizedText(
                "A driver ran a red light near Central Avenue. Approach calmly and check documents.",
                "Водитель проехал на красный свет. Подойдите спокойно и проверьте документы.",
                "Haydovchi qizil chiroqdan o'tdi. Xotirjam yaqinlashing va hujjatlarni tekshiring."
            ),
            difficulty = "A2",
            startNodeId = "n1",
            nodes = mapOf(
                "n1" to DialogueNode(
                    id = "n1",
                    speakerName = LocalizedText("Citizen (Driver)", "Гражданин (Водитель)", "Fuqaro (Haydovchi)"),
                    isOfficerPrompt = true,
                    lineEn = "Good afternoon, officer. Why did you stop me?",
                    lineTranslation = LocalizedText(
                        "Добрый день, офицер. Почему вы меня остановили?",
                        "Добрый день, офицер. Почему вы меня остановили?",
                        "Xayrli kun, ofitser. Nega meni to'xtatdingiz?"
                    ),
                    options = listOf(
                        DialogueOption(
                            "o1",
                            "Good afternoon, sir. I am Officer Alimov. You crossed the intersection on a red light. May I see your driver's license and registration, please?",
                            LocalizedText("Polite & Professional", "Вежливо и профессионально", "Xushmuomala va professional"),
                            10, 10, 10,
                            LocalizedText(
                                "Excellent! You greeted politely, identified yourself, stated the reason clearly, and asked for documents.",
                                "Отлично! Вы вежливо представились, чётко назвали причину и запросили документы.",
                                "A'lo! Siz xushmuomala salomlashdingiz, sababni aniq aytdingiz va hujjatlarni so'radingiz."
                            ),
                            "n2"
                        ),
                        DialogueOption(
                            "o2",
                            "Give me your documents now! You drove badly.",
                            LocalizedText("Too Blunt / Firm", "Слишком резко", "Juda qo'pol"),
                            5, 2, 5,
                            LocalizedText(
                                "Too abrupt. Always introduce yourself and explain the reason respectfully.",
                                "Слишком резко. Обязательно представьтесь и уважительно объясните причину.",
                                "Juda keskin. O'zingizni tanishtirib, sababini hurmat bilan tushuntiring."
                            ),
                            "n2"
                        ),
                        DialogueOption(
                            "o3",
                            "I don't know, just step out and pay me a fine right here.",
                            LocalizedText("Inappropriate", "Некорректно", "Noto'g'ri"),
                            0, 1, 0,
                            LocalizedText(
                                "Never ask for cash fines directly or act without explaining the legal reason.",
                                "Никогда не требуйте оплату на месте без объяснения и протокола.",
                                "Hech qachon joyida naqd jarima talab qilmang va sababni tushuntiring."
                            ),
                            "n2"
                        )
                    )
                ),
                "n2" to DialogueNode(
                    id = "n2",
                    speakerName = LocalizedText("Citizen (Driver)", "Гражданин (Водитель)", "Fuqaro (Haydovchi)"),
                    isOfficerPrompt = true,
                    lineEn = "Oh, I'm sorry, I didn't notice the signal. Here are my documents. Will I get a fine?",
                    lineTranslation = LocalizedText(
                        "Извините, я не заметил сигнал. Вот документы. Будет штраф?",
                        "Извините, я не заметил сигнал. Вот документы. Будет штраф?",
                        "Uzr, chiroqni sezmay qolibman. Mana hujjatlarim. Jarima bo'ladimi?"
                    ),
                    options = listOf(
                        DialogueOption(
                            "o4",
                            "Thank you. Please remain seated in your vehicle while I verify your documents and prepare an official notice. Drive safely.",
                            LocalizedText("Polite & Accurate", "Вежливо и точно", "Xushmuomala va aniq"),
                            10, 10, 10,
                            LocalizedText(
                                "Great procedural communication! Clear instructions and respectful closing.",
                                "Прекрасная формулировка! Чёткая инструкция и уважительное завершение.",
                                "Ajoyib rasmiy muloqot! Aniq ko'rsatma va hurmatli yakun."
                            ),
                            null
                        ),
                        DialogueOption(
                            "o5",
                            "Wait here. Don't move until I come back.",
                            LocalizedText("Firm, lacks warmth", "Строго, сухо", "Qat'iy, ammo quruq"),
                            7, 5, 8,
                            LocalizedText(
                                "Clear, though adding 'please' and explaining what you are verifying sounds more professional.",
                                "Понятно, но добавление «пожалуйста» и пояснения улучшит тон.",
                                "Tushunarli, lekin «iltimos» so'zini qo'shish professionalroq eshitiladi."
                            ),
                            null
                        ),
                        DialogueOption(
                            "o6",
                            "Forget it, just drive faster next time.",
                            LocalizedText("Inappropriate", "Недопустимо", "Mutlaqo noto'g'ri"),
                            0, 3, 0,
                            LocalizedText(
                                "Never encourage speeding or ignore a traffic safety violation.",
                                "Нельзя поощрять нарушение скоростного режима.",
                                "Tezlikni oshirishni maslahat berish qoidaga zid."
                            ),
                            null
                        )
                    )
                )
            )
        ),
        DialogueScenario(
            id = "dlg_theft",
            title = LocalizedText("Reporting a Theft", "Заявление о краже", "O'g'irlik haqida xabar"),
            contextNote = LocalizedText(
                "A tourist approaches your patrol post saying their backpack was stolen at the market.",
                "Турист подходит к посту и сообщает о краже рюкзака на рынке.",
                "Sayyoh patrul postiga kelib, bozorda ryukzagi o'g'irlanganini aytmoqda."
            ),
            difficulty = "A2",
            startNodeId = "n1",
            nodes = mapOf(
                "n1" to DialogueNode(
                    id = "n1",
                    speakerName = LocalizedText("Tourist (Victim)", "Турист (Потерпевший)", "Sayyoh (Jabrlanuvchi)"),
                    isOfficerPrompt = true,
                    lineEn = "Excuse me! Someone just stole my backpack near the market gate!",
                    lineTranslation = LocalizedText(
                        "Извините! Кто-то только что украл мой рюкзак у входа на рынок!",
                        "Извините! Кто-то только что украл мой рюкзак у входа на рынок!",
                        "Kechirasiz! Hozirgina bozor darvozasi oldida ryukzagimni o'g'irlab ketishdi!"
                    ),
                    options = listOf(
                        DialogueOption(
                            "o1",
                            "Please calm down, you are safe now. Are you injured? Can you tell me what the backpack looks like and when it happened?",
                            LocalizedText("Empathetic & Structured", "Заботливо и чётко", "Mehribon va tizimli"),
                            10, 10, 10,
                            LocalizedText(
                                "First checking victim safety and then gathering key descriptive facts is ideal.",
                                "Проверка состояния потерпевшего и сбор примет — идеальная последовательность.",
                                "Avval jabrlanuvchi holatini so'rab, so'ngra tavsifni aniqlash eng to'g'ri yo'l."
                            ),
                            "n2"
                        ),
                        DialogueOption(
                            "o2",
                            "Why didn't you watch your bag carefully?",
                            LocalizedText("Blaming Victim", "Обвинение потерпевшего", "Jabrlanuvchini ayblash"),
                            2, 1, 3,
                            LocalizedText(
                                "Never blame a victim. Focus on reassurance and collecting evidence.",
                                "Никогда не обвиняйте потерпевшего. Сосредоточьтесь на помощи.",
                                "Hech qachon jabrlanuvchini ayblamang, yordam berishga e'tibor qarating."
                            ),
                            "n2"
                        ),
                        DialogueOption(
                            "o3",
                            "Write a report yourself and come tomorrow.",
                            LocalizedText("Dismissive", "Уклончиво", "E'tiborsiz"),
                            1, 2, 1,
                            LocalizedText(
                                "Immediate response matters in theft cases to check CCTV and nearby exits.",
                                "При краже важна быстрая реакция для проверки камер и выходов.",
                                "O'g'irlikda tezkor choralar va kameralarni tekshirish juda muhim."
                            ),
                            "n2"
                        )
                    )
                ),
                "n2" to DialogueNode(
                    id = "n2",
                    speakerName = LocalizedText("Tourist (Victim)", "Турист (Потерпевший)", "Sayyoh (Jabrlanuvchi)"),
                    isOfficerPrompt = true,
                    lineEn = "No, I'm not hurt. It's a dark blue backpack with my passport inside, stolen five minutes ago.",
                    lineTranslation = LocalizedText(
                        "Нет, я не ранен. Тёмно-синий рюкзак с паспортом, украли 5 минут назад.",
                        "Нет, я не ранен. Тёмно-синий рюкзак с паспортом, украли 5 минут назад.",
                        "Yo'q, jarohatlanmadim. Ichida pasportim bor to'q ko'k ryukzak, 5 daqiqa oldin yo'qoldi."
                    ),
                    options = listOf(
                        DialogueOption(
                            "o4",
                            "Thank you. I am alerting nearby patrol units and checking the security camera near the gate. Please stay with me to file an official statement.",
                            LocalizedText("Professional Action", "Профессиональные действия", "Professional harakat"),
                            10, 10, 10,
                            LocalizedText(
                                "Perfect! You coordinate with patrol units, check CCTV, and guide the victim through reporting.",
                                "Отлично! Вы оповестили патрули, проверили камеры и оформили заявление.",
                                "A'lo! Patrul guruhlarini ogohlantirib, kamera va ariza rasmiylashtirishni boshladingiz."
                            ),
                            null
                        ),
                        DialogueOption(
                            "o5",
                            "Okay, wait by the bench.",
                            LocalizedText("Too Brief", "Слишком кратко", "Juda qisqa"),
                            6, 6, 5,
                            LocalizedText(
                                "Explain the steps you are taking so the tourist feels supported.",
                                "Объясните ваши шаги, чтобы турист чувствовал поддержку.",
                                "Sayyoh xotirjam bo'lishi uchun ko'rayotgan choralaringizni tushuntiring."
                            ),
                            null
                        ),
                        DialogueOption(
                            "o6",
                            "Passports are hard to find, maybe buy a new bag.",
                            LocalizedText("Inappropriate", "Неуместно", "Noto'g'ri"),
                            0, 1, 0,
                            LocalizedText(
                                "Never make jokes or dismiss lost identity documents.",
                                "Неуместные шутки при потере документов недопустимы.",
                                "Hujjat yo'qolganda hazil qilish mutlaqo noto'g'ri."
                            ),
                            null
                        )
                    )
                )
            )
        ),
        DialogueScenario(
            id = "dlg_patrol",
            title = LocalizedText("Patrol Encounter", "Патрульная встреча", "Patrul tekshiruvi"),
            contextNote = LocalizedText(
                "Late evening patrol near a closed office building. Someone is standing near a side gate.",
                "Вечерний патруль у закрытого офиса. У боковых ворот стоит человек.",
                "Kechki patrul yopiq bino yonida. Yon darvoza oldida bir shaxs turibdi."
            ),
            difficulty = "B1",
            startNodeId = "n1",
            nodes = mapOf(
                "n1" to DialogueNode(
                    id = "n1",
                    speakerName = LocalizedText("Citizen", "Гражданин", "Fuqaro"),
                    isOfficerPrompt = true,
                    lineEn = "Oh, hi officer. I'm just waiting for my friend who works inside.",
                    lineTranslation = LocalizedText(
                        "Здравствуйте, офицер. Я просто жду друга, он работает внутри.",
                        "Здравствуйте, офицер. Я просто жду друга, он работает внутри.",
                        "Salom, ofitser. Men ichkarida ishlaydigan do'stimni kutyapman."
                    ),
                    options = listOf(
                        DialogueOption(
                            "o1",
                            "Good evening. This area is closed after hours. Could you please show me your ID and step into the lighted area by the main entrance?",
                            LocalizedText("Calm & Safe", "Спокойно и безопасно", "Xotirjam va xavfsiz"),
                            10, 9, 10,
                            LocalizedText(
                                "Excellent safety awareness: polite greeting, clear explanation, well-lit spot, ID check.",
                                "Отличный контроль безопасности: вежливость, светлое место, проверка документов.",
                                "Xavfsizlikni zo'r ta'minladingiz: xushmuomala, yorug' joy, hujjat tekshiruvi."
                            ),
                            "n2"
                        ),
                        DialogueOption(
                            "o2",
                            "Hands up! You are trespassing!",
                            LocalizedText("Overly Aggressive", "Чрезмерно резко", "Haddan tashqari keskin"),
                            3, 1, 3,
                            LocalizedText(
                                "Avoid escalating calmly standing citizens without clear threat indicators.",
                                "Не эскалируйте ситуацию без признаков угрозы.",
                                "Tahdid bo'lmagan holatda vaziyatni keskinlashtirmang."
                            ),
                            "n2"
                        ),
                        DialogueOption(
                            "o3",
                            "Okay, stay in the dark corner as long as you want.",
                            LocalizedText("Unsafe", "Небезопасно", "Xavfsiz emas"),
                            1, 7, 1,
                            LocalizedText(
                                "Always verify identity politely near restricted buildings after hours.",
                                "В нерабочее время у закрытых объектов важно вежливо проверить личность.",
                                "Ishdan tashqari vaqtda yopiq binolar yonida shaxsni tekshirish lozim."
                            ),
                            "n2"
                        )
                    )
                ),
                "n2" to DialogueNode(
                    id = "n2",
                    speakerName = LocalizedText("Citizen", "Гражданин", "Fuqaro"),
                    isOfficerPrompt = true,
                    lineEn = "Sure, here is my ID card. My friend is coming out in two minutes.",
                    lineTranslation = LocalizedText(
                        "Конечно, вот моё удостоверение. Друг выйдет через две минуты.",
                        "Конечно, вот моё удостоверение. Друг выйдет через две минуты.",
                        "Albatta, mana mening shaxsiy guvohnomam. Do'stim ikki daqiqada chiqadi."
                    ),
                    options = listOf(
                        DialogueOption(
                            "o4",
                            "Thank you for cooperating. Everything looks fine. Please wait near the main gate where it is well lit. Have a safe evening.",
                            LocalizedText("Professional Closure", "Профессиональное завершение", "Professional yakun"),
                            10, 10, 10,
                            LocalizedText(
                                "Respectful, clear, and maintains safety without unnecessary tension.",
                                "Уважительно, чётко и безопасно.",
                                "Hurmat bilan, aniq va xavfsiz yakun."
                            ),
                            null
                        ),
                        DialogueOption(
                            "o5",
                            "Fine, leave now.",
                            LocalizedText("Abrupt", "Резко", "Quruq"),
                            5, 4, 6,
                            LocalizedText(
                                "Thanking citizens for cooperation builds community goodwill.",
                                "Благодарность за сотрудничество укрепляет доверие граждан.",
                                "Hamkorlik uchun minnatdorchilik bildirish ishonchni oshiradi."
                            ),
                            null
                        ),
                        DialogueOption(
                            "o6",
                            "I'll keep your ID until tomorrow.",
                            LocalizedText("Unlawful / Wrong", "Неправомерно", "Noqonuniy"),
                            0, 1, 0,
                            LocalizedText(
                                "Never retain a citizen's valid ID card without legal grounds.",
                                "Нельзя изымать документы без законных оснований.",
                                "Qonuniy asossiz fuqaroning hujjatini olib qolish mumkin emas."
                            ),
                            null
                        )
                    )
                )
            )
        ),
        DialogueScenario(
            id = "dlg_directions",
            title = LocalizedText("Giving Directions to a Citizen", "Помощь с маршрутом", "Fuqaroga yo'l ko'rsatish"),
            contextNote = LocalizedText(
                "A visitor asks how to reach the nearest police station or train station.",
                "Гость города спрашивает дорогу к ближайшему отделу полиции или вокзалу.",
                "Mehmon eng yaqin ichki ishlar bo'limi yoki vokzalga qanday borishni so'ramoqda."
            ),
            difficulty = "A2",
            startNodeId = "n1",
            nodes = mapOf(
                "n1" to DialogueNode(
                    id = "n1",
                    speakerName = LocalizedText("Visitor", "Гость города", "Mehmon"),
                    isOfficerPrompt = true,
                    lineEn = "Hello officer! Could you tell me where the nearest police service desk is?",
                    lineTranslation = LocalizedText(
                        "Здравствуйте, офицер! Подскажите, где ближайший пункт полиции?",
                        "Здравствуйте, офицер! Подскажите, где ближайший пункт полиции?",
                        "Salom, ofitser! Eng yaqin ichki ishlar bo'limi qayerda ekanini ayta olasizmi?"
                    ),
                    options = listOf(
                        DialogueOption(
                            "o1",
                            "Of course! Go straight along this street for two blocks, then turn left at the traffic light. The station is on your right. Is everything alright?",
                            LocalizedText("Helpful & Caring", "Вежливо и заботливо", "Yordamga tayyor"),
                            10, 10, 10,
                            LocalizedText(
                                "Clear step-by-step directions plus checking if they need immediate help!",
                                "Чёткий маршрут и забота о том, не нужна ли срочная помощь!",
                                "Aniq yo'nalish va shoshilinch yordam kerak emasligini so'rash juda to'g'ri!"
                            ),
                            null
                        ),
                        DialogueOption(
                            "o2",
                            "Over there somewhere. Use your phone map.",
                            LocalizedText("Unhelpful", "Неинформативно", "Yordamsiz"),
                            3, 4, 2,
                            LocalizedText(
                                "Officers represent public service—clear, courteous directions matter.",
                                "Сотрудники представляют службу помощи гражданам — важны точные ориентиры.",
                                "Xodimlar xizmat ko'rsatish namunasi bo'lishi va aniq tushuntirishi kerak."
                            ),
                            null
                        ),
                        DialogueOption(
                            "o3",
                            "I'm busy on patrol, ask a taxi driver.",
                            LocalizedText("Rude", "Грубо", "Qo'pol"),
                            0, 1, 0,
                            LocalizedText(
                                "Assisting citizens politely is part of daily patrol duty.",
                                "Вежливая помощь гражданам — часть ежедневного патрулирования.",
                                "Fuqarolarga xushmuomala yordam berish patrul burchining bir qismidir."
                            ),
                            null
                        )
                    )
                )
            )
        ),
        DialogueScenario(
            id = "dlg_witness",
            title = LocalizedText("Witness Interview", "Опрос свидетеля", "Guvoh bilan suhbat"),
            contextNote = LocalizedText(
                "A shop owner saw a minor hit-and-run collision outside her store.",
                "Владелица магазина видела лёгкое ДТП с уехавшим водителем.",
                "Do'kon egasi tashqarida sodir bo'lgan yo'l-transport hodisasini ko'rgan."
            ),
            difficulty = "B1",
            startNodeId = "n1",
            nodes = mapOf(
                "n1" to DialogueNode(
                    id = "n1",
                    speakerName = LocalizedText("Witness", "Свидетель", "Guvoh"),
                    isOfficerPrompt = true,
                    lineEn = "I saw a white sedan hit the parked car and drive away quickly!",
                    lineTranslation = LocalizedText(
                        "Я видела, как белый седан задел припаркованную машину и быстро уехал!",
                        "Я видела, как белый седан задел припаркованную машину и быстро уехал!",
                        "Oq sedan to'xtab turgan mashinani urib, tezda ketib qolganini ko'rdim!"
                    ),
                    options = listOf(
                        DialogueOption(
                            "o1",
                            "Thank you for coming forward. Did you see the license plate number, or which direction the white sedan turned? Also, does your shop have a security camera?",
                            LocalizedText("Focused Investigation", "Грамотный опрос", "Aniq surishtiruv"),
                            10, 10, 10,
                            LocalizedText(
                                "Open, non-leading questions targeting plate, direction, and CCTV evidence!",
                                "Отличные вопросы: номер авто, направление движения и запись камеры!",
                                "Avtomobil raqami, yo'nalish va kamera yozuvini so'rash eng to'g'ri yondashuv!"
                            ),
                            "n2"
                        ),
                        DialogueOption(
                            "o2",
                            "Are you sure it wasn't a red truck?",
                            LocalizedText("Confusing / Leading", "Сбивает свидетеля", "Chalg'ituvchi"),
                            3, 6, 2,
                            LocalizedText(
                                "Avoid contradicting or suggesting false details to a witness.",
                                "Не навязывайте свидетелю противоречащие детали.",
                                "Guvohni chalg'ituvchi savollar bermang."
                            ),
                            "n2"
                        ),
                        DialogueOption(
                            "o3",
                            "We don't care about minor scratches.",
                            LocalizedText("Negligent", "Халатно", "Mas'uliyatsiz"),
                            0, 1, 0,
                            LocalizedText(
                                "Leaving the scene of an accident is a serious traffic offence.",
                                "Оставление места ДТП — серьёзное правонарушение.",
                                "Hodisa joyini tark etish jiddiy yo'l harakati huquqbuzarligidir."
                            ),
                            "n2"
                        )
                    )
                ),
                "n2" to DialogueNode(
                    id = "n2",
                    speakerName = LocalizedText("Witness", "Свидетель", "Guvoh"),
                    isOfficerPrompt = true,
                    lineEn = "It turned north toward Navoi Street, and yes, our outside camera covers the sidewalk!",
                    lineTranslation = LocalizedText(
                        "Он повернул на север к улице Навои, и да, наша уличная камера снимает тротуар!",
                        "Он повернул на север к улице Навои, и да, наша уличная камера снимает тротуар!",
                        "U shimolga, Navoiy ko'chasi tomonga burildi va ha, tashqi kameramiz yo'lakni oladi!"
                    ),
                    options = listOf(
                        DialogueOption(
                            "o4",
                            "That is very helpful. May we review and preserve that video clip, and could you please sign a brief witness statement?",
                            LocalizedText("Proper Procedure", "Правильная процедура", "To'g'ri protsedura"),
                            10, 10, 10,
                            LocalizedText(
                                "Spot on! Preserving CCTV footage and taking a signed statement secures the evidence.",
                                "Точно! Сохранение видеозаписи и подпись показаний закрепляют доказательства.",
                                "Zo'r! Kamera yozuvini saqlab qolish va guvoh ko'rsatmasini rasmiylashtirish muhim."
                            ),
                            null
                        ),
                        DialogueOption(
                            "o5",
                            "Send the video to my personal phone.",
                            LocalizedText("Improper Handling", "Нарушение протокола", "Protokolga zid"),
                            2, 5, 2,
                            LocalizedText(
                                "Evidence should be collected through official channels, not personal phones.",
                                "Улики должны изыматься официально, а не на личный телефон.",
                                "Dalillar shaxsiy telefonga emas, rasmiy tartibda olinishi kerak."
                            ),
                            null
                        ),
                        DialogueOption(
                            "o6",
                            "Okay, bye.",
                            LocalizedText("Incomplete", "Незавершённо", "Tugallanmagan"),
                            4, 5, 2,
                            LocalizedText(
                                "Don't forget to obtain the witness's contact details and statement.",
                                "Не забудьте зафиксировать контакты и показания свидетеля.",
                                "Guvohning aloqa ma'lumotlari va ko'rsatmasini olishni unutmang."
                            ),
                            null
                        )
                    )
                )
            )
        ),
        DialogueScenario(
            id = "dlg_radio",
            title = LocalizedText("Radio Communication", "Радиообмен с дежурным", "Radio aloqa"),
            contextNote = LocalizedText(
                "Report a found unattended bag at the central metro entrance using clear plain-English radio protocol.",
                "Доложите по рации о найденной бесхозной сумке у входа в метро чётким языком.",
                "Metro kirishida topilgan qarovsiz sumka haqida ratsiya orqali aniq xabar bering."
            ),
            difficulty = "B1+",
            startNodeId = "n1",
            nodes = mapOf(
                "n1" to DialogueNode(
                    id = "n1",
                    speakerName = LocalizedText("Dispatch Control", "Дежурная часть", "Dispetcherlik markazi"),
                    isOfficerPrompt = true,
                    lineEn = "Unit 14, this is Central Dispatch. Go ahead with your status report.",
                    lineTranslation = LocalizedText(
                        "Борт 14, на связи Центральный диспетчер. Передавайте доклад.",
                        "Борт 14, на связи Центральный диспетчер. Передавайте доклад.",
                        "14-guruh, Markaziy dispetcher aloqada. Vaziyat bo'yicha hisobot bering."
                    ),
                    options = listOf(
                        DialogueOption(
                            "o1",
                            "Dispatch, Unit 14. I am at Amir Temur Metro East Entrance. Unattended black bag located near ticket booth. Securing perimeter, requesting K-9 and supervisor. Over.",
                            LocalizedText("Clear & Concise", "Чётко и кратко", "Aniq va lo'nda"),
                            10, 10, 10,
                            LocalizedText(
                                "Textbook radio call: Callsign, exact location, issue, action taken, units requested, 'Over'.",
                                "Образцовый радиодоклад: позывной, место, ситуация, меры, запрос подкрепления.",
                                "Namunaviy radio xabar: chaqiruv kodi, aniq manzil, holat, ko'rilgan chora va so'ralgan guruh."
                            ),
                            null
                        ),
                        DialogueOption(
                            "o2",
                            "Hey, I found some weird bag near the metro, come check it out maybe.",
                            LocalizedText("Vague / Informal", "Нечётко / разговорно", "Noaniq"),
                            3, 4, 2,
                            LocalizedText(
                                "Radio traffic must be concise, objective, and give the exact entrance and units needed.",
                                "Радиообмен требует точности: точное место и какие службы нужны.",
                                "Radio aloqada aniq manzil va qaysi bo'linmalar kerakligi aytilishi shart."
                            ),
                            null
                        ),
                        DialogueOption(
                            "o3",
                            "I opened the bag to see what's inside!",
                            LocalizedText("Dangerous Protocol Error", "Опасная ошибка", "Xavfli xato"),
                            0, 2, 0,
                            LocalizedText(
                                "Never touch or open a suspicious unattended bag—secure the perimeter and call specialists.",
                                "Никогда не открывайте подозрительную бесхозную сумку — оцепите периметр.",
                                "Shubhali qarovsiz sumkani aslo ochmang — perimetrni o'rab, mutaxassislarni chaqiring."
                            ),
                            null
                        )
                    )
                )
            )
        )
    )

    val phraseBank: List<PhraseItem> = listOf(
        PhraseItem("Good morning, I am Officer [Name]. How may I help you?",
            "Доброе утро, я офицер [Имя]. Чем могу помочь?",
            "Xayrli tong, men ofitser [Ism]man. Sizga qanday yordam bera olaman?",
            LocalizedText("Greeting", "Приветствие", "Salomlashish")),
        PhraseItem("Please show me your identification / driver's license.",
            "Пожалуйста, предъявите ваше удостоверение / права.",
            "Iltimos, shaxsiy guvohnomangizni / haydovchilik guvohnomangizni ko'rsating.",
            LocalizedText("Documents", "Документы", "Hujjatlar")),
        PhraseItem("Please step out of the vehicle slowly.",
            "Пожалуйста, медленно выйдите из автомобиля.",
            "Iltimos, avtomobildan sekin tushing.",
            LocalizedText("Traffic Stop", "Остановка авто", "Yo'l harakati")),
        PhraseItem("You have the right to remain silent and to have a defense lawyer.",
            "Вы имеете право хранить молчание и пользоваться услугами адвоката.",
            "Siz sukut saqlash va advokat xizmatidan foydalanish huquqiga egasiz.",
            LocalizedText("Rights Caution", "Права гражданина", "Huquqlar")),
        PhraseItem("Are you injured? Do you need medical assistance?",
            "Вы ранены? Вам нужна медицинская помощь?",
            "Jarohatlanmadingizmi? Sizga tibbiy yordam kerakmi?",
            LocalizedText("Safety First", "Безопасность", "Xavfsizlik")),
        PhraseItem("Please remain calm and stay behind the safety line.",
            "Пожалуйста, сохраняйте спокойствие и оставайтесь за линией безопасности.",
            "Iltimos, xotirjam bo'ling va xavfsizlik chizig'idan orqada turing.",
            LocalizedText("Crowd Control", "Контроль порядка", "Tartibni saqlash")),
        PhraseItem("Could you describe what you saw in detail?",
            "Не могли бы вы подробно описать, что вы видели?",
            "Ko'rganlaringizni batafsil tasvirlab bera olasizmi?",
            LocalizedText("Witnesses", "Опрос свидетеля", "Guvoh bilan suhbat")),
        PhraseItem("Dispatch, requesting backup and medical unit at my location. Over.",
            "Дежурный, запрашиваю подкрепление и скорую на мою точку. Приём.",
            "Dispetcher, turgan joyimga qo'shimcha guruh va tez yordam so'rayman. Aloqa.",
            LocalizedText("Radio", "Радиосвязь", "Radio aloqa"))
    )
}
