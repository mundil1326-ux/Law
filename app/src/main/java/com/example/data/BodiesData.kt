package com.example.data

import com.example.model.BodyVocabItem
import com.example.model.LawBody
import com.example.model.LocalizedText
import com.example.model.PoliceService

object BodiesData {
    val bodies: List<LawBody> = listOf(
        LawBody(
            id = "mia",
            nameEn = "Ministry of Internal Affairs (MIA)",
            nameRu = "Министерство внутренних дел (МВД)",
            nameUz = "Ichki ishlar vazirligi (IIV)",
            shortCode = "MIA / IIV",
            category = "Public Order & Policing",
            descriptionEn = "The Ministry of Internal Affairs is the central body responsible for maintaining public order, preventing and investigating crimes, ensuring road traffic safety, and managing patrol and migration services across the country.",
            descriptionRu = "Министерство внутренних дел — центральный орган, отвечающий за охрану общественного порядка, профилактику и расследование преступлений, безопасность дорожного движения, патрульную и миграционную службы.",
            descriptionUz = "Ichki ishlar vazirligi jamoat tartibini saqlash, jinoyatlarning oldini olish va ularni tergov qilish, yo'l harakati xavfsizligini ta'minlash hamda patrul va migratsiya xizmatlarini boshqarish uchun mas'ul markaziy organdir.",
            mainFunction = LocalizedText(
                "Maintain public order, prevent offences, conduct criminal investigations, and ensure road safety.",
                "Охрана общественного порядка, профилактика правонарушений, расследование преступлений и безопасность дорог.",
                "Jamoat tartibini saqlash, huquqbuzarliklarning oldini olish, jinoyatlarni tergov qilish va yo'l xavfsizligi."
            ),
            servesWhom = LocalizedText(
                "Citizens, residents, motorists, and local communities nationwide.",
                "Граждане, жители, водители и местные сообщества по всей стране.",
                "Fuqarolar, aholi, haydovchilar va mamlakat bo'ylab mahalliy jamoalar."
            ),
            typicalTasks = listOf(
                LocalizedText("Patrolling streets and public venues", "Патрулирование улиц и общественных мест", "Ko'chalar va jamoat joylarini patrul qilish"),
                LocalizedText("Managing traffic control and road safety", "Контроль дорожного движения", "Yo'l harakatini nazorat qilish"),
                LocalizedText("Investigating theft, assault, and street crime", "Расследование краж и уличных преступлений", "O'g'irlik va ko'cha jinoyatlarini tergov qilish"),
                LocalizedText("Processing passports and residence registration", "Оформление документов и регистрации", "Pasport va ro'yxatdan o'tish ishlarini yuritish")
            ),
            keyVocab = listOf(
                BodyVocabItem("public order", "общественный порядок", "jamoat tartibi"),
                BodyVocabItem("crime prevention", "профилактика преступлений", "jinoyatchilikning oldini olish"),
                BodyVocabItem("traffic safety", "безопасность дорожного движения", "yo'l harakati xavfsizligi"),
                BodyVocabItem("migration service", "миграционная служба", "migratsiya xizmati")
            )
        ),
        LawBody(
            id = "prosecutor",
            nameEn = "Prosecutor's Office",
            nameRu = "Прокуратура",
            nameUz = "Prokuratura organlari",
            shortCode = "PROSECUTOR",
            category = "Supervision & Prosecution",
            descriptionEn = "The Prosecutor's Office supervises the exact and uniform observance of laws by state bodies and officials. Prosecutors also coordinate crime-fighting efforts and represent the public interest and state prosecution in court.",
            descriptionRu = "Прокуратура осуществляет надзор за точным и единообразным исполнением законов государственными органами, координирует борьбу с преступностью и поддерживает государственное обвинение в суде.",
            descriptionUz = "Prokuratura davlat organlari va mansabdor shaxslar tomonidan qonunlarning aniq va bir xilda ijro etilishi ustidan nazorat olib boradi, shuningdek sudda davlat ayblovini qo'llab-quvvatlaydi.",
            mainFunction = LocalizedText(
                "Supervise legal compliance across authorities and prosecute criminal cases in court.",
                "Надзор за соблюдением законов и поддержание государственного обвинения в суде.",
                "Qonunlar ijrosi ustidan nazorat olib borish va sudda davlat ayblovini yuritish."
            ),
            servesWhom = LocalizedText(
                "The rule of law, the state, and citizens seeking legal protection.",
                "Верховенство закона, государство и граждане, нуждающиеся в защите прав.",
                "Qonun ustuvorligi, davlat va huquqiy himoyaga muhtoj fuqarolar."
            ),
            typicalTasks = listOf(
                LocalizedText("Reviewing legality of police detentions", "Проверка законности задержаний", "Ushlab turishlarning qonuniyligini tekshirish"),
                LocalizedText("Presenting criminal charges in court", "Предъявление обвинения в суде", "Sudda ayblov xulosasini taqdim etish"),
                LocalizedText("Handling citizen complaints on law violations", "Рассмотрение жалоб граждан", "Fuqarolarning qonun buzilishi haqidagi arizalarini ko'rish")
            ),
            keyVocab = listOf(
                BodyVocabItem("supervision", "надзор", "nazorat"),
                BodyVocabItem("prosecution", "обвинение", "ayblov"),
                BodyVocabItem("observance of law", "соблюдение закона", "qonunga rioya qilish"),
                BodyVocabItem("indictment", "обвинительный акт", "ayblov xulosasi")
            )
        ),
        LawBody(
            id = "sss",
            nameEn = "State Security Service (SSS)",
            nameRu = "Служба государственной безопасности (СГБ)",
            nameUz = "Davlat xavfsizlik xizmati (DXX)",
            shortCode = "SSS / DXX",
            category = "National Security",
            descriptionEn = "The State Security Service protects the constitutional order, sovereignty, and territorial integrity of the Republic of Uzbekistan. It works to counter terrorism, extremism, espionage, and major threats to national security.",
            descriptionRu = "Служба государственной безопасности защищает конституционный строй, суверенитет и территориальную целостность Республики Узбекистан, противодействуя терроризму, экстремизму и угрозам нацбезопасности.",
            descriptionUz = "Davlat xavfsizlik xizmati O'zbekiston Respublikasining konstitutsiyaviy tuzumi, suvereniteti va hududiy yaxlitligini himoya qiladi, terrorizm va davlat xavfsizligiga tahdidlarga qarshi kurashadi.",
            mainFunction = LocalizedText(
                "Safeguard national security, sovereignty, and counter-terrorism.",
                "Защита национальной безопасности, суверенитета и борьба с терроризмом.",
                "Milliy xavfsizlik, suverenitetni himoya qilish va terrorizmga qarshi kurash."
            ),
            servesWhom = LocalizedText(
                "The state, critical infrastructure, and national security interests.",
                "Государство, критическая инфраструктура и национальная безопасность.",
                "Davlat, muhim infratuzilma va milliy xavfsizlik manfaatlari."
            ),
            typicalTasks = listOf(
                LocalizedText("Countering terrorism and cyber threats", "Противодействие терроризму и киберугрозам", "Terrorizm va kibertahdidlarga qarshi kurashish"),
                LocalizedText("Protecting state secrets and strategic sites", "Охрана гостайны и стратегических объектов", "Davlat sirlarini va strategik obyektlarni qo'riqlash"),
                LocalizedText("Conducting intelligence and counter-intelligence", "Разведка и контрразведка", "Razvedka va aksilrazvedka faoliyati")
            ),
            keyVocab = listOf(
                BodyVocabItem("sovereignty", "суверенитет", "suverenitet"),
                BodyVocabItem("counter-terrorism", "борьба с терроризмом", "terrorizmga qarshi kurash"),
                BodyVocabItem("classified", "секретный", "maxfiy"),
                BodyVocabItem("national security", "национальная безопасность", "milliy xavfsizlik")
            )
        ),
        LawBody(
            id = "national_guard",
            nameEn = "National Guard",
            nameRu = "Национальная гвардия",
            nameUz = "Milliy gvardiya",
            shortCode = "NG / MG",
            category = "Public Safety & Protection",
            descriptionEn = "The National Guard assists in maintaining public safety during large events, guards important state facilities and diplomatic missions, and supports emergency response and youth safety programs alongside local police.",
            descriptionRu = "Национальная гвардия обеспечивает порядок на массовых мероприятиях, охраняет важные государственные и дипломатические объекты, а также участвует в поддержании общественной безопасности.",
            descriptionUz = "Milliy gvardiya ommaviy tadbirlarda jamoat xavfsizligini ta'minlaydi, muhim davlat va diplomatik obyektlarni qo'riqlaydi hamda jamoat tartibini saqlashda ko'maklashadi.",
            mainFunction = LocalizedText(
                "Protect strategic facilities, support crowd safety, and assist public order operations.",
                "Охрана важных объектов, безопасность на массовых мероприятиях и поддержка порядка.",
                "Muhim obyektlarni qo'riqlash, ommaviy tadbirlarda xavfsizlik va tartibni ta'minlash."
            ),
            servesWhom = LocalizedText(
                "Public gatherings, state institutions, embassies, and urban districts.",
                "Участники мероприятий, госучреждения, посольства и жители городов.",
                "Ommaviy tadbir qatnashchilari, davlat muassasalari va elchixonalar."
            ),
            typicalTasks = listOf(
                LocalizedText("Securing stadiums, concerts, and national holidays", "Охрана стадионов и праздников", "Stadion va bayramlarda tartibni saqlash"),
                LocalizedText("Guarding government buildings and banks", "Охрана госучреждений и банков", "Davlat binolari va banklarni qo'riqlash"),
                LocalizedText("Assisting during emergencies and natural disasters", "Помощь при чрезвычайных ситуациях", "Favqulodda vaziyatlarda yordam ko'rsatish")
            ),
            keyVocab = listOf(
                BodyVocabItem("facility", "объект / учреждение", "obyekt / muassasa"),
                BodyVocabItem("crowd control", "контроль толпы", "olomonni boshqarish"),
                BodyVocabItem("diplomatic mission", "дипмиссия", "diplomatik vakolatxona"),
                BodyVocabItem("rapid response", "быстрое реагирование", "tezkor javob berish")
            )
        ),
        LawBody(
            id = "customs",
            nameEn = "State Customs Committee",
            nameRu = "Таможенный комитет",
            nameUz = "Bojxona qo'mitasi",
            shortCode = "CUSTOMS",
            category = "Border Trade & Cargo",
            descriptionEn = "The Customs Committee controls goods, vehicles, and luggage crossing the state border. Its officers inspect cargo, collect customs duties, and prevent smuggling of prohibited items, narcotics, and counterfeit goods.",
            descriptionRu = "Таможенный комитет контролирует перемещение товаров, транспорта и багажа через границу, взимает пошлины и пресекает контрабанду запрещённых предметов и наркотиков.",
            descriptionUz = "Bojxona qo'mitasi davlat chegarasi orqali o'tadigan tovarlar, transport va yuklarni nazorat qiladi, bojxona to'lovlarini undiradi hamda kontrabandaning oldini oladi.",
            mainFunction = LocalizedText(
                "Regulate cross-border cargo and prevent smuggling at checkpoints.",
                "Контроль грузов через границу и борьба с контрабандой.",
                "Chegara orqali yuklarni nazorat qilish va kontrabandaga qarshi kurash."
            ),
            servesWhom = LocalizedText(
                "Legitimate trade, travelers, and the national economic border.",
                "Законная торговля, путешественники и экономическая граница.",
                "Qonuniy savdo, sayohatchilar va iqtisodiy chegara xavfsizligi."
            ),
            typicalTasks = listOf(
                LocalizedText("Scanning luggage and commercial freight", "Сканирование багажа и грузов", "Yuk va bagajlarni skanerlash"),
                LocalizedText("Detecting contraband and undeclared currency", "Выявление контрабанды и валюты", "Kontrabanda va deklaratsiyasiz valyutani aniqlash"),
                LocalizedText("Verifying import and export declarations", "Проверка таможенных деклараций", "Bojxona deklaratsiyalarini tekshirish")
            ),
            keyVocab = listOf(
                BodyVocabItem("smuggling", "контрабанда", "kontrabanda"),
                BodyVocabItem("customs duty", "таможенная пошлина", "bojxona boji"),
                BodyVocabItem("cargo", "груз", "yuk"),
                BodyVocabItem("declaration", "декларация", "deklaratsiya")
            )
        ),
        LawBody(
            id = "anticorruption",
            nameEn = "Anti-Corruption & Economic Crimes Bodies",
            nameRu = "Агентство по противодействию коррупции и финконтроль",
            nameUz = "Korrupsiyaga qarshi kurashish agentligi",
            shortCode = "ANTI-CORR",
            category = "Integrity & Financial Law",
            descriptionEn = "The Anti-Corruption Agency and specialized economic crime units work to prevent bribery, misuse of public funds, money laundering, and tax evasion, promoting transparency in public administration.",
            descriptionRu = "Агентство по противодействию коррупции и профильные подразделения выявляют и предотвращают взяточничество, хищение бюджетных средств, отмывание денег и финансовые нарушения.",
            descriptionUz = "Korrupsiyaga qarshi kurashish agentligi va iqtisodiy jinoyatlarga qarshi bo'linmalar poraxo'rlik, budjet mablag'larini talon-taroj qilish va pul yuvishning oldini olish bilan shug'ullanadi.",
            mainFunction = LocalizedText(
                "Prevent bribery, promote institutional integrity, and combat financial crime.",
                "Профилактика коррупции, прозрачность госуправления и борьба с финпреступлениями.",
                "Poraxo'rlikning oldini olish, shaffoflikni ta'minlash va moliyaviy jinoyatlarga qarshi kurash."
            ),
            servesWhom = LocalizedText(
                "Public institutions, honest businesses, and taxpayers.",
                "Государственные институты, честный бизнес и налогоплательщики.",
                "Davlat muassasalari, halol tadbirkorlar va soliq to'lovchilar."
            ),
            typicalTasks = listOf(
                LocalizedText("Auditing procurement and public spending risks", "Анализ рисков в госзакупках", "Davlat xaridlaridagi xavflarni tahlil qilish"),
                LocalizedText("Investigating bribery and fraud schemes", "Расследование взяточничества и мошенничества", "Poraxo'rlik va firibgarlikni tekshirish"),
                LocalizedText("Running integrity education for officials", "Антикоррупционное обучение служащих", "Xizmatchilar uchun halollik targ'iboti")
            ),
            keyVocab = listOf(
                BodyVocabItem("bribery", "взяточничество", "poraxo'rlik"),
                BodyVocabItem("transparency", "прозрачность", "shaffoflik"),
                BodyVocabItem("fraud", "мошенничество", "firibgarlik"),
                BodyVocabItem("audit", "аудит / проверка", "audit / tekshiruv")
            )
        ),
        LawBody(
            id = "border",
            nameEn = "State Border Service",
            nameRu = "Пограничные войска",
            nameUz = "Chegara qo'shinlari",
            shortCode = "BORDER",
            category = "Border Protection",
            descriptionEn = "The State Border Service guards and defends the state borders of Uzbekistan. Border guards monitor frontier zones, control passport checkpoints for travelers, and stop illegal border crossings.",
            descriptionRu = "Пограничные войска охраняют государственную границу Узбекистана, контролируют пропускные пункты и пресекают незаконное пересечение границы.",
            descriptionUz = "Chegara qo'shinlari O'zbekiston davlat chegarasini qo'riqlaydi, nazorat-o'tkazish punktlarida hujjatlarni tekshiradi va chegarani noqonuniy kesib o'tishning oldini oladi.",
            mainFunction = LocalizedText(
                "Guard national borders, inspect travel documents at crossings, and prevent illegal entry.",
                "Охрана госграницы, проверка документов на КПП и пресечение нарушений.",
                "Davlat chegarasini qo'riqlash, o'tkazish punktlarida pasport nazorati."
            ),
            servesWhom = LocalizedText(
                "Territorial sovereignty and safe international travel checkpoints.",
                "Территориальная целостность и безопасность пограничных переходов.",
                "Hududiy yaxlitlik va xalqaro o'tkazish punktlari xavfsizligi."
            ),
            typicalTasks = listOf(
                LocalizedText("Checking passports and visas at border gates", "Проверка паспортов и виз на границе", "Chegara punktlarida pasport va vizalarni tekshirish"),
                LocalizedText("Patrolling mountain, desert, and river borders", "Патрулирование пограничных рубежей", "Tog', cho'l va daryo chegaralarini qo'riqlash"),
                LocalizedText("Cooperating with customs and neighboring border posts", "Взаимодействие с таможней", "Bojxona bilan hamkorlikda ishlash")
            ),
            keyVocab = listOf(
                BodyVocabItem("checkpoint", "КПП / контрольный пункт", "nazorat-o'tkazish punkti"),
                BodyVocabItem("frontier", "граница / рубеж", "chegara hududi"),
                BodyVocabItem("illegal entry", "незаконный въезд", "noqonuniy kirish"),
                BodyVocabItem("passport control", "паспортный контроль", "pasport nazorati")
            )
        ),
        LawBody(
            id = "courts_bar",
            nameEn = "Courts & The Bar (Advocacy)",
            nameRu = "Суды и адвокатура",
            nameUz = "Sudlar va advokatura",
            shortCode = "COURTS",
            category = "Justice & Legal Defence",
            descriptionEn = "While courts and defense lawyers (the Bar) are independent from police and prosecutors, they interact closely in the justice process. Courts review warrants, hear evidence, and deliver verdicts, while advocates protect the rights of suspects and citizens.",
            descriptionRu = "Суды и адвокатура независимы от полиции и прокуратуры, но тесно взаимодействуют в правосудии. Суд выдает санкции и выносит приговоры, а адвокаты защищают права подозреваемых и граждан.",
            descriptionUz = "Sudlar va advokatura politsiya hamda prokuraturadan mustaqil bo'lib, odil sudlov jarayonida muhim o'rin tutadi. Sud sanksiya beradi va hukm chiqaradi, advokatlar esa fuqarolarning huquqlarini himoya qiladi.",
            mainFunction = LocalizedText(
                "Ensure fair trials, issue legal warrants, and guarantee the right to legal defense.",
                "Обеспечение справедливого суда, выдача ордеров и защита прав граждан.",
                "Adolatli sudlovni ta'minlash, sanksiyalar berish va himoya huquqini kafolatlash."
            ),
            servesWhom = LocalizedText(
                "Justice, defendants, victims, and constitutional rights.",
                "Правосудие, подсудимые, потерпевшие и конституционные права.",
                "Adolat, ayblanuvchilar, jabrlanuvchilar va konstitutsiyaviy huquqlar."
            ),
            typicalTasks = listOf(
                LocalizedText("Approving search or arrest warrants", "Выдача санкций на обыск или арест", "Tintuv yoki qamoqqa olish sanksiyasini berish"),
                LocalizedText("Examining evidence presented by prosecution and defense", "Исследование доказательств сторон", "Tomonlar taqdim etgan dalillarni ko'rib chiqish"),
                LocalizedText("Providing legal counsel during interrogation", "Юридическая помощь на допросе", "So'roq vaqtida huquqiy himoya ko'rsatish")
            ),
            keyVocab = listOf(
                BodyVocabItem("verdict", "приговор / вердикт", "hukm"),
                BodyVocabItem("defense lawyer", "адвокат", "advokat / himoyachi"),
                BodyVocabItem("warrant", "ордер / санкция", "order / sanksiya"),
                BodyVocabItem("fair trial", "справедливый суд", "adolatli sud")
            )
        )
    )

