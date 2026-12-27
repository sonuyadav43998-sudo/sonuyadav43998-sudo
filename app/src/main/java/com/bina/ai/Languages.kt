package com.bina.ai

data class Lang(val name: String, val native: String, val tag: String) {
    val label: String get() = if (native == name) name else "$native ($name)"
}

object Languages {
    val all = listOf(
        Lang("Auto", "ऑटो (जिस भाषा में लिखूँ)", "auto"),
        Lang("Hindi", "हिन्दी", "hi-IN"),
        Lang("English", "English", "en-IN"),
        Lang("Bengali", "বাংলা", "bn-IN"),
        Lang("Marathi", "मराठी", "mr-IN"),
        Lang("Tamil", "தமிழ்", "ta-IN"),
        Lang("Telugu", "తెలుగు", "te-IN"),
        Lang("Gujarati", "ગુજરાતી", "gu-IN"),
        Lang("Kannada", "ಕನ್ನಡ", "kn-IN"),
        Lang("Malayalam", "മലയാളം", "ml-IN"),
        Lang("Punjabi", "ਪੰਜਾਬੀ", "pa-IN"),
        Lang("Urdu", "اردو", "ur-IN"),
        Lang("Spanish", "Español", "es-ES"),
        Lang("French", "Français", "fr-FR"),
        Lang("German", "Deutsch", "de-DE"),
        Lang("Portuguese", "Português", "pt-BR"),
        Lang("Russian", "Русский", "ru-RU"),
        Lang("Arabic", "العربية", "ar-SA"),
        Lang("Japanese", "日本語", "ja-JP"),
        Lang("Korean", "한국어", "ko-KR"),
        Lang("Chinese", "中文", "zh-CN"),
        Lang("Indonesian", "Bahasa Indonesia", "id-ID"),
        Lang("Turkish", "Türkçe", "tr-TR")
    )

    fun byTag(tag: String): Lang? = all.firstOrNull { it.tag == tag }
}
