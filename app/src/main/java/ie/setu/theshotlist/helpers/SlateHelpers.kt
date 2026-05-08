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
    // 1. Master shot first (empty name after stripping 'i'?) 
    // Usually a Master shot doesn't have an 'i' suffix, but if it does (1i), 
    // it should probably come after the pure Master (1).
    
    val name1 = s1.name
    val name2 = s2.name
    
    if (name1 == name2) return@Comparator 0
    if (name1.isEmpty()) return@Comparator -1
    if (name2.isEmpty()) return@Comparator 1
    
    // Strip 'i' for tier comparison
    val clean1 = if (name1.endsWith("i", ignoreCase = true)) name1.dropLast(1) else name1
    val clean2 = if (name2.endsWith("i", ignoreCase = true)) name2.dropLast(1) else name2
    
    // 2. Compare by clean length (A < AA)
    if (clean1.length != clean2.length) {
        return@Comparator clean1.length - clean2.length
    }
    
    // 3. Compare lexicographically
    name1.compareTo(name2)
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