    val services: List<PoliceService> = listOf(
        PoliceService(
            id = "pps",
            name = LocalizedText("Patrol-Post Service", "Патрульно-постовая служба (ППС)", "Patrul-post xizmati (PPX)"),
            descriptionEn = "Uniformed patrol officers walk or drive through neighborhoods, parks, and squares to deter crime, respond rapidly to emergency calls, and assist citizens.",
            descriptionNote = LocalizedText(
                "First-line street presence keeping neighborhoods calm and safe.",
                "Первая линия охраны порядка на улицах и в общественных местах.",
                "Ko'chalar va jamoat joylarida tartibni saqlovchi birinchi bo'linma."
            ),
            keyTerms = listOf(
                BodyVocabItem("patrol beat", "маршрут патруля", "patrul yo'nalishi"),
                BodyVocabItem("emergency call", "экстренный вызов", "shoshilinch chaqiruv")
            )
        ),
        PoliceService(
            id = "road_safety",
            name = LocalizedText("Road Safety Service", "Служба безопасности дорожного движения", "Yo'l harakati xavfsizligi xizmati (YHXX)"),
            descriptionEn = "Traffic officers monitor highways and city intersections, inspect driver documents, prevent speeding, and investigate traffic collisions.",
            descriptionNote = LocalizedText(
                "Protects drivers and pedestrians by enforcing traffic laws.",
                "Защищает водителей и пешеходов, контролируя соблюдение ПДД.",
                "Yo'l harakati qoidalariga rioya etilishini nazorat qiladi."
            ),
            keyTerms = listOf(
                BodyVocabItem("traffic stop", "остановка транспорта", "transportni to'xtatish"),
                BodyVocabItem("pedestrian", "пешеход", "piyoda")
            )
        ),
        PoliceService(
            id = "cid",
            name = LocalizedText("Criminal Investigation", "Уголовный розыск", "Jinoyat qidiruv xizmati"),
            descriptionEn = "Detectives and investigators gather witness statements, trace missing persons, analyze leads, and solve serious offences.",
            descriptionNote = LocalizedText(
                "Focuses on solving crimes and locating wanted suspects.",
                "Раскрытие преступлений и розыск подозреваемых и пропавших лиц.",
                "Jinoyatlarni fosh etish va qidiruvdagi shaxslarni topish."
            ),
            keyTerms = listOf(
                BodyVocabItem("detective", "сыщик / оперативник", "tezkor xodim / detektiv"),
                BodyVocabItem("lead", "зацепка / версия", "iz / taxmin")
            )
        ),
        PoliceService(
            id = "forensics",
            name = LocalizedText("Forensic Science Service", "Экспертно-криминалистическая служба", "Ekspert-kriminalistika xizmati"),
            descriptionEn = "Forensic specialists examine crime scenes using scientific methods—collecting fingerprints, footwear impressions, fibers, and digital traces.",
            descriptionNote = LocalizedText(
                "Turns physical traces into reliable courtroom evidence.",
                "Превращает вещественные следы в достоверные доказательства.",
                "Moddiy izlarni ilmiy usulda dalilga aylantiradi."
            ),
            keyTerms = listOf(
                BodyVocabItem("fingerprint", "отпечаток пальца", "barmoq izi"),
                BodyVocabItem("forensic lab", "криминалистическая лаборатория", "kriminalistika laboratoriyasi")
            )
        ),
        PoliceService(
            id = "k9",
            name = LocalizedText("K-9 Canine Unit", "Кинологическая служба (K-9)", "Kinologiya xizmati (K-9)"),
            descriptionEn = "Trained officers and service dogs work together to track missing people, detect concealed narcotics or explosives, and guard public transport hubs.",
            descriptionNote = LocalizedText(
                "Specialized handler-and-dog teams supporting search and security.",
                "Кинологи со служебными собаками для поиска людей и запрещённых веществ.",
                "Xizmat itlari bilan qidiruv va xavfsizlikni ta'minlash guruhi."
            ),
            keyTerms = listOf(
                BodyVocabItem("handler", "кинолог", "kinolog"),
                BodyVocabItem("scent trail", "запаховый след", "hid izi")
            )
        )
    )
}
