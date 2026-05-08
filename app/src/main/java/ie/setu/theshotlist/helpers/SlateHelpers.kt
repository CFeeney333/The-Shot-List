package ie.setu.theshotlist.helpers

import ie.setu.theshotlist.models.ShotModel

const val SLATE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXY" // Omit I, O, Z

fun getNextSlateSuffix(current: String): String {
    if (current.isEmpty() || current == "Master") return "A"
    
    // Strip 'i' if present for calculation (case-insensitive)
    val clean = if (current.endsWith("i", ignoreCase = true)) current.dropLast(1) else current
    if (clean.isEmpty()) return "A"
    
    val chars = clean.uppercase().toCharArray()
    var i = chars.size - 1
    
    while (i >= 0) {
        val charIndex = SLATE_ALPHABET.indexOf(chars[i])
        if (charIndex == -1) {
            // If user typed a forbidden letter like 'I', just increment from A
            chars[i] = SLATE_ALPHABET[0]
            return String(chars)
        }
        
        if (charIndex < SLATE_ALPHABET.length - 1) {
            // Just increment this character
            chars[i] = SLATE_ALPHABET[charIndex + 1]
            return String(chars)
        } else {
            // "Carry" to the next position
            chars[i] = SLATE_ALPHABET[0]
            i--
        }
    }
    
    // If we carried all the way, add a new digit
    return SLATE_ALPHABET[0].toString() + String(chars)
}

val shotSlateComparator = Comparator<ShotModel> { s1, s2 ->
    val name1 = s1.name
    val name2 = s2.name
    
    if (name1 == name2) return@Comparator 0
    
    // Strip 'i' for tier comparison
    var clean1 = if (name1.endsWith("i", ignoreCase = true)) name1.dropLast(1) else name1
    var clean2 = if (name2.endsWith("i", ignoreCase = true)) name2.dropLast(1) else name2

    // Treat literal "Master" text as empty base name (Master shot)
    if (clean1.equals("Master", ignoreCase = true)) clean1 = ""
    if (clean2.equals("Master", ignoreCase = true)) clean2 = ""

    // 1. Prioritize Master shots (clean is empty, meaning it was "" or "i" or "Master")
    if (clean1.isEmpty() && clean2.isNotEmpty()) return@Comparator -1
    if (clean1.isNotEmpty() && clean2.isEmpty()) return@Comparator 1
    
    // 2. If both are Masters or both are Suffixes, compare clean length (A < AA)
    if (clean1.length != clean2.length) {
        return@Comparator clean1.length - clean2.length
    }
    
    // 3. Compare clean name lexicographically
    val cleanCompare = clean1.compareTo(clean2)
    if (cleanCompare != 0) return@Comparator cleanCompare
    
    // 4. If clean names are equal (e.g. "" vs "i" or "A" vs "Ai"), the one without 'i' comes first
    return@Comparator if (name1.length < name2.length) -1 else 1
}

fun getShotDisplayName(shotName: String): String {
    val isInsert = shotName.endsWith("i", ignoreCase = true)
    val baseName = if (isInsert) shotName.dropLast(1) else shotName
    
    return if (baseName.isEmpty() || baseName.equals("Master", ignoreCase = true)) {
        if (isInsert) "i Master" else " Master"
    } else {
        if (isInsert) baseName.uppercase() + "i" else baseName.uppercase()
    }
}
