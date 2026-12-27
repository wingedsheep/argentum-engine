package com.wingedsheep.sdk.model

import com.wingedsheep.sdk.core.Color
import kotlinx.serialization.Serializable

/** Rules applied at the draft table or before decks are shuffled (CR 905.2). */
@Serializable
enum class DraftAbility {
    AETHER_SEARCHER,
    AGENT_OF_ACQUISITIONS,
    CANAL_DREDGER,
    COGWORK_GRINDER,
    COGWORK_LIBRARIAN,
    COGWORK_SPY,
    COGWORK_TRACKER,
    DEAL_BROKER,
    LORE_SEEKER,
    LURKING_AUTOMATON,
    WHISPERGEAR_SNEAK,
    PALIANO_THE_HIGH_CITY,
    CUSTODI_PEACEKEEPER,
    NOBLE_BANNERET,
    PALIANO_VANGUARD,
    ARCANE_SAVANT,
    ILLUSIONARY_INFORMANT,
    SPIRE_PHANTASM,
    ARCHDEMON_OF_PALIANO,
    REGICIDE,
    SMUGGLER_CAPTAIN,
    GARBAGE_FIRE,
    PYRETIC_HUNTER,
    VOLATILE_CHIMERA,
    ANIMUS_OF_PREDATION,
    CALLER_OF_THE_UNTAMED,
    LEOVOLDS_OPERATIVE;

    fun label() = when (this) {
        LEOVOLDS_OPERATIVE -> "Leovold’s Operative"
        ARCHDEMON_OF_PALIANO -> "Archdemon of Paliano"
        AGENT_OF_ACQUISITIONS -> "Agent of Acquisitions"
        ANIMUS_OF_PREDATION -> "Animus of Predation"
        else -> name.lowercase().split('_').joinToString(" ") { it.replaceFirstChar(Char::uppercase) }
    }
}

/** Fields which can be compared with a live object or library card. */
@Serializable
enum class DraftField(val description: String) {
    NAME("with a name you noted"),
    COLOR("of a color you chose during the draft"),
    SUBTYPE("of a type you noted"),
    EXILED("you exiled before shuffling your deck"),
}

/** Information noted by a player while drafting, shared across all copies of the same name. */
@Serializable
data class DraftNotes(
    val names: Map<DraftAbility, Set<String>> = emptyMap(),
    val colors: Map<DraftAbility, Set<Color>> = emptyMap(),
    val highest: Map<DraftAbility, Int> = emptyMap(),
    val removed: Map<DraftAbility, List<String>> = emptyMap(),
    val trackers: Set<EntityId> = emptySet(),
    val guessedCorrectly: Boolean = false,
    val creatureTypes: Set<String> = emptySet(),
    val creatureKeywords: Set<com.wingedsheep.sdk.core.Keyword> = emptySet(),
) {
    /** CR 905.2b. Public notes never include a peek or the names of face-down removals. */
    fun publicEntries(playerName: (EntityId) -> String): List<String> = buildList {
        fun note(a: DraftAbility, value: String) = add("${a.label()} • $value")
        names.forEach { (a, values) -> note(a, values.joinToString()) }
        colors.forEach { (a, values) -> note(a, values.joinToString { it.name.lowercase() }) }
        highest.forEach { (a, count) -> note(a, count.toString()) }
        removed.forEach { (a, cards) ->
            note(a, if (a == DraftAbility.COGWORK_GRINDER) "${cards.size} removed face down" else cards.joinToString())
        }
        if (trackers.isNotEmpty()) note(DraftAbility.COGWORK_TRACKER, trackers.joinToString(transform = playerName))
        if (guessedCorrectly) note(DraftAbility.SPIRE_PHANTASM, "Guessed correctly")
    }
}
