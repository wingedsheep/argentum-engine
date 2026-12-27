package com.wingedsheep.engine.state.components.identity

import com.wingedsheep.engine.state.Component
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.TimestampComponent
import com.wingedsheep.engine.state.components.battlefield.chosenColor
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import com.wingedsheep.sdk.scripting.util.pluralNounPhrase
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

/**
 * Category of text replacement for Layer 3 text-changing effects.
 */
@Serializable
enum class TextReplacementCategory {
    CREATURE_TYPE,
    COLOR_WORD,
    BASIC_LAND_TYPE
}

/**
 * A single text replacement rule (e.g., "Elf" -> "Goblin", "Forest" -> "Island", "Red" -> "Blue").
 *
 * [duration] controls when the rule expires. Artificial Evolution-style creature-type
 * changes are [Duration.Permanent] ("this effect lasts indefinitely"); Crystal Spray's
 * color/land-type changes are [Duration.EndOfTurn] and are stripped during cleanup.
 */
@Serializable
data class TextReplacement(
    val fromWord: String,
    val toWord: String,
    val category: TextReplacementCategory,
    val duration: Duration = Duration.Permanent,
    /**
     * When the change was made (CR 613.7b), on the same clock as [TimestampComponent]. Null, as in games
     * saved before it was recorded, counts as later than every change that reaches all permanents.
     */
    @OptIn(ExperimentalSerializationApi::class)
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val timestamp: Long? = null,
)

/**
 * Stores text replacement rules for Layer 3 text-changing effects.
 *
 * Used by cards like Artificial Evolution ("replacing all instances of one creature type
 * with another") and Crystal Spray ("one color word with another or one basic land type
 * with another").
 *
 * Multiple replacements can stack (e.g., two Artificial Evolutions on the same permanent,
 * or a creature-type change plus a color-word change).
 */
@Serializable
data class TextReplacementComponent(
    val replacements: List<TextReplacement> = emptyList()
) : Component, TextReplacer {

    /**
     * Apply any subtype replacements (creature types AND basic land types — both are
     * subtypes) to a single subtype string. Chains across multiple matching rules.
     */
    fun applyToCreatureType(subtype: String): String {
        var result = subtype
        for (r in replacements) {
            if ((r.category == TextReplacementCategory.CREATURE_TYPE ||
                    r.category == TextReplacementCategory.BASIC_LAND_TYPE) &&
                result.equals(r.fromWord, ignoreCase = true)) {
                result = r.toWord
            }
        }
        return result
    }

    override fun replaceCreatureType(subtype: String): String = applyToCreatureType(subtype)

    fun applyToSubtype(subtype: Subtype): Subtype {
        val replaced = applyToCreatureType(subtype.value)
        return if (replaced == subtype.value) subtype else Subtype(replaced)
    }

    override fun replaceSubtype(subtype: Subtype): Subtype = applyToSubtype(subtype)

    /**
     * Apply any color-word replacements to a [Color]. Color words are matched
     * case-insensitively against the color's display name ("Red", "Blue", ...).
     * Returns the input color unchanged when no rule applies.
     */
    override fun replaceColor(color: Color): Color {
        var result = color
        for (r in replacements) {
            if (r.category == TextReplacementCategory.COLOR_WORD &&
                result.displayName.equals(r.fromWord, ignoreCase = true)) {
                result = Color.entries.firstOrNull { it.displayName.equals(r.toWord, ignoreCase = true) }
                    ?: result
            }
        }
        return result
    }

    fun withReplacement(replacement: TextReplacement): TextReplacementComponent =
        copy(replacements = replacements + replacement)

    /**
     * [text] as it now reads: every changed word, also as a plural ("Elves"), after "non" or as the land type
     * of a landwalk ("swampwalk", CR 702.14a), replaced once.
     * [text] must be the printed wording, not one built from an already rewritten effect. [cardName]
     * stays, since a word inside a name isn't changed (CR 612.2).
     */
    fun applyToText(text: String, cardName: String): String {
        val changed = buildMap {
            for (rule in replacements) {
                val from = rule.fromWord
                if (rule.category == TextReplacementCategory.COLOR_WORD) {
                    val to = Color.entries.firstOrNull { it.displayName.equals(from, ignoreCase = true) }?.let(::replaceColor)
                    if (to != null) put(from.lowercase(), to.displayName.lowercase())
                    if (to != null) put(from.lowercase().replaceFirstChar(Char::uppercase), to.displayName)
                } else {
                    val to = applyToCreatureType(from)
                    put(pluralNounPhrase(from), pluralNounPhrase(to))
                    put(from, to)
                    if (rule.category == TextReplacementCategory.BASIC_LAND_TYPE) {
                        put("${from.lowercase()}walk", "${to.lowercase()}walk")
                        put("${from}walk", "${to}walk")
                    }
                }
            }
        }.filter { (from, to) -> from != to }
        if (changed.isEmpty()) return text
        val words = changed.keys.sortedByDescending { it.length }.joinToString("|", transform = Regex::escape)
        val name = if (cardName.isBlank()) "(?!)" else Regex.escape(cardName)
        return Regex("$name|\\b(?:([Aa])n? )?(?!$name)([Nn]on-?)?($words)\\b").replace(text) { match ->
            val (article, non, word) = match.destructured
            val to = changed[word] ?: return@replace match.value
            val an = article.isNotEmpty() && non.isEmpty() && to.first().lowercaseChar() in "aeiou"
            (if (article.isEmpty()) "" else if (an) "${article}n " else "$article ") + non + to
        }
    }
}

