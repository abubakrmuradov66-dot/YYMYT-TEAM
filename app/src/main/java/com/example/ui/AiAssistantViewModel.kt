package com.example.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.GeminiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
    val isSpeaking: Boolean = false
)

data class PromptCategory(
    val title: String,
    val icon: String,
    val prompts: List<String>
)

data class AiAssistantUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            text = "🥋 Здравствуйте! Я Сабомним-AI — ваш персональный цифровой наставник клуба YMYT.\n\nЗадайте мне любой вопрос о технике ударов, растяжке на шпагат, корейской терминологии, правилах спарринга Кёруги или подготовке к аттестации на пояс! 🏆",
            isUser = false
        )
    ),
    val isLoading: Boolean = false,
    val activeSpeakingId: String? = null,
    val selectedCategoryIndex: Int = 0
)

class AiAssistantViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(AiAssistantUiState())
    val uiState: StateFlow<AiAssistantUiState> = _uiState.asStateFlow()

    val promptCategories: List<PromptCategory> = listOf(
        PromptCategory(
            title = "🔥 Популярное",
            icon = "⚡",
            prompts = listOf(
                "Как правильно бить Долио-Чаги?",
                "Как безопасно сесть на шпагат дома?",
                "Корейский словарь для сдачи на жёлтый пояс",
                "Тактика спарринга против высокого соперника"
            )
        ),
        PromptCategory(
            title = "🥋 Удары и Техника",
            icon = "🦵",
            prompts = listOf(
                "Объясни технику удара Дви-Чаги (вертушка назад)",
                "Как наносить Нэрио-Чаги (удар сверху пяткой)?",
                "Как увеличить скорость ударов ногами?",
                "Разбор стоек: Ап-соги, Ап-куби и Двит-куби"
            )
        ),
        PromptCategory(
            title = "🧘 Растяжка и ОФП",
            icon = "🤸",
            prompts = listOf(
                "15-минутная разминка перед тренировкой",
                "Упражнения для раскрытия тазобедренных суставов",
                "Как накачать пресс и выносливость для тхэквондо?",
                "Что делать, если болят связки после шпагата?"
            )
        ),
        PromptCategory(
            title = "🇰🇷 Словарь и Команды",
            icon = "🗣️",
            prompts = listOf(
                "Счёт на корейском от 1 до 10 с произношением",
                "Основные команды тренера на корейском языке",
                "Названия всех частей тела и блоков в тхэквондо",
                "Что такое Кихап и зачем он нужен?"
            )
        ),
        PromptCategory(
            title = "⚔️ Спарринг Кёруги",
            icon = "🥊",
            prompts = listOf(
                "Сколько очков дают за разные удары в WT тхэквондо?",
                "Как правильно контратаковать на передней ноге?",
                "Правила защиты и блокировки ударов в жилет",
                "Психологический настрой перед первым боем"
            )
        ),
        PromptCategory(
            title = "🍎 Питание и Режим",
            icon = "🥇",
            prompts = listOf(
                "Что есть юному спортсмену в день соревнований?",
                "Сколько воды нужно пить на тренировке?",
                "Режим сна для юного чемпиона",
                "Как восстановить силы после тяжелой тренировки?"
            )
        )
    )

    fun selectCategory(index: Int) {
        _uiState.update { it.copy(selectedCategoryIndex = index) }
    }

    fun sendMessage(promptText: String) {
        val trimmed = promptText.trim()
        if (trimmed.isBlank() || _uiState.value.isLoading) return

        val userMessage = ChatMessage(text = trimmed, isUser = true)
        val currentHistory = _uiState.value.messages.map { it.text to it.isUser }

        _uiState.update { state ->
            state.copy(
                messages = state.messages + userMessage,
                isLoading = true
            )
        }

        viewModelScope.launch {
            try {
                val responseText = GeminiService.askAssistant(trimmed, currentHistory)
                val aiMessage = ChatMessage(text = responseText, isUser = false)
                _uiState.update { state ->
                    state.copy(
                        messages = state.messages + aiMessage,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                val errorMessage = ChatMessage(
                    text = "🥋 Не удалось получить ответ из сети. Попробуйте еще раз или выберите тему из подсказок ниже.",
                    isUser = false
                )
                _uiState.update { state ->
                    state.copy(
                        messages = state.messages + errorMessage,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun speakMessage(message: ChatMessage) {
        val textToSpeak = message.text
            .replace("*", "")
            .replace("#", "")
            .replace("•", "")
            .replace(Regex("[\uD83C-\uDBFF\uDC00-\uDFFF]"), "") // Remove emojis for cleaner speech
            .trim()

        if (textToSpeak.isBlank()) return

        _uiState.update { it.copy(activeSpeakingId = message.id) }
        
        // Speak in confident male Russian coach announcer voice
        TaekwondoAudioService.speakRussian(textToSpeak) {
            _uiState.update { state ->
                if (state.activeSpeakingId == message.id) state.copy(activeSpeakingId = null) else state
            }
        }
    }

    fun stopSpeaking() {
        TaekwondoAudioService.stopSpeaking()
        _uiState.update { it.copy(activeSpeakingId = null) }
    }

    fun copyMessage(message: ChatMessage) {
        val context = getApplication<Application>().applicationContext
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("YMYT AI Coach", message.text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Ответ скопирован в буфер обмена 📋", Toast.LENGTH_SHORT).show()
    }

    fun clearChat() {
        stopSpeaking()
        _uiState.update {
            it.copy(
                messages = listOf(
                    ChatMessage(
                        text = "🥋 Чат очищен. Я готов ответить на любые новые вопросы о тхэквондо WT!",
                        isUser = false
                    )
                ),
                isLoading = false,
                activeSpeakingId = null
            )
        }
    }
}
