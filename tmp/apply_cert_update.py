import re

with open('app/src/main/java/com/example/ui/TaekwondoClubProTools.kt', 'r', encoding='utf-8') as f:
    content = f.read()

start_marker = '// 5. CLUB CERTIFICATE & DIPLOMA GENERATOR (YMYT TEAM Tokmok)'
end_marker = '// 6. TOURNAMENT & EVENTS CALENDAR WITH COUNTDOWN'

start_idx = content.find(start_marker)
end_idx = content.find(end_marker)

assert start_idx != -1 and end_idx != -1, f"Markers not found: {start_idx}, {end_idx}"

new_section = """// 5. CLUB CERTIFICATE & DIPLOMA GENERATOR (YMYT TEAM Tokmok) - VIBRANT ANIME EDITION
// =========================================================================

data class CertificateCategory(
    val id: String,
    val icon: String,
    val name: String,
    val headerTitle: String,
    val headerSub: String,
    val defaultText: String,
    val awardDegree: String
)

val certificateCategories = listOf(
    CertificateCategory(
        id = "belt_exam",
        icon = "🥋",
        name = "Аттестация на пояс",
        headerTitle = "СЕРТИФИКАТ АТТЕСТАЦИИ",
        headerSub = "FEDERATION OF WORLD TAEKWONDO KYRGYZSTAN",
        defaultText = "успешно сдал(а) квалификационный экзамен по технике World Taekwondo и удостоен(а) степени:",
        awardDegree = "Квалификационный пояс"
    ),
    CertificateCategory(
        id = "champion_gold",
        icon = "🥇",
        name = "Диплом Чемпиона",
        headerTitle = "ПОЧЁТНЫЙ ДИПЛОМ ЧЕМПИОНА",
        headerSub = "CHAMPIONSHIP DIPLOMA • 1ST PLACE GOLD",
        defaultText = "награждается за выдающееся спортивное мастерство, несгибаемую волю и победу (1-е МЕСТО) в турнире:",
        awardDegree = "1-е МЕСТО (ЗОЛОТАЯ МЕДАЛЬ)"
    ),
    CertificateCategory(
        id = "taekwondo_spirit",
        icon = "🔥",
        name = "За волю к победе",
        headerTitle = "ГРАМОТА ЗА ВОЛЮ К ПОБЕДЕ",
        headerSub = "SPIRIT OF MARTIAL ARTS • BAEKJOLBOOLGOOL",
        defaultText = "награждается за несгибаемый боевой дух, дисциплину, целеустремленность и прогресс в додянге:",
        awardDegree = "Образцовая дисциплина"
    ),
    CertificateCategory(
        id = "best_student",
        icon = "⭐",
        name = "Гордость клуба",
        headerTitle = "ЛУЧШИЙ СПОРТСМЕН МЕСЯЦА",
        headerSub = "YMYT TEAM CLUB PRIDE & EXCELLENCE",
        defaultText = "награждается за максимальную самоотдачу, образцовое поведение и верность традициям Тхэквондо:",
        awardDegree = "Спортсмен месяца"
    )
)

data class CertColorTheme(
    val id: String,
    val name: String,
    val icon: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentGold: Color,
    val bgColors: List<Color>,
    val borderColors: List<Color>,
    val textHighlight: Color,
    val themeColorHex: String,
    val themeSecondaryHex: String
)

val certColorThemes = listOf(
    CertColorTheme(
        id = "gold_royal",
        name = "Золотой Чемпион",
        icon = "🌟",
        primaryColor = Color(0xFFFFD700),
        secondaryColor = Color(0xFF1E3A8A),
        accentGold = Color(0xFFF59E0B),
        bgColors = listOf(Color(0xFF070D1F), Color(0xFF132347), Color(0xFF060A14)),
        borderColors = listOf(Color(0xFFFFD700), Color(0xFFFBBF24), Color(0xFFD97706)),
        textHighlight = Color(0xFFFFE066),
        themeColorHex = "#FFD700",
        themeSecondaryHex = "#1E3A8A"
    ),
    CertColorTheme(
        id = "anime_fire",
        name = "Огненный Дракон",
        icon = "🔥",
        primaryColor = Color(0xFFFF4500),
        secondaryColor = Color(0xFF991B1B),
        accentGold = Color(0xFFFCD34D),
        bgColors = listOf(Color(0xFF1A0808), Color(0xFF3B1010), Color(0xFF0F0404)),
        borderColors = listOf(Color(0xFFFF5722), Color(0xFFFFC107), Color(0xFFE53935)),
        textHighlight = Color(0xFFFF8A65),
        themeColorHex = "#FF4500",
        themeSecondaryHex = "#991B1B"
    ),
    CertColorTheme(
        id = "cyber_neon",
        name = "Кибер Неон",
        icon = "⚡",
        primaryColor = Color(0xFF00F0FF),
        secondaryColor = Color(0xFF6D28D9),
        accentGold = Color(0xFF38BDF8),
        bgColors = listOf(Color(0xFF060D1A), Color(0xFF1E1B4B), Color(0xFF030712)),
        borderColors = listOf(Color(0xFF00F0FF), Color(0xFFC084FC), Color(0xFF3B82F6)),
        textHighlight = Color(0xFF67E8F9),
        themeColorHex = "#00F0FF",
        themeSecondaryHex = "#6D28D9"
    ),
    CertColorTheme(
        id = "emerald_master",
        name = "Изумрудный Путь",
        icon = "🥋",
        primaryColor = Color(0xFF10B981),
        secondaryColor = Color(0xFF065F46),
        accentGold = Color(0xFFFBBF24),
        bgColors = listOf(Color(0xFF051711), Color(0xFF064E3B), Color(0xFF02120D)),
        borderColors = listOf(Color(0xFF10B981), Color(0xFF34D399), Color(0xFFF59E0B)),
        textHighlight = Color(0xFF6EE7B7),
        themeColorHex = "#10B981",
        themeSecondaryHex = "#065F46"
    ),
    CertColorTheme(
        id = "galaxy_cosmic",
        name = "Космический Гран-При",
        icon = "🌌",
        primaryColor = Color(0xFFE879F9),
        secondaryColor = Color(0xFF4C1D95),
        accentGold = Color(0xFFFFD700),
        bgColors = listOf(Color(0xFF140824), Color(0xFF2E1065), Color(0xFF0B0314)),
        borderColors = listOf(Color(0xFFD946EF), Color(0xFF818CF8), Color(0xFFFFD700)),
        textHighlight = Color(0xFFF0ABFC),
        themeColorHex = "#E879F9",
        themeSecondaryHex = "#4C1D95"
    )
)

data class AnimeArtOption(
    val id: String,
    val name: String,
    val subtitle: String,
    val icon: String,
    val bannerRes: Int,
    val badgeRes: Int
)

val animeArtOptions = listOf(
    AnimeArtOption(
        id = "anime_champions",
        name = "Чемпионы Аниме YMYT",
        subtitle = "Золотая аура и триумф",
        icon = "🏆",
        bannerRes = R.drawable.img_anime_cert_champion_1787727781916,
        badgeRes = R.drawable.img_anime_cert_character_1787727799302
    ),
    AnimeArtOption(
        id = "anime_character",
        name = "Герой Тхэквондо",
        subtitle = "Талисман победы и силы",
        icon = "⭐",
        bannerRes = R.drawable.img_anime_cert_champion_1787727781916,
        badgeRes = R.drawable.img_anime_cert_character_1787727799302
    ),
    AnimeArtOption(
        id = "anime_kyorugi",
        name = "Аниме Спарринг Кёруги",
        subtitle = "Динамика и дух поединка",
        icon = "🥊",
        bannerRes = R.drawable.tkd_anime_kyorugi_1783173900805,
        badgeRes = R.drawable.img_anime_cert_character_1787727799302
    ),
    AnimeArtOption(
        id = "anime_kick",
        name = "Удар Торнадо Чаги",
        subtitle = "Энергия полета и мощи",
        icon = "⚡",
        bannerRes = R.drawable.tkd_anime_kick_1783173826830,
        badgeRes = R.drawable.img_anime_cert_character_1787727799302
    ),
    AnimeArtOption(
        id = "anime_poomsae",
        name = "Мастер Пумсэ Сэнсэй",
        subtitle = "Гармония формы и духа",
        icon = "🥋",
        bannerRes = R.drawable.img_poomsae_anime_instructor,
        badgeRes = R.drawable.img_cert_gold_seal_1787235874283
    ),
    AnimeArtOption(
        id = "official_gold",
        name = "Официальный Gold WT",
        subtitle = "Герб и золотая печать",
        icon = "📜",
        bannerRes = R.drawable.img_cert_honor_banner_1787235853663,
        badgeRes = R.drawable.img_cert_gold_seal_1787235874283
    )
)

val beltRanksGup = listOf(
    "10 Гып (Белый пояс)",
    "8 Гып (Желтый пояс)",
    "7 Гып (Желтый с зеленой полосой)",
    "6 Гып (Зеленый пояс)",
    "5 Гып (Зеленый с синей полосой)",
    "4 Гып (Синий пояс)",
    "3 Гып (Синий с красной полосой)",
    "2 Гып (Красный пояс)",
    "1 Гып (Красный с черной полосой)",
    "1 Пум / 1 Дан (Черный пояс WT)"
)

@Composable
fun ClubCertificateGeneratorDialog(
    students: List<StudentEntity>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var selectedCategory by remember { mutableStateOf(certificateCategories[0]) }
    var selectedColorTheme by remember { mutableStateOf(certColorThemes[0]) }
    var selectedAnimeArt by remember { mutableStateOf(animeArtOptions[0]) }

    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var selectedRank by remember { mutableStateOf(beltRanksGup[1]) }
    var tournamentTitle by remember { mutableStateOf("Открытый Кубок YMYT TEAM по Кёруги") }
    var coachName by remember { mutableStateOf("Абубакр Мурадов (WT 4 Dan)") }
    var certificateDate by remember {
        mutableStateOf(SimpleDateFormat("dd MMMM yyyy", Locale("ru")).format(Date()))
    }
    var examCity by remember { mutableStateOf("г. Токмок, Кыргызстан") }

    val studentIdNum = (selectedStudent?.id ?: 1) * 317 + 1042
    val certificateSerial = "WT-KGZ-YMYT-2026-$studentIdNum"

    val stName = selectedStudent?.name ?: "Воспитанник"
    val awardContent = if (selectedCategory.id == "belt_exam") {
        selectedRank
    } else if (selectedCategory.id == "champion_gold") {
        "1-е МЕСТО ($tournamentTitle)"
    } else {
        selectedCategory.awardDegree
    }
    val citationText = if (selectedCategory.id == "champion_gold") {
        "награждается за блестящую победу и завоеванное 1-е МЕСТО в турнире «$tournamentTitle»"
    } else {
        selectedCategory.defaultText
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF050914),
            border = BorderStroke(2.dp, Brush.horizontalGradient(selectedColorTheme.borderColors))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                // Top Action Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(selectedColorTheme.borderColors))
                                .border(1.5.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(selectedColorTheme.icon, fontSize = 22.sp)
                        }
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Наградной отдел дипломов",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = Color(0xFFDC2626),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        " АНИМЕ & А4 ",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = "YMYT CLUB • WT TKD TOKMOK • ЯРКИЙ ЦВЕТ",
                                color = selectedColorTheme.primaryColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Category Template Selector
                    item {
                        Text(
                            text = "1. 📜 Тип официального документа:",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(certificateCategories) { cat ->
                                val isSelected = cat.id == selectedCategory.id
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) selectedColorTheme.secondaryColor else Color(0xFF111C30),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) selectedColorTheme.primaryColor else Color(0xFF1E293B)
                                    ),
                                    modifier = Modifier
                                        .bounceClick {
                                            selectedCategory = cat
                                            TaekwondoAudioService.playClickSound()
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(cat.icon, fontSize = 15.sp)
                                        Text(
                                            text = cat.name,
                                            color = if (isSelected) Color.White else Color(0xFFCBD5E1),
                                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Bright Color Themes Selector (ЯРКИЕ ЦВЕТА)
                    item {
                        Text(
                            text = "2. 🎨 Яркая цветовая тема диплома:",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(certColorThemes) { theme ->
                                val isSelected = theme.id == selectedColorTheme.id
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) theme.secondaryColor else Color(0xFF111C30),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) theme.primaryColor else Color(0xFF1E293B)
                                    ),
                                    modifier = Modifier
                                        .bounceClick {
                                            selectedColorTheme = theme
                                            TaekwondoAudioService.playCelebrationChime()
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(Brush.linearGradient(theme.borderColors))
                                        )
                                        Text(
                                            text = theme.name,
                                            color = if (isSelected) Color.White else Color(0xFFCBD5E1),
                                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Anime Artwork & Banner Selector (АНИМЕ КАРТИНКИ)
                    item {
                        Text(
                            text = "3. 🥋 Аниме иллюстрация и баннер:",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(animeArtOptions) { art ->
                                val isSelected = art.id == selectedAnimeArt.id
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) Color(0xFF1E293B) else Color(0xFF0F172A),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) selectedColorTheme.primaryColor else Color(0xFF334155)
                                    ),
                                    modifier = Modifier
                                        .bounceClick {
                                            selectedAnimeArt = art
                                            TaekwondoAudioService.playPunchSound()
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(art.icon, fontSize = 16.sp)
                                        Column {
                                            Text(
                                                text = art.name,
                                                color = if (isSelected) selectedColorTheme.primaryColor else Color.White,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 11.sp
                                            )
                                            Text(
                                                text = art.subtitle,
                                                color = Color(0xFF94A3B8),
                                                fontSize = 9.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Student Selector
                    item {
                        Text(
                            text = "4. 👤 Выберите воспитанника:",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(students) { st ->
                                val isSelected = st.id == selectedStudent?.id
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) selectedColorTheme.primaryColor else Color(0xFF1E293B),
                                    modifier = Modifier
                                        .bounceClick {
                                            selectedStudent = st
                                            TaekwondoAudioService.playClickSound()
                                        }
                                ) {
                                    Text(
                                        text = st.name,
                                        color = if (isSelected) Color(0xFF070C18) else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 5. Dynamic Sub-option based on category
                    item {
                        if (selectedCategory.id == "belt_exam") {
                            Text(
                                text = "5. 🥋 Присваиваемый пояс / Гып:",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(beltRanksGup) { rank ->
                                    val isSelected = rank == selectedRank
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) Color(0xFF0284C7) else Color(0xFF1E293B),
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (isSelected) selectedColorTheme.primaryColor else Color.Transparent
                                        ),
                                        modifier = Modifier
                                            .bounceClick {
                                                selectedRank = rank
                                                TaekwondoAudioService.playClickSound()
                                            }
                                    ) {
                                        Text(
                                            text = rank,
                                            color = Color.White,
                                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        } else if (selectedCategory.id == "champion_gold") {
                            Column {
                                Text(
                                    text = "5. 🏆 Название турнира / категория:",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = tournamentTitle,
                                    onValueChange = { tournamentTitle = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = selectedColorTheme.primaryColor,
                                        unfocusedBorderColor = Color(0xFF334155),
                                        focusedContainerColor = Color(0xFF111C30),
                                        unfocusedContainerColor = Color(0xFF111C30)
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )
                            }
                        }
                    }

                    // VIBRANT HIGH-END ANIME DIPLOMA VISUAL CARD
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "🌟 Бланк диплома А4:",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = selectedColorTheme.name,
                                    color = selectedColorTheme.primaryColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                            Surface(
                                color = Color(0xFF1E293B),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = certificateSerial,
                                    color = selectedColorTheme.primaryColor,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        // Luxury Anime Diploma Canvas
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(12.dp, RoundedCornerShape(18.dp)),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF060A14)),
                            border = BorderStroke(3.dp, Brush.horizontalGradient(selectedColorTheme.borderColors))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.verticalGradient(selectedColorTheme.bgColors))
                                    .padding(4.dp)
                            ) {
                                // Inner Double Frame
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.5.dp, selectedColorTheme.primaryColor.copy(alpha = 0.6f), RoundedCornerShape(15.dp))
                                        .padding(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        // Official Anime Certificate Banner Graphic
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(115.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        ) {
                                            Image(
                                                painter = painterResource(id = selectedAnimeArt.bannerRes),
                                                contentDescription = "Anime Taekwondo Banner",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.verticalGradient(
                                                            listOf(
                                                                Color.Transparent,
                                                                selectedColorTheme.bgColors.first().copy(alpha = 0.9f)
                                                            )
                                                        )
                                                    )
                                            )
                                            Column(
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .padding(bottom = 6.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Surface(
                                                    color = Color(0xFFDC2626).copy(alpha = 0.9f),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Text(
                                                        text = "⭐ WORLD TAEKWONDO KYRGYZSTAN • WT KUKKIWON ⭐",
                                                        color = Color.White,
                                                        fontSize = 8.5.sp,
                                                        fontWeight = FontWeight.Black,
                                                        letterSpacing = 1.sp,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Text(
                                                    text = "YMYT TAEKWONDO ACADEMY (TOKMOK)",
                                                    color = selectedColorTheme.primaryColor,
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Black,
                                                    letterSpacing = 1.2.sp
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // Diploma Heading with Vibrant Glow
                                        Text(
                                            text = selectedCategory.headerTitle,
                                            color = Color.White,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 1.8.sp,
                                            textAlign = TextAlign.Center
                                        )

                                        Text(
                                            text = "${selectedCategory.headerSub} • ${selectedAnimeArt.name}",
                                            color = selectedColorTheme.textHighlight,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp,
                                            textAlign = TextAlign.Center
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // Citation intro
                                        Text(
                                            text = "Настоящим почетным дипломом награждается:",
                                            color = Color(0xFFCBD5E1),
                                            fontSize = 10.5.sp,
                                            textAlign = TextAlign.Center
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        // Student Full Name with Glowing Highlight
                                        Surface(
                                            color = selectedColorTheme.secondaryColor.copy(alpha = 0.7f),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.5.dp, selectedColorTheme.primaryColor),
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "🥋 $stName 🥋",
                                                color = selectedColorTheme.primaryColor,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Black,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        // Citation middle
                                        Text(
                                            text = citationText,
                                            color = Color(0xFFE2E8F0),
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 8.dp)
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Awarded Badge / Belt / Status with Vibrant Gradient
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = Color.Transparent,
                                            modifier = Modifier
                                                .background(Brush.horizontalGradient(selectedColorTheme.borderColors), RoundedCornerShape(20.dp))
                                                .padding(2.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier
                                                    .background(Color(0xFF0F172A), RoundedCornerShape(18.dp))
                                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                            ) {
                                                Text(selectedCategory.icon, fontSize = 18.sp)
                                                Text(
                                                    text = awardContent,
                                                    color = selectedColorTheme.textHighlight,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 13.5.sp
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Official Anime Character Badge + Gold Seal Medallion + Signatures Row
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Left info: Date & City & QR Verification
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("📅 Дата: $certificateDate", color = Color(0xFF94A3B8), fontSize = 8.5.sp)
                                                Text("📍 Локация: $examCity", color = Color(0xFF94A3B8), fontSize = 8.5.sp)
                                                Text("🔖 Серия: $certificateSerial", color = selectedColorTheme.primaryColor, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text("🛡️ QR: Заверено клубом YMYT", color = Color(0xFF38BDF8), fontSize = 7.5.sp)
                                            }

                                            // Center Anime Badge / Official Seal Stamp
                                            Box(
                                                modifier = Modifier
                                                    .size(60.dp)
                                                    .clip(CircleShape)
                                                    .background(Brush.radialGradient(listOf(selectedColorTheme.primaryColor, selectedColorTheme.secondaryColor)))
                                                    .border(2.dp, selectedColorTheme.primaryColor, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Image(
                                                    painter = painterResource(id = selectedAnimeArt.badgeRes),
                                                    contentDescription = "Official Anime Stamp Badge",
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            }

                                            // Right info: Coach & Signature Line
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                horizontalAlignment = Alignment.End
                                            ) {
                                                Text("Главный тренер WT:", color = Color(0xFF94A3B8), fontSize = 8.5.sp)
                                                Text(coachName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                                                Text("✓ Подписано & Заверено", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 8.sp)
                                                Text("4 Дан Kukkiwon WT", color = selectedColorTheme.textHighlight, fontSize = 7.5.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action Buttons: Send WhatsApp, Open Word A4, Print A4
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // WhatsApp Share Button
                    Button(
                        onClick = {
                            val certMessage = \"\"\"
                                🥋 *ОФИЦИАЛЬНЫЙ ДИПЛОМ YMYT CLUB TOKMOK* 🥋
                                ━━━━━━━━━━━━━━━━━━━━━━━━━━━━
                                📜 *${selectedCategory.headerTitle}*
                                🎨 *Стиль:* ${selectedColorTheme.name} (${selectedAnimeArt.name})
                                🔖 *Регистрационный номер:* ${certificateSerial}
                                
                                🏆 Поздравляем *${stName}* с выдающимся результатом!
                                
                                🎖️ *Присвоено:* ${awardContent}
                                📍 *Клуб:* YMYT TEAM (WT TKD Tokmok City)
                                📅 *Дата выпуска:* ${certificateDate}
                                👨‍🏫 *Главный тренер:* ${coachName}
                                
                                🇰🇬 _«Тхэквондо — это путь дисциплины, чести и несгибаемого духа!»_
                            \"\"\".trimIndent()

                            try {
                                val url = "https://api.whatsapp.com/send?text=" + Uri.encode(certMessage)
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                TaekwondoAudioService.playCelebrationChime()
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            } catch (e: Exception) {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, certMessage)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Отправить диплом родителям"))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = selectedColorTheme.primaryColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = Color(0xFF070C18),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Отправить диплом в WhatsApp родителям 📤",
                            color = Color(0xFF070C18),
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                    }

                    // Row of Word (.doc) and Print A4 buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Word A4 button
                        Button(
                            onClick = {
                                val htmlContent = WordExamProtocolHelper.generateA4DiplomaHtml(
                                    studentName = stName,
                                    categoryTitle = selectedCategory.headerTitle,
                                    categorySub = selectedCategory.headerSub,
                                    awardTitle = awardContent,
                                    citationText = citationText,
                                    date = certificateDate,
                                    city = examCity,
                                    coachName = coachName,
                                    serialNumber = certificateSerial,
                                    themeColorHex = selectedColorTheme.themeColorHex,
                                    themeSecondaryHex = selectedColorTheme.themeSecondaryHex,
                                    animeThemeName = "${selectedColorTheme.name} • ${selectedAnimeArt.name}"
                                )
                                val file = WordExamProtocolHelper.saveWordDocument(context, htmlContent, "Diplom_${stName.replace(' ', '_')}.doc")
                                WordExamProtocolHelper.openWordDocument(context, file)
                                TaekwondoAudioService.playCelebrationChime()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(40.dp)
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("В Word (.doc) А4 📄", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // Print A4 button
                        Button(
                            onClick = {
                                val htmlContent = WordExamProtocolHelper.generateA4DiplomaHtml(
                                    studentName = stName,
                                    categoryTitle = selectedCategory.headerTitle,
                                    categorySub = selectedCategory.headerSub,
                                    awardTitle = awardContent,
                                    citationText = citationText,
                                    date = certificateDate,
                                    city = examCity,
                                    coachName = coachName,
                                    serialNumber = certificateSerial,
                                    themeColorHex = selectedColorTheme.themeColorHex,
                                    themeSecondaryHex = selectedColorTheme.themeSecondaryHex,
                                    animeThemeName = "${selectedColorTheme.name} • ${selectedAnimeArt.name}"
                                )
                                WordExamProtocolHelper.printA4Document(context, htmlContent, "Диплом_${stName}")
                                TaekwondoAudioService.playCelebrationChime()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(40.dp)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Печать А4 / PDF 🖨️", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // Share file button
                        IconButton(
                            onClick = {
                                val htmlContent = WordExamProtocolHelper.generateA4DiplomaHtml(
                                    studentName = stName,
                                    categoryTitle = selectedCategory.headerTitle,
                                    categorySub = selectedCategory.headerSub,
                                    awardTitle = awardContent,
                                    citationText = citationText,
                                    date = certificateDate,
                                    city = examCity,
                                    coachName = coachName,
                                    serialNumber = certificateSerial,
                                    themeColorHex = selectedColorTheme.themeColorHex,
                                    themeSecondaryHex = selectedColorTheme.themeSecondaryHex,
                                    animeThemeName = "${selectedColorTheme.name} • ${selectedAnimeArt.name}"
                                )
                                val file = WordExamProtocolHelper.saveWordDocument(context, htmlContent, "Diplom_${stName.replace(' ', '_')}.doc")
                                WordExamProtocolHelper.shareWordDocument(context, file, "Диплом Тхэквондо А4 — $stName")
                                TaekwondoAudioService.playClickSound()
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1E293B))
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Поделиться", tint = selectedColorTheme.primaryColor)
                        }
                    }
                }
            }
        }
    }
}

"""

content = content[:start_idx] + new_section + content[end_idx:]

with open('app/src/main/java/com/example/ui/TaekwondoClubProTools.kt', 'w', encoding='utf-8') as f:
    f.write(content)

print('TaekwondoClubProTools.kt updated successfully!')
