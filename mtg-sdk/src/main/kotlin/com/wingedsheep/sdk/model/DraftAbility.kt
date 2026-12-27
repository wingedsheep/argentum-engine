package com.wingedsheep.sdk.model

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ProtectionScope
import kotlinx.serialization.Serializable

/**
 * "Before you shuffle your deck to start the game, you may reveal this card from your deck and exile
 * [filter] cards you drafted that aren't in your deck."
 *
 * @property minimum The fewest cards to exile, if any are.
 * @property onePerRevealedCopy Each revealed copy exiles a single card. Otherwise one revealed copy
 *   exiles them all.
 */
@Serializable
data class PregameExile(
    val filter: GameObjectFilter,
    val minimum: Int = 1,
    val onePerRevealedCopy: Boolean = true,
)

/**
 * Rules applied at the draft table or before decks are shuffled (CR 905.2). Also the key of what a
 * player noted "for cards named [cardName]".
 */
@Serializable
enum class DraftAbility(val cardName: String, val pregameExile: PregameExile? = null) {
    AETHER_SEARCHER("Aether Searcher"),
    AGENT_OF_ACQUISITIONS("Agent of Acquisitions"),
    CANAL_DREDGER("Canal Dredger"),
    COGWORK_GRINDER("Cogwork Grinder"),
    COGWORK_LIBRARIAN("Cogwork Librarian"),
    COGWORK_SPY("Cogwork Spy"),
    COGWORK_TRACKER("Cogwork Tracker"),
    DEAL_BROKER("Deal Broker"),
    LORE_SEEKER("Lore Seeker"),
    LURKING_AUTOMATON("Lurking Automaton"),
    WHISPERGEAR_SNEAK("Whispergear Sneak"),
    PALIANO_THE_HIGH_CITY("Paliano, the High City"),
    CUSTODI_PEACEKEEPER("Custodi Peacekeeper"),
    NOBLE_BANNERET("Noble Banneret"),
    PALIANO_VANGUARD("Paliano Vanguard"),
    ARCANE_SAVANT("Arcane Savant", PregameExile(GameObjectFilter.InstantOrSorcery)),
    ILLUSIONARY_INFORMANT("Illusionary Informant"),
    SPIRE_PHANTASM("Spire Phantasm"),
    ARCHDEMON_OF_PALIANO("Archdemon of Paliano"),
    REGICIDE("Regicide"),
    SMUGGLER_CAPTAIN("Smuggler Captain"),
    GARBAGE_FIRE("Garbage Fire"),
    PYRETIC_HUNTER("Pyretic Hunter"),
    VOLATILE_CHIMERA("Volatile Chimera", PregameExile(GameObjectFilter.Creature, minimum = 3, onePerRevealedCopy = false)),
    ANIMUS_OF_PREDATION("Animus of Predation"),
    CALLER_OF_THE_UNTAMED("Caller of the Untamed", PregameExile(GameObjectFilter.Creature)),
    LEOVOLDS_OPERATIVE("Leovold's Operative"),
}

/** Fields which can be compared with a live object or library card. */
@Serializable
enum class DraftField(val description: String) {
    NAME("with a name you noted"),
    COLOR("of a color you chose during the draft"),
    SUBTYPE("of a type you noted"),
    EXILED("you exiled before shuffling your deck"),
}

/**
 * Information noted by a player while drafting, shared across all copies of the same name.
 *
 * @property numbers The highest number noted, or 1 for a correct [DraftAbility.SPIRE_PHANTASM] guess.
 * @property creatureKeywords The keywords of the creature cards removed face up, by the card that removed them.
 * @property creatureHexproofFrom The same cards' "hexproof from [quality]" abilities, by quality.
 */
@Serializable
data class DraftNotes(
    val names: Map<DraftAbility, Set<String>> = emptyMap(),
    val colors: Map<DraftAbility, Set<Color>> = emptyMap(),
    val numbers: Map<DraftAbility, Int> = emptyMap(),
    val removed: Map<DraftAbility, List<String>> = emptyMap(),
    val trackers: Set<EntityId> = emptySet(),
    val creatureTypes: Map<DraftAbility, Set<String>> = emptyMap(),
    val creatureKeywords: Map<DraftAbility, Set<Keyword>> = emptyMap(),
    val creatureHexproofFrom: Map<DraftAbility, Set<ProtectionScope>> = emptyMap(),
) {
    /** CR 905.2b. Public notes never include a peek or the names of face-down removals. */
    fun publicEntries(playerName: (EntityId) -> String): List<String> = buildList {
        fun note(a: DraftAbility, value: String) = add("${a.cardName} • $value")
        names.forEach { (a, values) -> note(a, values.joinToString()) }
        colors.forEach { (a, values) -> note(a, values.joinToString { it.name.lowercase() }) }
        creatureTypes.forEach { (a, types) ->
            note(a, if (types.containsAll(Subtype.ALL_CREATURE_TYPES)) "all creature types" else types.joinToString())
        }
        numbers.forEach { (a, number) ->
            note(a, if (a == DraftAbility.SPIRE_PHANTASM) "Guessed correctly" else number.toString())
        }
        removed.forEach { (a, cards) ->
            note(a, if (a == DraftAbility.COGWORK_GRINDER) "${cards.size} removed face down" else cards.joinToString())
        }
        if (trackers.isNotEmpty()) note(DraftAbility.COGWORK_TRACKER, trackers.joinToString(transform = playerName))
    }
}
