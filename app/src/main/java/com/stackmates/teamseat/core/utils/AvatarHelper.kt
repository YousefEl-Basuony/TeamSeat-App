package com.stackmates.teamseat.core.utils

/**
 * Infers a suitable default developer avatar emoji from a user's display name
 * so male users (e.g. "يوسف") are not defaulted to a female avatar.
 */
object AvatarHelper {

    private val femaleFirstNames = setOf(
        "سارة", "ساره", "مريم", "فاطمة", "فاطمه", "نور", "نوران", "نورهان",
        "آلاء", "الاء", "إسراء", "اسراء", "نها", "نهى", "نهي", "رنا", "سلمى", "سلمي",
        "منة", "منه", "يارا", "حبيبة", "حبيبه", "ملك", "شهد", "هاجر", "دينا",
        "ندى", "ندي", "هدير", "ريهام", "أسماء", "اسماء", "آية", "ايه", "آيه",
        "دعاء", "إيمان", "ايمان", "ياسمين", "زينب", "هبة", "هبه", "أميرة", "اميره",
        "رحمة", "رحمه", "سما", "جنى", "جني", "ليلى", "ليلي", "روان", "مي", "خلود",
        "بسنت", "فرح", "ندين", "نادين", "عائشة", "عائشه", "أمنية", "امنية", "شروق",
        "sara", "sarah", "mariam", "maryam", "fatma", "fatima", "nour", "alaa",
        "esraa", "israa", "noha", "rana", "salma", "menna", "yara", "habiba",
        "malak", "shahd", "hagar", "dina", "nada", "hadeer", "reham", "asmaa",
        "aya", "doaa", "eman", "yasmin", "yasmine", "zeinab", "heba", "amira",
        "rahma", "sama", "jana", "layla", "rawan", "mai", "kholoud"
    )

    fun inferAvatarForName(name: String?): String {
        val firstToken = name
            ?.trim()
            ?.split(Regex("\\s+"))
            ?.firstOrNull()
            ?.lowercase()
            .orEmpty()
        return if (firstToken in femaleFirstNames) "👩‍💻" else "👨‍💻"
    }
}