/**
 * Marks a permanent whose static ability changes every color word in the text of every spell and
 * permanent to the color chosen as it entered ([com.wingedsheep.sdk.scripting.ChangeAllColorWordsToChosenColor],
 * Swirl the Mists). Stamped by `StaticAbilityHandler` as the permanent enters; the chosen color is
 * read live off its `CastChoicesComponent`, so the order the entry choice and the stamp land in
 * doesn't matter. Only battlefield permanents are scanned, so the marker needs no cleanup.
 */
@Serializable
data object ChangesAllColorWordsComponent : Component

/**
 * The one read path for Layer 3 text-changing effects (CR 613.1c). An object's effective text
 * replacements are the global ones — a battlefield [ChangesAllColorWordsComponent] source's
 * "every color word becomes the chosen color", which reaches only spells and permanents — and the
 * object's own [TextReplacementComponent] rules (Crystal Spray, Artificial Evolution), in the order
 * they were made (CR 613.7). A later text change reads the text as already changed, so "Blue" → "Red"
 * on top of "every color word is blue" turns them all red, while one made before it does nothing more.
 *
 * Every reader of text replacements goes through here instead of reading [TextReplacementComponent]
 * directly; a direct read silently ignores the global effect.
 */
object TextChanges {

    /** Effective replacements for [entityId]; null when nothing changes its text. */
    fun of(state: GameState, entityId: EntityId): TextReplacementComponent? {
        val own = state.getEntity(entityId)?.get<TextReplacementComponent>()
        val global = state.globalTextChanges
        if (global.isEmpty()) return own
        val reachesGlobal = entityId in state.stack || entityId in state.getBattlefield()
        return merge(if (reachesGlobal) global else emptyList(), own)
    }

    /**
     * Effective replacements for a spell being cast or resolving. It is a spell from CR 601.2a,
     * before its modes and targets are chosen (601.2b–c), and it is already off the stack by the
     * time the resolver reads its targets and effect — so neither moment can be told from
     * [of]'s zone check, and the global rules apply unconditionally.
     */
    fun forSpell(state: GameState, cardId: EntityId): TextReplacementComponent? =
        merge(state.globalTextChanges, state.getEntity(cardId)?.get<TextReplacementComponent>())

    /** The replacements that reach an object nothing can have changed by itself yet: a copy, or a token about to be created. */
    fun forNewObject(state: GameState): TextReplacementComponent? = merge(state.globalTextChanges, null)

    /**
     * The global rules in force: for each battlefield source (in timestamp order), every other
     * color word becomes its chosen color. Read it through [GameState.globalTextChanges], which
     * computes it once per state, and [merge] it with an object's own component.
     */
    internal fun global(state: GameState): List<TextReplacement> {
        val sources = state.getBattlefield().mapNotNull { id ->
            val container = state.getEntity(id) ?: return@mapNotNull null
            if (!container.has<ChangesAllColorWordsComponent>() || container.has<FaceDownComponent>()) return@mapNotNull null
            val color = container.chosenColor() ?: return@mapNotNull null
            (container.get<TimestampComponent>()?.timestamp ?: 0L) to color
        }
        if (sources.isEmpty()) return emptyList()
        return sources.sortedBy { it.first }.flatMap { (since, chosen) ->
            Color.entries.filter { it != chosen }.map {
                TextReplacement(it.displayName, chosen.displayName, TextReplacementCategory.COLOR_WORD, timestamp = since)
            }
        }
    }

    /** [global] and the object's [own] rules in timestamp order (CR 613.7); null when there are none. */
    fun merge(global: List<TextReplacement>, own: TextReplacementComponent?): TextReplacementComponent? = when {
        global.isEmpty() -> own
        own == null -> TextReplacementComponent(global)
        else -> TextReplacementComponent(buildList {
            var next = 0
            for (rule in own.replacements) {
                val since = rule.timestamp ?: Long.MAX_VALUE
                while (next < global.size && (global[next].timestamp ?: 0L) < since) add(global[next++])
                add(rule)
            }
            addAll(global.subList(next, global.size))
        })
    }
}

/**
 * These printed words as the object [entityId] has them now (CR 613.1c): the same list when nothing
 * changes its text. Only for words of the object itself. What another object or effect gave it keeps
 * the words of whatever gave it (CR 612.3), so a granter's text is read through the granter's id.
 */
fun <T : TextReplaceable<T>> List<T>.withTextChangesOf(state: GameState, entityId: EntityId): List<T> =
    if (isEmpty()) this else applyTextReplacement(TextChanges.of(state, entityId))
