package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.data.ExamEntity
import com.example.data.StudentEntity
import com.example.data.TrainingPlanEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

// =========================================================================
// 1. WORD & A4 DOCUMENT EXPORT HELPER
// =========================================================================
object WordExamProtocolHelper {

    fun generateA4ProtocolHtml(
        context: Context,
        exams: List<ExamEntity>,
        students: List<StudentEntity>,
        examDate: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
        protocolNumber: String = "WT-${SimpleDateFormat("yyMMdd", Locale.getDefault()).format(Date())}-01"
    ): String {
        val studentMap = students.associateBy { it.id }
        val dateFormatted = try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val formatter = SimpleDateFormat("dd MMMM yyyy г.", Locale("ru"))
            formatter.format(parser.parse(examDate) ?: Date())
        } catch (e: Exception) {
            examDate
        }

        val passedCount = exams.count { it.isPassed }
        val totalCount = exams.size
        val passPercentage = if (totalCount > 0) (passedCount * 100 / totalCount) else 100

        val rowsBuilder = StringBuilder()
        exams.forEachIndexed { index, exam ->
            val student = studentMap[exam.studentId]
            val studentName = student?.name ?: "Спортсмен #${exam.studentId}"
            val studentAge = student?.age?.let { "$it лет" } ?: "—"
            val statusHtml = if (exam.isPassed) {
                "<span style='color: #15803d; font-weight: bold; background-color: #dcfce7; padding: 3px 8px; border-radius: 4px; border: 1px solid #86efac;'>АТТЕСТОВАН (СДАЛ)</span>"
            } else {
                "<span style='color: #b91c1c; font-weight: bold; background-color: #fee2e2; padding: 3px 8px; border-radius: 4px; border: 1px solid #fca5a5;'>НЕ СДАЛ (НА ДОРАБОТКУ)</span>"
            }

            rowsBuilder.append("""
                <tr>
                    <td style='text-align: center; font-weight: bold;'>${index + 1}</td>
                    <td style='font-weight: bold; color: #0f172a;'>$studentName</td>
                    <td style='text-align: center;'>$studentAge</td>
                    <td style='text-align: center;'>${exam.fromBelt}</td>
                    <td style='text-align: center; font-weight: bold; color: #1e3a8a;'>${exam.toBelt}</td>
                    <td style='text-align: center; font-weight: bold;'>${exam.techniqueGrade}</td>
                    <td style='text-align: center; font-weight: bold;'>${exam.sparringGrade}</td>
                    <td style='text-align: center; font-weight: bold;'>${exam.physicalGrade}</td>
                    <td style='text-align: center; font-weight: bold;'>${exam.disciplineGrade}</td>
                    <td style='text-align: center;'>$statusHtml</td>
                </tr>
            """.trimIndent())
        }

        // If no exams yet, show candidate list from students
        if (exams.isEmpty()) {
            students.forEachIndexed { index, student ->
                rowsBuilder.append("""
                    <tr>
                        <td style='text-align: center; font-weight: bold;'>${index + 1}</td>
                        <td style='font-weight: bold; color: #0f172a;'>${student.name}</td>
                        <td style='text-align: center;'>${student.age} лет</td>
                        <td style='text-align: center;'>${student.belt}</td>
                        <td style='text-align: center; font-weight: bold; color: #1e3a8a;'>Следующий гып</td>
                        <td style='text-align: center; font-weight: bold;'>A</td>
                        <td style='text-align: center; font-weight: bold;'>A</td>
                        <td style='text-align: center; font-weight: bold;'>A</td>
                        <td style='text-align: center; font-weight: bold;'>A</td>
                        <td style='text-align: center;'><span style='color: #15803d; font-weight: bold; background-color: #dcfce7; padding: 3px 8px; border-radius: 4px;'>АТТЕСТОВАН</span></td>
                    </tr>
                """.trimIndent())
            }
        }

