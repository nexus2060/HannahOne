package com.example.hannahone.ui.localization

import com.example.hannahone.ui.settings.AppLanguage

object AppStrings {
    private val en = mapOf(
        "select_exp" to "Select an experience to get started",
        "random_wheel" to "Random Wheel",
        "random_wheel_desc" to "Elimination alphabet wheel. Select characters and eliminate them one by one.",
        "scoreboard" to "Score Board",
        "scoreboard_desc" to "Track scores for players. Custom theme colors and instant increment/decrement controls.",
        "footer_text" to "v1.0.0 • Designed with Material 3",
        "settings" to "Settings",
        "app_language" to "App Language",
        "select_lang" to "Select Language",
        "english" to "English",
        "thai" to "Thai",
        "lang_desc" to "Choose your preferred language for the entire app.",
        "wheel_title" to "Random Elimination Wheel",
        "english_set" to "English (A-Z)",
        "thai_set" to "Thai (ก-ฮ)",
        "spin_wheel" to "SPIN WHEEL",
        "spinning" to "Spinning...",
        "active_pool" to "Active Pool: %d / %d letters remaining",
        "eliminate" to "Eliminate",
        "keep" to "Keep Letter",
        "selected_letter" to "Selected Letter",
        "eliminate_prompt" to "Would you like to remove '%s' from the active pool?",
        "or_spin_again" to "Or spin again to select another letter.",
        "no_players" to "No players added yet.",
        "add_player_prompt" to "Tap the '+' button below to add your first player and customize their theme color.",
        "add_new_player" to "Add New Player",
        "player_name" to "Player Name",
        "select_theme_color" to "Select Theme Color",
        "add_player" to "Add Player",
        "cancel" to "Cancel",
        "reset_scores" to "Reset Scores",
        "clear_board" to "Clear Board",
        "selected" to "Selected",
        "back" to "Back",
        "theme_setting" to "Theme Mode",
        "dark_mode" to "Dark Mode",
        "light_mode" to "Light Mode",
        "system_default" to "System Default",
        "theme_desc" to "Select the app display appearance mode."
    )

    private val th = mapOf(
        "select_exp" to "เลือกประสบการณ์เพื่อเริ่มต้นใช้งาน",
        "random_wheel" to "วงล้อสุ่ม",
        "random_wheel_desc" to "วงล้อตัวอักษรแบบคัดออก เลือกชุดตัวอักษรแล้วกำจัดทีละตัว",
        "scoreboard" to "กระดานคะแนน",
        "scoreboard_desc" to "บันทึกคะแนนสำหรับผู้เล่น ปรับแต่งสีธีมพร้อมปุ่มเพิ่มลดคะแนนทันใจ",
        "footer_text" to "v1.0.0 • ออกแบบด้วย Material 3",
        "settings" to "การตั้งค่า",
        "app_language" to "ภาษาของแอป",
        "select_lang" to "เลือกภาษา",
        "english" to "English",
        "thai" to "ไทย",
        "lang_desc" to "เลือกภาษาที่คุณต้องการสำหรับทั้งแอปพลิเคชัน",
        "wheel_title" to "วงล้อสุ่มอักษรแบบคัดออก",
        "english_set" to "อังกฤษ (A-Z)",
        "thai_set" to "ไทย (ก-ฮ)",
        "spin_wheel" to "หมุนวงล้อ",
        "spinning" to "กำลังหมุน...",
        "active_pool" to "เหลือตัวอักษรในวงล้อ: %d / %d ตัว",
        "eliminate" to "คัดออก",
        "keep" to "เก็บไว้",
        "selected_letter" to "ตัวอักษรที่สุ่มได้",
        "eliminate_prompt" to "คุณต้องการนำตัวอักษร '%s' ออกจากวงล้อสุ่มหรือไม่?",
        "or_spin_again" to "หรือหมุนวงล้อใหม่อีกครั้งเพื่อสุ่มตัวอื่น",
        "no_players" to "ยังไม่ได้เพิ่มผู้เล่น",
        "add_player_prompt" to "แตะปุ่ม '+' ด้านล่างเพื่อเพิ่มผู้เล่นคนแรกและเลือกสีธีมที่ต้องการ",
        "add_new_player" to "เพิ่มผู้เล่นใหม่",
        "player_name" to "ชื่อผู้เล่น",
        "select_theme_color" to "เลือกสีธีม",
        "add_player" to "เพิ่มผู้เล่น",
        "cancel" to "ยกเลิก",
        "reset_scores" to "รีเซ็ตคะแนน",
        "clear_board" to "ล้างกระดาน",
        "selected" to "เลือกแล้ว",
        "back" to "ย้อนกลับ",
        "theme_setting" to "โหมดธีม",
        "dark_mode" to "โหมดมืด",
        "light_mode" to "โหมดสว่าง",
        "system_default" to "ค่าเริ่มต้นระบบ",
        "theme_desc" to "เลือกโหมดการแสดงผลของแอปพลิเคชัน"
    )

    fun get(key: String, lang: AppLanguage): String {
        val map = if (lang == AppLanguage.THAI) th else en
        return map[key] ?: key
    }
}
