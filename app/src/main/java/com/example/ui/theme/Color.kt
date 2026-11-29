package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// WT Brand Primary Colors & Olympic Vibrancy
val PrimaryBlue = Color(0xFF1D4ED8)          // Глубокий королевский синий WT
val PrimaryBlueDark = Color(0xFF3B82F6)      // Яркий синий для темной темы
val PrimaryBlueGlow = Color(0xFF60A5FA)      // Неоновое свечение для акцентов
val SecondaryBlue = Color(0xFF0284C7)        // Лазурный спортивный акцент
val DeepSapphire = Color(0xFF0A1128)         // Глубокий ночной сапфир
val WtHongRed = Color(0xFFE11D48)            // Энергичный красный угол Хон
val WtChongBlue = Color(0xFF2563EB)          // Энергичный синий угол Чон
val ChampionGold = Color(0xFFF59E0B)         // Золотой чемпионский
val ChampionGoldBright = Color(0xFFFFD700)   // Яркое сияющее золото
val MintEmerald = Color(0xFF10B981)          // Изумрудный для подтверждений и присутствия
val VioletAccent = Color(0xFF8B5CF6)         // Премиальный фиолетовый акцент

// Backgrounds & Surfaces (Light Theme) - Frosted Snow & Soft Porcelain
val LightGrayBg = Color(0xFFF8FAFC)          // Чистый премиальный фон (Slate 50)
val CardWhite = Color(0xFFFFFFFF)            // Белоснежный для карточек
val LightSurfaceVariant = Color(0xFFF1F5F9)  // Светлая приподнятая подложка
val LightBorder = Color(0xFFE2E8F0)          // Тонкая граница для светлой темы
val LightTextPrimary = Color(0xFF0F172A)     // Глубокий темный текст
val LightTextSecondary = Color(0xFF64748B)   // Читаемый серый текст

// Backgrounds & Surfaces (Dark & OLED Theme) - Sleek Obsidian & Cyber Blue
val DarkBg = Color(0xFF080D1A)               // Глубокий космический темный фон
val DarkSurface = Color(0xFF111C30)          // Высококонтрастная темная карточка
val DarkSurfaceElevated = Color(0xFF182642)  // Приподнятый слой
val DarkBorder = Color(0xFF243656)           // Четкая контрастная граница
val DarkTextPrimary = Color(0xFFF8FAFC)      // Кристальный белый текст
val DarkTextSecondary = Color(0xFF94A3B8)    // Приятный серый текст

// Containers & Accent Tints
val BlueContainerLight = Color(0xFFEFF6FF)
val BlueContainerDark = Color(0xFF1E3A8A).copy(alpha = 0.45f)
val GoldContainerLight = Color(0xFFFFFBEB)
val GoldContainerDark = Color(0xFF78350F).copy(alpha = 0.45f)
val GreenContainerLight = Color(0xFFECFDF5)
val GreenContainerDark = Color(0xFF064E3B).copy(alpha = 0.45f)
val RedContainerLight = Color(0xFFFFF1F2)
val RedContainerDark = Color(0xFF881337).copy(alpha = 0.45f)

// Grades
val GradeGreen = Color(0xFF10B981)           // Оценки 4-5
val GradeOrange = Color(0xFFF59E0B)          // Оценка 3
val GradeRed = Color(0xFFEF4444)             // Оценки 1-2

// Taekwondo Belts
val BeltWhite = Color(0xFFFFFFFF)
val BeltYellow = Color(0xFFFACC15)
val BeltOrange = Color(0xFFFB923C)
val BeltGreen = Color(0xFF22C55E)
val BeltBlue = Color(0xFF3B82F6)
val BeltRed = Color(0xFFEF4444)
val BeltDan = Color(0xFF0F172A)
val DanGold = Color(0xFFFFD700)

// Branded High-End Gradients
val WtHeroGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF1E3A8A), Color(0xFF1D4ED8), Color(0xFF0284C7), Color(0xFFE11D48))
)

val HeaderGlassGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF1E3A8A), Color(0xFF1D4ED8), Color(0xFF0F2766))
)

val GoldChampionGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFFFE082), Color(0xFFFFB300), Color(0xFFF57C00))
)

val DarkGlassGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF182642).copy(alpha = 0.95f), Color(0xFF111C30).copy(alpha = 0.98f))
)

val EmeraldGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF34D399), Color(0xFF10B981), Color(0xFF059669))
)

val HongRedGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFFB7185), Color(0xFFE11D48), Color(0xFFBE123C))
)


