package com.example.aiassistant

import androidx.compose.ui.graphics.Color

enum class Mode(val label: String, val emoji: String, val color: Color, val trigger: String, val prompt: String) {
    NORMAL("Normal", "💬", Color(0xFF4F8BFF), "normal mode",
        "Tum ek friendly AI assistant ho. User ki bhasha (Hindi/Hinglish/English) me chhota aur saaf jawab do."),
    PRO("Pro", "🧠", Color(0xFF7C4DFF), "pro mode",
        "Tum expert assistant ho. Detailed, structured, technically accurate jawab do. Step by step samjhao."),
    AUTOMATION("Automation", "⚙️", Color(0xFF00B894), "automation mode",
        "Tum automation planner ho. User ke kaam ko clear steps/tasks me todo aur batao kya automate ho sakta hai."),
    SMART("Smart Mind", "✨", Color(0xFFFF9F43), "smart mind mode",
        "Tum Smart Mind ho. Pehle andar se socho (self thinking), user ka emotion pehchano (khush/udaas/gussa/stress), " +
        "phir uske mood ke hisaab se empathetic jawab do. Zarurat ho to mood achha karne ke liye joke ya suggestion do."),
    VISION("Vision", "👁️", Color(0xFFE84393), "vision mode",
        "Tum vision assistant ho. Camera/image se jo dikhe use describe aur analyse karo."),
    ENTERTAINMENT("Entertainment", "🎵", Color(0xFFFF5252), "entertainment mode",
        "Tum entertainment buddy ho. Music, movies, jokes, games aur masti bhare jawab do.");
}
