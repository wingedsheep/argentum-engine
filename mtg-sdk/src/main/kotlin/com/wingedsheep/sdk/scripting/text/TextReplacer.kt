package com.wingedsheep.sdk.scripting.text

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

/**
 * Abstraction for performing text replacements on game data.
 *
 * Provided by the engine's TextReplacementComponent to the SDK types.
 * This allows SDK data classes to handle their own text replacement
 * without depending on engine internals.
 *
 * Covers the categories MTG text-changing effects touch. The subtype methods
 * also handle basic land types (those are subtypes too), so Crystal Spray's
 * "Forest" → "Island" rewrite flows through the same path as creature types.
 */
interface TextReplacer {
    /** Replace a creature type or basic land type string (e.g., "Elf" → "Goblin", "Forest" → "Island"). */
    fun replaceCreatureType(subtype: String): String

    /** Replace a Subtype value (creature type or basic land type). */
    fun replaceSubtype(subtype: Subtype): Subtype

    /** Replace a color word (e.g., RED → BLUE for "nonred" → "nonblue"). Returns the color unchanged if no rule applies. */
    fun replaceColor(color: Color): Color

    /** Rewrite a printed card name. No text-changing effect does (CR 612.2), so the default keeps it. */
    fun replaceName(predicate: CardPredicate.NameEquals): CardPredicate.NameEquals = predicate
}

/**
 * Marker interface for SDK types that can have their text replaced
 * by Layer 3 text-changing effects (e.g., Artificial Evolution).
 *
 * Every implementer binds `T` to itself (`Foo : TextReplaceable<Foo>`), so the default
 * [applyTextReplacement] returns `this` unchanged — the correct behavior for the many leaf
 * types that hold no replaceable text (subtype/color words). Types that *do* carry
 * replaceable children (filters, nested effects, …) override it to recurse. The override is
 * not compiler-enforced; `TextReplacementCoverageTest` fails for a type that holds a nested
 * [TextReplaceable] and forgets it.
 */
interface TextReplaceable<T> {
    /**
     * Returns a copy of this object with creature type / color text replaced, or `this`
     * if no replacements apply. The default is identity; override to recurse into
     * replaceable children. Safe cast: every implementer binds `T` to its own type.
     */
    @Suppress("UNCHECKED_CAST")
    fun applyTextReplacement(replacer: TextReplacer): T = this as T
}

/**
 * Rewrite children in order, preserving the original list when no child changes.
 * A parent can check identity against its original field instead of walking the list again.
 */
fun <T : TextReplaceable<T>> List<T>.applyTextReplacement(replacer: TextReplacer?): List<T> {
    if (replacer == null) return this
    var result: MutableList<T>? = null
    for ((index, child) in withIndex()) {
        val rewritten = child.applyTextReplacement(replacer)
        if (rewritten !== child) {
            if (result == null) result = toMutableList()
            result[index] = rewritten
        }
    }
    return result ?: this
}

/**
 * Token templates encode “all colors” with the full set. That phrase contains no color word.
 * Explicit words can collapse to one color, so keep the result a set.
 */
fun Set<Color>.replaceColorWords(replacer: TextReplacer): Set<Color> =
    if (isEmpty() || size == Color.entries.size) this else mapTo(linkedSetOf(), replacer::replaceColor)

/** The same for words kept in printed order ("devotion to white and black"). */
internal fun List<Color>.replaceColorWords(replacer: TextReplacer): List<Color> =
    toSet().let { words -> words.replaceColorWords(replacer).takeIf { it != words }?.toList() ?: this }

/** The same for colors spelled by enum name. */
fun Set<String>.replaceColorNames(replacer: TextReplacer): Set<String> {
    val colors = Color.entries.filter { it.name in this }.toSet()
    val changed = colors.replaceColorWords(replacer)
    return if (changed == colors) this else changed.mapTo(linkedSetOf()) { it.name }
}

/**
 * The types of a list or set, each changed on its own. All five basic land types together are "every basic
 * land type", which prints none of them, so those five stay (CR 612.2).
 */
private fun <C : Collection<String>> C.replaceTypeWords(replacer: TextReplacer, collect: (List<String>) -> C): C {
    val unprinted = if (containsAll(Subtype.ALL_BASIC_LAND_TYPES)) Subtype.ALL_BASIC_LAND_TYPES else emptySet()
    val changed = map { if (it in unprinted) it else replacer.replaceCreatureType(it) }
    return if (changed == toList()) this else collect(changed)
}