        return """
<!DOCTYPE html>
<html xmlns:o='urn:schemas-microsoft-com:office:office' xmlns:w='urn:schemas-microsoft-com:office:word' xmlns='http://www.w3.org/TR/REC-html40'>
<head>
<meta charset="utf-8">
<title>Аттестационный протокол экзамена — YMYT Taekwondo Club</title>
<!--[if gte mso 9]>
<xml>
<w:WordDocument>
<w:View>Print</w:View>
<w:Zoom>100</w:Zoom>
<w:DoNotOptimizeForBrowser/>
</w:WordDocument>
</xml>
<![endif]-->
<style>
@page Section1 {
    size: 21.0cm 29.7cm; /* Standard A4 Paper */
    margin: 1.5cm 1.5cm 1.5cm 1.5cm;
    mso-header-margin: 36.0pt;
    mso-footer-margin: 36.0pt;
    mso-paper-source: 0;
}
div.Section1 {
    page: Section1;
}
body {
    font-family: 'Calibri', 'Times New Roman', Arial, sans-serif;
    font-size: 10.5pt;
    line-height: 1.35;
    color: #0f172a;
    background-color: #ffffff;
    margin: 0;
    padding: 0;
}
.header-table {
    width: 100%;
    border-collapse: collapse;
    border-bottom: 2.5px solid #1e3a8a;
    padding-bottom: 10px;
    margin-bottom: 12px;
}
.title-main {
    font-size: 16pt;
    font-weight: bold;
    color: #1e3a8a;
    text-transform: uppercase;
    letter-spacing: 0.5px;
    text-align: center;
    margin: 4px 0;
}
.subtitle {
    font-size: 10.5pt;
    color: #475569;
    text-align: center;
    margin: 2px 0 8px 0;
}
.doc-info-bar {
    background-color: #f1f5f9;
    border: 1px solid #cbd5e1;
    border-radius: 6px;
    padding: 8px 12px;
    margin-bottom: 14px;
    font-size: 9.5pt;
}
table.protocol-grid {
    width: 100%;
    border-collapse: collapse;
    margin-top: 10px;
    margin-bottom: 14px;
}
table.protocol-grid th {
    background-color: #1e3a8a;
    color: #ffffff;
    font-size: 9pt;
    font-weight: bold;
    padding: 6px 4px;
    border: 1px solid #0f172a;
    text-align: center;
}
table.protocol-grid td {
    border: 1px solid #cbd5e1;
    padding: 5px 6px;
    font-size: 9pt;
    vertical-align: middle;
}
table.protocol-grid tr:nth-child(even) {
    background-color: #f8fafc;
}
.stats-summary {
    display: flex;
    justify-content: space-between;
    margin-bottom: 12px;
    font-size: 9.5pt;
}
.criteria-box {
    background-color: #fafaf9;
    border: 1px solid #e2e8f0;
    border-radius: 6px;
    padding: 8px 12px;
    font-size: 8.5pt;
    color: #475569;
    margin-bottom: 16px;
}
.signatures-table {
    width: 100%;
    margin-top: 20px;
    border-collapse: collapse;
}
.signatures-table td {
    border: none;
    padding: 8px 4px;
    font-size: 10pt;
}
.seal-placeholder {
    width: 90px;
    height: 90px;
    border: 2px dashed #94a3b8;
    border-radius: 50%;
    text-align: center;
    line-height: 90px;
    color: #64748b;
    font-size: 8pt;
    font-weight: bold;
    margin: 0 auto;
}
</style>
</head>
<body>
<div class="Section1">

    <!-- HEADER -->
    <table class="header-table">
        <tr>
            <td style="border:none; width: 80px; vertical-align: middle;">
                <div style="font-size: 26pt; text-align: center;">🥋</div>
            </td>
            <td style="border:none; text-align: center; vertical-align: middle;">
                <div style="font-size: 11pt; font-weight: bold; color: #dc2626; letter-spacing: 1px;">WORLD TAEKWONDO WT • KUKKIWON</div>
                <div class="title-main">КЛУБ ТХЭКВОНДО «YMYT» (ТОКМОК)</div>
                <div class="subtitle">АТТЕСТАЦИОННАЯ ВЕДОМОСТЬ / ПРОТОКОЛ СДАЧИ ЭКЗАМЕНА НА ПОЯСА</div>
            </td>
            <td style="border:none; width: 80px; vertical-align: middle; text-align: right;">
                <div style="font-size: 9pt; font-weight: bold; color: #1e3a8a; border: 1.5px solid #1e3a8a; padding: 4px; border-radius: 4px; text-align: center;">
                    ЛИСТ А4<br><span style="font-size: 7.5pt; color: #64748b;">ОФИЦИАЛЬНО</span>
                </div>
            </td>
        </tr>
    </table>

    <!-- METADATA BAR -->
    <div class="doc-info-bar">
        <table style="width: 100%; border: none;">
            <tr>
                <td style="border: none; width: 33%;"><strong>Протокол №:</strong> $protocolNumber</td>
                <td style="border: none; width: 33%; text-align: center;"><strong>Дата проведения:</strong> $dateFormatted</td>
                <td style="border: none; width: 33%; text-align: right;"><strong>Место:</strong> Доджан СК «YMYT», г. Токмок</td>
            </tr>
            <tr>
                <td style="border: none;" colspan="2"><strong>Председатель экзаменационной комиссии:</strong> Сабомним / Главный тренер</td>
                <td style="border: none; text-align: right;"><strong>Стандарт:</strong> Kukkiwon WT 2026</td>
            </tr>
        </table>
    </div>

    <!-- SUMMARY -->
    <table style="width: 100%; margin-bottom: 8px; font-size: 9.5pt; border-collapse: collapse;">
        <tr>
            <td style="border: 1px solid #cbd5e1; background-color: #f8fafc; padding: 6px 10px; width: 25%;">
                Всего кандидатов: <strong>$totalCount чел.</strong>
            </td>
            <td style="border: 1px solid #cbd5e1; background-color: #f8fafc; padding: 6px 10px; width: 25%;">
                Аттестовано успешно: <strong style="color: #15803d;">$passedCount чел.</strong>
            </td>
            <td style="border: 1px solid #cbd5e1; background-color: #f8fafc; padding: 6px 10px; width: 25%;">
                Успеваемость: <strong>$passPercentage%</strong>
            </td>
            <td style="border: 1px solid #cbd5e1; background-color: #f8fafc; padding: 6px 10px; width: 25%;">
                Шкала оценок: <strong>A (Отлично) - D</strong>
            </td>
        </tr>
    </table>

    <!-- MAIN PROTOCOL TABLE -->
    <table class="protocol-grid">
        <thead>
            <tr>
                <th style="width: 25px;">№</th>
                <th>Ф.И.О. Спортсмена</th>
                <th style="width: 50px;">Возраст</th>
                <th style="width: 75px;">С пояса</th>
                <th style="width: 75px;">На пояс</th>
                <th style="width: 55px;">Техника (Пумсэ)</th>
                <th style="width: 55px;">Спарринг (Керуги)</th>
                <th style="width: 55px;">Физ. форма</th>
                <th style="width: 55px;">Этикет (Тэдо)</th>
                <th style="width: 130px;">Решение комиссии</th>
            </tr>
        </thead>
        <tbody>
            $rowsBuilder
        </tbody>
    </table>

    <!-- CRITERIA GUIDE -->
    <div class="criteria-box">
        <strong>Критерии оценки аттестационной комиссии:</strong><br>
        1. <strong>Базовая техника (Кибон / Пумсэ):</strong> чистота стоек (Сеоги), точность траектории ударов (Чаги) и блоков (Макки), баланс и концентрация силы (Сисон/Сисонг).<br>
        2. <strong>Спарринг (Ханбон / Керуги):</strong> чувство дистанции, тайминг, контратаки передней ногой (Апаль), боевой выкрик (Кихап).<br>
        3. <strong>Физподготовка:</strong> гибкость (шпагат), силовые нормативы, выносливость и скорость работы ног.<br>
        4. <strong>Дисциплина и этикет (Тэдо):</strong> опрятность добка, уважение к флагу, соперникам и тренеру, соблюдение 5 принципов тхэквондо (Мудок).
    </div>

    <!-- SIGNATURES AND STAMP -->
    <table class="signatures-table">
        <tr>
            <td style="width: 40%; vertical-align: top;">
                <strong>Председатель комиссии:</strong><br><br>
                ___________________ / Сабомним YMYT<br><br>
                <strong>Член комиссии (Инструктор):</strong><br><br>
                ___________________ / Кёсаним
            </td>
            <td style="width: 20%; text-align: center; vertical-align: middle;">
                <div class="seal-placeholder">М. П.<br>(Печать клуба)</div>
            </td>
            <td style="width: 40%; vertical-align: top; text-align: right;">
                <strong>Секретарь аттестации:</strong><br><br>
                ___________________ / Администратор<br><br>
                <span style="font-size: 8.5pt; color: #64748b;">Данные внесены в реестр и электронный паспорт спортсменов YMYT.</span>
            </td>
        </tr>
    </table>

</div>
</body>
</html>
        """.trimIndent()
    }

    /**
     * Generates a stunning, vibrant full-color A4 Diploma / Certificate document in HTML
     * with Anime & Olympic Martial Arts styling, photo placeholder, and official seals.
     */
    fun generateA4DiplomaHtml(
        studentName: String,
        categoryId: String = "belt_exam",
        categoryTitle: String,
        categorySub: String,
        awardTitle: String,
        citationText: String,
        date: String,
        city: String,
        coachName: String = "Абубакр М (3-дан)",
        masterName: String = "Мастер Квон Кванхун 8 дан",
        serialNumber: String,
        themeColorHex: String = "#FFD700",
        themeSecondaryHex: String = "#1E3A8A",
        animeThemeName: String = "Ymyt Team • WT Tokmok",
        studentPhotoUri: String = "",
        gender: String = "male",
        extraParam1: String = ""
    ): String {
        val specificContentHtml = when (categoryId) {
            "belt_exam" -> """
                <div style="font-size: 17pt; font-weight: 900; color: #f59e0b; margin: 4px 0; letter-spacing: 2px;">국기원 태권도 승급 증서</div>
                <div style="font-size: 9pt; color: #94a3b8; letter-spacing: 1.5px; margin-bottom: 8px;">KUKKIWON WORLD TAEKWONDO HEADQUARTERS STANDARD</div>
                <div class="anime-ribbon" style="border-color: #38bdf8; background: linear-gradient(90deg, transparent, #0369a1, transparent);">
                    <h1 class="diploma-title" style="color: #ffffff; text-shadow: 0 0 20px #38bdf8;">СЕРТИФИКАТ АТТЕСТАЦИИ</h1>
                    <div class="diploma-sub">КВАЛИФИКАЦИОННЫЙ ЭКЗАМЕН НА ПОЯС WT</div>
                </div>
                <div class="presentation-text">Настоящим удостоверяется, что воспитанник:</div>
                <div class="student-name-box" style="border-color: #38bdf8; box-shadow: 0 0 25px rgba(56, 189, 248, 0.4);">
                    <div class="student-name" style="color: #38bdf8;">🥋 $studentName 🥋</div>
                </div>
                <div class="citation-body">$citationText</div>
                <div class="award-badge-box" style="background: linear-gradient(90deg, #0369a1, #0284c7, #0369a1); border-color: #7dd3fc; box-shadow: 0 6px 20px rgba(2, 132, 199, 0.5);">
                    <div class="award-badge-text">🥋 ПРИСВОЕНА СТЕПЕНЬ: $awardTitle 🥋</div>
                </div>
                <table style="width: 88%; margin: 10px auto; border-collapse: collapse; background: rgba(15, 23, 42, 0.85); border: 1.5px solid #0284c7; border-radius: 8px;">
                    <tr style="background: #0369a1; color: #ffffff; font-size: 8.5pt; font-weight: bold;">
                        <th style="padding: 5px; border: 1px solid #0284c7;">🥋 Пумсэ (Формы)</th>
                        <th style="padding: 5px; border: 1px solid #0284c7;">🥊 Кёруги (Спарринг)</th>
                        <th style="padding: 5px; border: 1px solid #0284c7;">💥 Кёкпа (Разбивание)</th>
                        <th style="padding: 5px; border: 1px solid #0284c7;">📜 Тэдо (Этикет)</th>
                    </tr>
                    <tr style="color: #38bdf8; font-size: 9pt; font-weight: bold; text-align: center;">
                        <td style="padding: 5px; border: 1px solid #1e293b;">★★★★★ (Отлично)</td>
                        <td style="padding: 5px; border: 1px solid #1e293b;">★★★★★ (Сдал)</td>
                        <td style="padding: 5px; border: 1px solid #1e293b;">★★★★★ (Зачет)</td>
                        <td style="padding: 5px; border: 1px solid #1e293b;">★★★★★ (Образцово)</td>
                    </tr>
                </table>
            """.trimIndent()

            "champion_gold" -> """
                <div style="font-size: 18pt; font-weight: 900; color: #ffd700; margin: 4px 0; letter-spacing: 3px;">🏆 TOURNAMENT VICTORY DIPLOMA 🏆</div>
                <div style="font-size: 9pt; color: #fde047; letter-spacing: 2px; margin-bottom: 6px;">KYRGYZ REPUBLIC TAEKWONDO CHAMPIONSHIP</div>
                <div class="anime-ribbon" style="border-color: #ffd700; background: linear-gradient(90deg, transparent, #b45309, transparent);">
                    <h1 class="diploma-title" style="color: #ffd700; text-shadow: 0 0 25px #ffd700;">ДИПЛОМ ПОБЕДИТЕЛЯ</h1>
                    <div class="diploma-sub">$categorySub</div>
                </div>
                <div class="presentation-text">За выдающуюся победу, тактическое мастерство и волю в финале награждается:</div>
                <div class="student-name-box" style="border-color: #ffd700; box-shadow: 0 0 30px rgba(255, 215, 0, 0.6); background: linear-gradient(135deg, rgba(180, 83, 9, 0.8), rgba(15, 23, 42, 0.9));">
                    <div class="student-name" style="color: #ffd700;">🥇 $studentName 🥇</div>
                </div>
                <div class="citation-body">$citationText</div>
                <div class="award-badge-box" style="background: linear-gradient(90deg, #b45309, #d97706, #b45309); border-color: #fef08a; box-shadow: 0 6px 20px rgba(217, 119, 6, 0.7);">
                    <div class="award-badge-text">🏆 ЗАВОЕВАНО: $awardTitle 🏆</div>
                </div>
                ${if (extraParam1.isNotBlank()) "<div style='font-size: 11pt; color: #fde047; font-weight: bold; margin-bottom: 6px;'>Весовая категория / Дивизион: $extraParam1</div>" else ""}
            """.trimIndent()

            "taekwondo_spirit" -> """
                <div style="font-size: 20pt; font-weight: 900; color: #ff4500; margin: 4px 0; letter-spacing: 4px;">백 절 불 굴 (Непоколебимый Дух)</div>
                <div style="font-size: 9pt; color: #fca5a5; letter-spacing: 2px; margin-bottom: 6px;">INDOMITABLE WARRIOR SPIRIT OF TAEKWONDO</div>
                <div class="anime-ribbon" style="border-color: #ff4500; background: linear-gradient(90deg, transparent, #991b1b, transparent);">
                    <h1 class="diploma-title" style="color: #ffffff; text-shadow: 0 0 25px #ff4500;">ГРАМОТА «ЗА ВОЛЮ К ПОБЕДЕ»</h1>
                    <div class="diploma-sub">ОСОБАЯ НАГРАДА ЗА МУЖЕСТВО И ХАРАКТЕР</div>
                </div>
                <div class="presentation-text">За несгибаемый боевой дух, преодоление трудностей и преданность пути воина:</div>
                <div class="student-name-box" style="border-color: #ff4500; box-shadow: 0 0 30px rgba(255, 69, 0, 0.5); background: linear-gradient(135deg, rgba(153, 27, 27, 0.8), rgba(15, 23, 42, 0.9));">
                    <div class="student-name" style="color: #ff8a65;">🔥 $studentName 🔥</div>
                </div>
                <div class="citation-body">$citationText</div>
                <div class="award-badge-box" style="background: linear-gradient(90deg, #991b1b, #dc2626, #991b1b); border-color: #fca5a5; box-shadow: 0 6px 20px rgba(220, 38, 38, 0.6);">
                    <div class="award-badge-text">🛡️ НОМИНАЦИЯ: $awardTitle 🛡️</div>
                </div>
            """.trimIndent()

            else -> """
                <div style="font-size: 18pt; font-weight: 900; color: #e879f9; margin: 4px 0; letter-spacing: 3px;">⭐ YMYT TEAM HALL OF FAME ⭐</div>
                <div style="font-size: 9pt; color: #f0abfc; letter-spacing: 2px; margin-bottom: 6px;">TOP 1% CLUB PRIDE & DEDICATION</div>
                <div class="anime-ribbon" style="border-color: #d946ef; background: linear-gradient(90deg, transparent, #4c1d95, transparent);">
                    <h1 class="diploma-title" style="color: #f0abfc; text-shadow: 0 0 25px #d946ef;">ЛУЧШИЙ СПОРТСМЕН МЕСЯЦА</h1>
                    <div class="diploma-sub">ГОРДОСТЬ КЛУБА И ПРИМЕР ДЛЯ ВСЕХ ВОСПИТАННИКОВ</div>
                </div>
                <div class="presentation-text">За 100% дисциплину, примерное поведение и выдающееся трудолюбие:</div>
                <div class="student-name-box" style="border-color: #d946ef; box-shadow: 0 0 30px rgba(217, 70, 239, 0.5); background: linear-gradient(135deg, rgba(76, 29, 149, 0.8), rgba(15, 23, 42, 0.9));">
                    <div class="student-name" style="color: #f0abfc;">⭐ $studentName ⭐</div>
                </div>
                <div class="citation-body">$citationText</div>
                <div class="award-badge-box" style="background: linear-gradient(90deg, #4c1d95, #7c3aed, #4c1d95); border-color: #e879f9; box-shadow: 0 6px 20px rgba(124, 58, 237, 0.6);">
                    <div class="award-badge-text">🌟 СТАТУС: $awardTitle 🌟</div>
                </div>
            """.trimIndent()
        }
        return """
<!DOCTYPE html>
<html xmlns:o='urn:schemas-microsoft-com:office:office' xmlns:w='urn:schemas-microsoft-com:office:word' xmlns='http://www.w3.org/TR/REC-html40'>
<head>
<meta charset="utf-8">
<title>Диплом — $studentName — Ymyt Team</title>
<!--[if gte mso 9]>
<xml>
<w:WordDocument>
<w:View>Print</w:View>
<w:Zoom>100</w:Zoom>
<w:DoNotOptimizeForBrowser/>
</xml>
<![endif]-->
<style>
@page Section1 {
    size: 21.0cm 29.7cm; /* Standard A4 */
    margin: 1.0cm;
}
div.Section1 {
    page: Section1;
}
body {
    font-family: 'Segoe UI', 'Helvetica Neue', Arial, sans-serif;
    margin: 0;
    padding: 0;
    background: #0b1120;
    color: #ffffff;
    -webkit-print-color-adjust: exact;
    print-color-adjust: exact;
}
.cert-container {
    box-sizing: border-box;
    width: 100%;
    min-height: 27.0cm;
    background: linear-gradient(145deg, #090e1a 0%, #111c35 50%, #060913 100%);
    border: 8px solid $themeColorHex;
    border-radius: 20px;
    padding: 20px 24px;
    position: relative;
    box-shadow: 0 10px 30px rgba(0,0,0,0.8);
    text-align: center;
}
.cert-inner-frame {
    border: 2px dashed rgba(255, 215, 0, 0.6);
    border-radius: 12px;
    padding: 16px 18px;
    min-height: 25.5cm;
    box-sizing: border-box;
    position: relative;
}
.header-badge {
    display: inline-block;
    background: linear-gradient(90deg, #dc2626, #1d4ed8);
    color: #ffffff;
    font-weight: 900;
    font-size: 10.5pt;
    padding: 5px 16px;
    border-radius: 20px;
    letter-spacing: 2px;
    text-transform: uppercase;
    box-shadow: 0 4px 12px rgba(220, 38, 38, 0.5);
    margin-bottom: 6px;
}
.association-title {
    font-size: 12pt;
    font-weight: 800;
    color: #38bdf8;
    letter-spacing: 2px;
    text-transform: uppercase;
    margin: 3px 0;
}
.club-brand {
    font-size: 28pt;
    font-weight: 900;
    color: $themeColorHex;
    text-shadow: 0 2px 10px rgba(255, 215, 0, 0.4);
    letter-spacing: 3px;
    margin: 2px 0 8px 0;
}
.anime-ribbon {
    background: linear-gradient(90deg, transparent, $themeSecondaryHex, transparent);
    padding: 8px 0;
    margin: 8px 0;
    border-top: 1px solid $themeColorHex;
    border-bottom: 1px solid $themeColorHex;
}
.diploma-title {
    font-size: 26pt;
    font-weight: 900;
    color: #ffffff;
    letter-spacing: 4px;
    text-transform: uppercase;
    text-shadow: 0 0 20px rgba(255, 255, 255, 0.6), 0 0 40px $themeColorHex;
    margin: 0;
}
.diploma-sub {
    font-size: 10pt;
    color: #94a3b8;
    letter-spacing: 2.5px;
    font-weight: bold;
    margin-top: 4px;
}
.presentation-text {
    font-size: 12pt;
    color: #cbd5e1;
    margin: 12px 0 6px 0;
    font-style: italic;
}
.student-name-box {
    display: inline-block;
    background: linear-gradient(135deg, rgba(30, 58, 138, 0.8), rgba(15, 23, 42, 0.9));
    border: 3px solid $themeColorHex;
    border-radius: 16px;
    padding: 10px 32px;
    margin: 8px 0;
    box-shadow: 0 0 25px rgba(255, 215, 0, 0.35);
}
.student-name {
    font-size: 26pt;
    font-weight: 900;
    color: $themeColorHex;
    letter-spacing: 1.5px;
    text-shadow: 0 2px 8px rgba(0,0,0,0.8);
}
.citation-body {
    font-size: 13pt;
    color: #e2e8f0;
    line-height: 1.45;
    max-width: 88%;
    margin: 8px auto;
}
.award-badge-box {
    display: inline-block;
    background: linear-gradient(90deg, #1e3a8a, #dc2626, #1e3a8a);
    border: 2px solid #fef08a;
    border-radius: 30px;
    padding: 8px 24px;
    margin: 10px 0 14px 0;
    box-shadow: 0 6px 20px rgba(220, 38, 38, 0.5);
}
.award-badge-text {
    font-size: 15pt;
    font-weight: 900;
    color: #ffffff;
    letter-spacing: 1.5px;
    text-transform: uppercase;
}
.motto-banner {
    background: rgba(15, 23, 42, 0.7);
    border-left: 4px solid #dc2626;
    border-right: 4px solid #1d4ed8;
    padding: 6px 14px;
    margin: 10px auto;
    width: 85%;
    font-size: 9.5pt;
    color: #38bdf8;
    font-weight: bold;
    letter-spacing: 1px;
}
.footer-table {
    width: 100%;
    margin-top: 20px;
    border-collapse: collapse;
}
.footer-table td {
    vertical-align: middle;
    border: none;
}
.footer-master {
    text-align: left;
    font-size: 9.5pt;
    color: #ffffff;
    line-height: 1.4;
}
.footer-coach {
    text-align: right;
    font-size: 9.5pt;
    color: #ffffff;
    line-height: 1.4;
}
.seal-anime-gold {
    width: 90px;
    height: 90px;
    border-radius: 50%;
    border: 3px solid $themeColorHex;
    background: radial-gradient(circle, #dc2626 0%, #1e3a8a 70%, #0a1128 100%);
    box-shadow: 0 0 15px rgba(220, 38, 38, 0.8);
    display: inline-block;
    line-height: 24px;
    padding-top: 18px;
    text-align: center;
    color: #ffffff;
    font-size: 8.5pt;
    font-weight: 900;
    box-sizing: border-box;
    text-shadow: 0 1px 4px rgba(0,0,0,0.8);
}
</style>
</head>
<body>
<div class="Section1">
    <div class="cert-container">
        <div class="cert-inner-frame">
            <div class="header-badge">⭐ WORLD TAEKWONDO KYRGYZSTAN • WT KUKKIWON ⭐</div>
            <div class="association-title">При WT Taekwondo Association of Tokmok city</div>
            <div class="club-brand">Ymyt Team</div>

            ${if (studentPhotoUri.isNotBlank()) """
            <div style="margin: 10px auto; display: inline-block; border: 3px solid $themeColorHex; border-radius: 12px; padding: 4px; background: #0f172a; box-shadow: 0 4px 15px rgba(0,0,0,0.5);">
                <img src="$studentPhotoUri" style="width: 85px; height: 105px; object-fit: cover; border-radius: 8px;" alt="Спортсмен" />
            </div>
            """ else """
            <div style="margin: 6px auto; display: inline-block; border: 2px dashed #64748b; border-radius: 12px; padding: 6px 14px; background: rgba(15,23,42,0.6); color: #94a3b8; font-size: 9pt;">
                📷 Место для фотографии спортсмена Ymyt Team
            </div>
            """}

            $specificContentHtml

            <div class="motto-banner">
                «Пять принципов Тхэквондо: Учтивость (예의), Честность (염치), Настойчивость (인내), Самообладание (극기), Непоколебимый дух (백절불굴)»
            </div>

            <table class="footer-table">
                <tr>
                    <td style="width: 38%;" class="footer-master">
                        <span style="color: #94a3b8; font-size: 8.5pt;">Председатель экзаменационной комиссии:</span><br>
                        <strong style="font-size: 11pt; color: #ffd700;">$masterName</strong><br>
                        <span style="font-size: 8pt; color: #38bdf8;">✓ Заверено личной подписью мастера</span><br>
                        <span style="font-size: 7.5pt; color: #94a3b8;">📅 $date • 📍 $city</span>
                    </td>
                    <td style="width: 24%; text-align: center;">
                        <div class="seal-anime-gold">
                            YMYT TEAM<br>★ TOKMOK ★<br>OFFICIAL
                        </div>
                        <div style="font-size: 7.5pt; color: #94a3b8; margin-top: 4px;">№ $serialNumber</div>
                    </td>
                    <td style="width: 38%;" class="footer-coach">
                        <span style="color: #94a3b8; font-size: 8.5pt;">Тренер:</span><br>
                        <strong style="font-size: 11pt; color: #ffffff;">$coachName</strong><br>
                        <span style="font-size: 8pt; color: #94a3b8;">(WT Taekwondo Tokmok)</span><br>
                        <span style="font-size: 7.5pt; color: #10b981; font-weight: bold;">✓ Зарегистрировано в базе Ymyt Team</span>
                    </td>
                </tr>
            </table>
        </div>
    </div>
</div>
</body>
</html>
        """.trimIndent()
    }

    /**
     * Saves the A4 Protocol to a Microsoft Word-compatible (.doc) file in app cache
     */
    fun saveWordDocument(context: Context, htmlContent: String, fileName: String = "Protokol_Attestacii_YMYT.doc"): File {
        val file = File(context.cacheDir, fileName)
        FileOutputStream(file).use { out ->
            out.write(htmlContent.toByteArray(Charsets.UTF_8))
        }
        return file
    }

    /**
     * Opens the Word file directly in Microsoft Word, WPS Office or Google Docs
     */
    fun openWordDocument(context: Context, file: File) {
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/msword")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Открыть протокол в Word"))
        } catch (e: Exception) {
            Toast.makeText(context, "Файл сохранен: ${file.name}. Для просмотра установите Microsoft Word или WPS Office.", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Shares the Word (.doc) file via WhatsApp, Telegram, Email, Drive
     */
    fun shareWordDocument(context: Context, file: File, subject: String = "Аттестационный протокол Word A4 — YMYT Club") {
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/msword"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, "🥋 Официальный аттестационный протокол сдачи экзамена на пояса (Клуб Тхэквондо WT «YMYT», формат листа А4 для Word).")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Поделиться файлом Word (A4)"))
        } catch (e: Exception) {
            Toast.makeText(context, "Не удалось отправить файл: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Prints the document directly to a printer or generates an A4 PDF via Android Print Framework
     */
    fun printA4Document(context: Context, htmlContent: String, jobName: String = "Аттестационный_протокол_YMYT") {
        try {
            val webView = WebView(context)
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    val printAdapter = webView.createPrintDocumentAdapter(jobName)
                    val printAttributes = PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .setResolution(PrintAttributes.Resolution("res_a4", "A4_300dpi", 300, 300))
                        .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                        .build()
                    printManager?.print(jobName, printAdapter, printAttributes)
                }
            }
            webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
        } catch (e: Exception) {
            Toast.makeText(context, "Печать: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}

// =========================================================================
// 2. TRAINING SHARE HELPER (WhatsApp & Session Summaries)
// =========================================================================
object TrainingShareHelper {

    fun shareTrainingSessionSummary(
        context: Context,
        date: String,
        presentCount: Int,
        totalCount: Int,
        plan: TrainingPlanEntity?,
        notes: String
    ) {
        val totalMinutes = plan?.let { it.warmup + it.stretching + it.technique + it.poomsae + it.sparring + it.strength + it.cooldown } ?: 90
        val behavioralFocus = if (!plan?.behavioralPrinciple.isNullOrBlank()) plan?.behavioralPrinciple else "Этикет (예의) и Самодисциплина"
        val pillarsFocus = if (!plan?.focusPillars.isNullOrBlank()) plan?.focusPillars else "Step, Апаль и выход из клинча"
        val homeworkNotes = if (notes.isNotBlank()) notes else "Отработка ударов передней ноги 3х20, шпагат 3 мин, повторение терминов"

        val message = """
🥋 *ОТЧЕТ ПО ТРЕНИРОВКЕ — YMYT CLUB* 🥋
📍 Клуб Тхэквондо WT • Токмок
📅 Дата: $date

👥 *Посещаемость:* $presentCount из $totalCount спортсменов присутствовали
⏱ *Длительность:* $totalMinutes минут

🌱 *Воспитательный фокус:*
$behavioralFocus

🏆 *Технико-тактические столпы WT:*
$pillarsFocus

🏠 *Домашнее задание для спортсменов:*
$homeworkNotes

🙏 _Сабомним благодарит родителей за поддержку и дисциплину спортсменов!_
        """.trimIndent()

        openWhatsApp(context, message)
    }

    fun shareTrainingPlan(
        context: Context,
        date: String,
        plan: TrainingPlanEntity,
        coachName: String
    ) {
        val totalMinutes = plan.warmup + plan.stretching + plan.technique + plan.poomsae + plan.sparring + plan.strength + plan.cooldown
        val behavioral = if (plan.behavioralPrinciple.isNotBlank()) plan.behavioralPrinciple else "Этикет и уважение"
        val pillars = if (plan.focusPillars.isNotBlank()) plan.focusPillars else "Step, Апаль, Клинч"
        val notes = if (plan.notes.isNotBlank()) plan.notes else "Полная экипировка, добок, вода и боевой настрой!"

        val message = """
🥋 *ПЛАН ТРЕНИРОВКИ — YMYT CLUB* 🥋
📍 Токмок • Тхэквондо WT
📅 Дата занятия: $date
⏱ Общая длительность: $totalMinutes минут

📋 *Структура нагрузки:*
• Разминка: ${plan.warmup} мин
• Растяжка: ${plan.stretching} мин
• Техника (Кибок): ${plan.technique} мин
• Пумсэ: ${plan.poomsae} мин
• Керуги (Спарринги): ${plan.sparring} мин
• Силовая часть: ${plan.strength} мин
• Заминка: ${plan.cooldown} мин

🌱 *Воспитательный фокус:*
$behavioral

🏆 *Столпы Чемпиона WT:*
$pillars

📝 *Задание и примечания:*
$notes

👤 $coachName
        """.trimIndent()

        openWhatsApp(context, message)
    }

    fun shareExamProtocol(
        context: Context,
        students: List<StudentEntity>,
        examDate: String
    ) {
        val message = StringBuilder()
        message.append("🥋 *АТТЕСТАЦИОННАЯ ВЕДОМОСТЬ НА ПОЯС — YMYT CLUB* 🥋\n")
        message.append("📅 Дата аттестации: $examDate\n")
        message.append("📍 Токмок, Кыргызстан\n\n")
        message.append("📋 *Список кандидатов:*\n")

        students.forEachIndexed { index, s ->
            message.append("${index + 1}. *${s.name}* (${s.belt})\n")
            message.append("   • Оценка: 5.0 ⭐ | Допуск: Рекомендован(а)\n")
        }

        message.append("\n✅ Все нормативы (Пумсэ, Кибок, Керуги, Теория) приняты экзаменационной комиссией.")

        openWhatsApp(context, message.toString())
    }

    private fun openWhatsApp(context: Context, text: String) {
        try {
            val url = "https://api.whatsapp.com/send?text=" + java.net.URLEncoder.encode(text, "UTF-8")
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, text)
                type = "text/plain"
            }
            context.startActivity(Intent.createChooser(sendIntent, "Поделиться отчетом"))
        }
    }
}

// =========================================================================
// 3. DIALOG: POST-EXAM EVALUATION SUCCESS & WORD A4 EXPORT
// =========================================================================
@Composable
fun PostExamSuccessDialog(
    studentName: String,
    toBelt: String,
    isPassed: Boolean,
    techniqueGrade: String,
    sparringGrade: String,
    physicalGrade: String,
    disciplineGrade: String,
    onOpenWordProtocol: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .padding(16.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            border = BorderStroke(1.5.dp, if (isPassed) Color(0xFF16A34A) else Color(0xFFDC2626))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Icon Header
                Surface(
                    shape = CircleShape,
                    color = if (isPassed) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                    modifier = Modifier.size(60.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPassed) Icons.Default.CheckCircle else Icons.Default.Cancel,
                            contentDescription = null,
                            tint = if (isPassed) Color(0xFF16A34A) else Color(0xFFDC2626),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isPassed) "Оценка успешно выставлена! 🥋" else "Результат аттестации сохранен",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "$studentName • Переход на $toBelt",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E3A8A),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Grades mini summary
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Пумсэ", fontSize = 10.sp, color = Color.Gray)
                            Text(techniqueGrade, fontWeight = FontWeight.Black, fontSize = 15.sp, color = Color(0xFF1E3A8A))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Спарринг", fontSize = 10.sp, color = Color.Gray)
                            Text(sparringGrade, fontWeight = FontWeight.Black, fontSize = 15.sp, color = Color(0xFF1E3A8A))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Физподг.", fontSize = 10.sp, color = Color.Gray)
                            Text(physicalGrade, fontWeight = FontWeight.Black, fontSize = 15.sp, color = Color(0xFF1E3A8A))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Этикет", fontSize = 10.sp, color = Color.Gray)
                            Text(disciplineGrade, fontWeight = FontWeight.Black, fontSize = 15.sp, color = Color(0xFF1E3A8A))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // MAIN ACTION BUTTON: GENERATE WORD A4 PROTOCOL
                Button(
                    onClick = {
                        onDismiss()
                        onOpenWordProtocol()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Открыть общий файл Word (лист А4) 📄", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Text("Оценить следующего спортсмена 🥋", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// =========================================================================
// 4. FULL SCREEN / DIALOG: WORD A4 PROTOCOL VIEWER & EXPORTER
// =========================================================================
@Composable
fun BeltExamProtocolDialog(
    students: List<StudentEntity>,
    exams: List<ExamEntity> = emptyList(),
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var selectedBeltFilter by remember { mutableStateOf("Все") }

    val todayDateStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    val todayRussianDate = remember {
        try {
            val formatter = SimpleDateFormat("dd MMMM yyyy г.", Locale("ru"))
            formatter.format(Date())
        } catch (e: Exception) {
            todayDateStr
        }
    }

    val filteredExams = remember(exams, selectedBeltFilter) {
        if (selectedBeltFilter == "Все") exams else exams.filter { it.toBelt.contains(selectedBeltFilter, ignoreCase = true) || it.fromBelt.contains(selectedBeltFilter, ignoreCase = true) }
    }

    val filteredStudents = remember(students, selectedBeltFilter) {
        if (selectedBeltFilter == "Все") students else students.filter { it.belt.contains(selectedBeltFilter, ignoreCase = true) }
    }

    val htmlDoc = remember(filteredExams, filteredStudents, selectedBeltFilter) {
        WordExamProtocolHelper.generateA4ProtocolHtml(
            context = context,
            exams = filteredExams,
            students = filteredStudents,
            examDate = todayDateStr
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.5.dp, Color(0xFF1E3A8A))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                // TOP BAR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF1E3A8A),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Description, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Общий протокол экзамена Word (А4)", fontWeight = FontWeight.Black, fontSize = 15.sp, color = MaterialTheme.colorScheme.onBackground)
                            Text("Официальная аттестационная ведомость WT Kukkiwon", fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // EXPORT ACTION BUTTONS BAR
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // OPEN IN MS WORD
                        Button(
                            onClick = {
                                val wordFile = WordExamProtocolHelper.saveWordDocument(context, htmlDoc)
                                WordExamProtocolHelper.openWordDocument(context, wordFile)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.FileOpen, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("В Word (.doc) 📄", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        // PRINT A4 / PDF
                        Button(
                            onClick = {
                                WordExamProtocolHelper.printA4Document(context, htmlDoc)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Печать А4 🖨️", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        // SHARE FILE
                        Button(
                            onClick = {
                                val wordFile = WordExamProtocolHelper.saveWordDocument(context, htmlDoc)
                                WordExamProtocolHelper.shareWordDocument(context, wordFile)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Отправить 📤", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // BELT FILTER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Все", "Белый", "Жёлтый", "Зелёный", "Синий", "Красный").forEach { belt ->
                        FilterChip(
                            selected = selectedBeltFilter == belt,
                            onClick = { selectedBeltFilter = belt },
                            label = { Text(belt, fontSize = 10.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // A4 PAPER VISUAL PREVIEW CONTAINER
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(8.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        // A4 Sheet Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🥋", fontSize = 28.sp)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("WORLD TAEKWONDO WT", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                                Text("КЛУБ ТХЭКВОНДО «YMYT»", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFF1E3A8A))
                                Text("ОФИЦИАЛЬНЫЙ АТТЕСТАЦИОННЫЙ ПРОТОКОЛ (ЛИСТ А4)", fontSize = 9.sp, color = Color(0xFF475569), fontWeight = FontWeight.Bold)
                            }
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(1.dp, Color(0xFF1E3A8A)),
                                color = Color(0xFFEFF6FF)
                            ) {
                                Text("A4 DOC", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A), modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                            }
                        }

                        Divider(color = Color(0xFF1E3A8A), thickness = 2.dp, modifier = Modifier.padding(vertical = 6.dp))

                        // Info strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1F5F9), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Дата: $todayRussianDate", fontSize = 9.sp, color = Color(0xFF334155), fontWeight = FontWeight.Bold)
                            Text("г. Токмок, СК «YMYT»", fontSize = 9.sp, color = Color(0xFF334155))
                            Text("Комиссия: Сабомним", fontSize = 9.sp, color = Color(0xFF334155), fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Table header
                        Surface(
                            color = Color(0xFF1E3A8A),
                            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("№", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(20.dp))
                                Text("Ф.И.О. Спортсмена", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(2f))
                                Text("С пояса", color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text("На пояс", color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text("Оценки (П/С/Ф/Э)", color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.3f))
                                Text("Решение", color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.1f))
                            }
                        }

                        // Table rows
                        val rowsData = if (filteredExams.isNotEmpty()) {
                            filteredExams.mapIndexed { idx, ex ->
                                val st = students.find { it.id == ex.studentId }
                                Triple(
                                    "${idx + 1}",
                                    st?.name ?: "Спортсмен #${ex.studentId}",
                                    "${ex.fromBelt} ➔ ${ex.toBelt} | ${ex.techniqueGrade}/${ex.sparringGrade}/${ex.physicalGrade}/${ex.disciplineGrade} | ${if (ex.isPassed) "СДАЛ" else "НЕ СДАЛ"}"
                                )
                            }
                        } else {
                            filteredStudents.mapIndexed { idx, st ->
                                Triple(
                                    "${idx + 1}",
                                    st.name,
                                    "${st.belt} ➔ След. гып | A/A/A/A | АТТЕСТОВАН"
                                )
                            }
                        }

                        rowsData.forEachIndexed { index, (num, name, details) ->
                            val parts = details.split(" | ")
                            val beltTransfer = parts.getOrNull(0) ?: ""
                            val grades = parts.getOrNull(1) ?: ""
                            val status = parts.getOrNull(2) ?: ""

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (index % 2 == 0) Color.White else Color(0xFFF8FAFC))
                                    .border(0.5.dp, Color(0xFFE2E8F0))
                                    .padding(horizontal = 6.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(num, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), modifier = Modifier.width(20.dp))
                                Text(name, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), modifier = Modifier.weight(2f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(beltTransfer.split(" ➔ ").getOrNull(0) ?: "—", fontSize = 8.5.sp, color = Color(0xFF475569), modifier = Modifier.weight(1f))
                                Text(beltTransfer.split(" ➔ ").getOrNull(1) ?: "—", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A), modifier = Modifier.weight(1f))
                                Text(grades, fontSize = 8.5.sp, fontWeight = FontWeight.Medium, color = Color(0xFF0F172A), modifier = Modifier.weight(1.3f))
                                Surface(
                                    color = if (status.contains("СДАЛ") || status.contains("АТТЕСТОВАН")) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                                    shape = RoundedCornerShape(3.dp),
                                    modifier = Modifier.weight(1.1f)
                                ) {
                                    Text(
                                        text = status,
                                        color = if (status.contains("СДАЛ") || status.contains("АТТЕСТОВАН")) Color(0xFF15803D) else Color(0xFFB91C1C),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Signatures area
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text("Председатель комиссии: ____________ / Сабомним", fontSize = 8.5.sp, color = Color(0xFF334155))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Члены комиссии: ____________________ / Тренерский состав", fontSize = 8.5.sp, color = Color(0xFF334155))
                            }
                            Surface(
                                shape = CircleShape,
                                border = BorderStroke(1.dp, Color(0xFF94A3B8)),
                                modifier = Modifier.size(50.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("М. П.", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // BOTTOM ACTION ROW
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            val textSummary = "🥋 Аттестационный протокол экзамена YMYT CLUB ($todayRussianDate):\n" +
                                    (if (filteredExams.isNotEmpty()) {
                                        filteredExams.joinToString("\n") { ex ->
                                            val st = students.find { it.id == ex.studentId }
                                            "• ${st?.name ?: "Спортсмен"}: ${ex.fromBelt} ➔ ${ex.toBelt} (${if (ex.isPassed) "СДАЛ" else "НЕ СДАЛ"})"
                                        }
                                    } else {
                                        filteredStudents.joinToString("\n") { "• ${it.name} (${it.belt}) — АТТЕСТОВАН" }
                                    })
                            clipboardManager.setText(AnnotatedString(textSummary))
                            Toast.makeText(context, "Текст протокола скопирован в буфер!", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Копировать текст", fontSize = 11.sp)
                    }

                    Button(
                        onClick = {
                            TrainingShareHelper.shareExamProtocol(context, filteredStudents, todayRussianDate)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("В WhatsApp 📲", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