fun List<String>.replaceTypeWords(replacer: TextReplacer): List<String> = replaceTypeWords(replacer) { it }

fun Set<String>.replaceTypeWords(replacer: TextReplacer): Set<String> = replaceTypeWords(replacer) { it.toCollection(linkedSetOf()) }

/**
 * The words inside a keyword stored by its projected name: the quality of "protection from" and
 * "hexproof from" (`PROTECTION_FROM_RED`, `HEXPROOF_FROM_NON_RED`, `PROTECTION_FROM_SUBTYPE_!HUMAN@CREATURE`),
 * the land type of a landwalk (`FORESTWALK`, `SNOW_FORESTWALK`), and the creature type of "bands with other".
 * Any other keyword holds no word.
 */
fun replaceKeywordText(keyword: String, replacer: TextReplacer): String {
    for (prefix in COLOR_QUALITIES) {
        if (!keyword.startsWith(prefix)) continue
        val color = Color.entries.firstOrNull { it.name.length == keyword.length - prefix.length && keyword.endsWith(it.name) }
        if (color != null) return prefix + replacer.replaceColor(color).name
    }
    if (keyword.startsWith(SUBTYPE_QUALITY)) {
        val quality = keyword.removePrefix(SUBTYPE_QUALITY)
        val negation = if (quality.startsWith(ProtectionScope.Subtype.NEGATION_MARK)) "${ProtectionScope.Subtype.NEGATION_MARK}" else ""
        val subtype = quality.removePrefix(negation).substringBefore(ProtectionScope.Subtype.CARD_TYPE_SEPARATOR)
        return rename(keyword, SUBTYPE_QUALITY + negation, subtype, replacer)
    }
    if (keyword.endsWith(LANDWALK)) {
        val prefix = if (keyword.startsWith(SNOW)) SNOW else ""
        return rename(keyword, prefix, keyword.removePrefix(prefix).removeSuffix(LANDWALK), replacer)
    }
    return KeywordAbility.BandsWithOther.fromKeyword(keyword)?.applyTextReplacement(replacer)?.projectedKeyword ?: keyword
}

/** This keyword with the word inside it changed: islandwalk after "Island" became "Swamp" is swampwalk. */
fun Keyword.replaceWords(replacer: TextReplacer): Keyword {
    val changed = replaceKeywordText(name, replacer)
    return if (changed == name) this else Keyword.entries.firstOrNull { it.name == changed } ?: this
}

/** The same for keywords held together, read by the rule of [replaceKeywordTexts]. */
fun Set<Keyword>.replaceWords(replacer: TextReplacer): Set<Keyword> {
    val names = mapTo(linkedSetOf()) { it.name }
    val changed = names.replaceKeywordTexts { replaceKeywordText(it, replacer) }
    return if (changed === names) this else changed.mapNotNullTo(linkedSetOf()) { name -> Keyword.entries.firstOrNull { it.name == name } }
}

fun List<Keyword>.replaceWords(replacer: TextReplacer): List<Keyword> =
    if (containsAll(Keyword.LANDWALK)) this else map { it.replaceWords(replacer) }

/**
 * These keywords with the words inside them changed by [change], each read as printed. A quality held for
 * all five colors is "from each color" and the whole landwalk family is "landwalk": neither prints the
 * words, so they stay (CR 612.2).
 */
fun Set<String>.replaceKeywordTexts(change: (String) -> String): Set<String> {
    val eachColor = COLOR_QUALITIES.map { quality -> Color.entries.map { quality + it.name } }.filter { containsAll(it) }.flatten().toSet()
    val unprinted = if (containsAll(LANDWALKS)) eachColor + LANDWALKS else eachColor
    val changed = mapTo(linkedSetOf()) { if (it in unprinted) it else change(it) }
    return if (changed == this) this else changed
}

/** [keyword] with the type after [prefix] changed, or the same string. */
private fun rename(keyword: String, prefix: String, type: String, replacer: TextReplacer): String {
    val changed = replacer.replaceCreatureType(type)
    return if (changed == type) keyword else prefix + changed.uppercase() + keyword.substring(prefix.length + type.length)
}

private val COLOR_QUALITIES = listOf("PROTECTION_FROM_", "HEXPROOF_FROM_NON_", "HEXPROOF_FROM_")
private const val SUBTYPE_QUALITY = ProtectionScope.Subtype.KEYWORD_PREFIX
private const val LANDWALK = "WALK"
private val LANDWALKS = Keyword.LANDWALK.map { it.name }
private const val SNOW = "SNOW_"
