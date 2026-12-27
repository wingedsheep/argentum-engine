package com.wingedsheep.gameserver.lobby

import com.wingedsheep.engine.limited.SideboardDerivation
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.ConspiracyChoice
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.DraftSetup
import kotlinx.serialization.Serializable

/**
 * Private choices a player can make before each game. The wire type deliberately excludes
 * the player's draft record and the whole-pool flag, which only the lobby may supply.
 */
@Serializable
data class DraftSelections(
    val conspiracies: List<ConspiracyChoice> = emptyList(),
    val exiled: Map<DraftAbility, List<String>> = emptyMap(),
) {
    /** CR 201.4 — individual halves and alternative names, not a split card's combined name. */
    fun hasValidNames(registry: CardRegistry): Boolean {
        val names = conspiracies.flatMap { it.names }
        if (names.isEmpty()) return true
        return registry.cardNamesIn(CardNamePool.ANY).containsAll(names)
    }

    fun deckMinimum(pool: List<CardDefinition>): Int = (40 - conspiracies.sumOf { selected ->
        pool.firstOrNull { it.name == selected.card }?.script?.conspiracy?.deckReduction ?: 0
    }).coerceAtLeast(0)

    fun validate(pool: List<CardDefinition>, deck: Map<String, Int>): String? {
        val cards = pool.associateBy { it.name }
        if (deck.any { (name, n) -> n > 0 && cards[name]?.script?.conspiracy != null }) {
            return "Conspiracies start in the command zone and cannot be in your deck"
        }
        val available = pool.groupingBy { it.name }.eachCount().toMutableMap()
        for ((name, n) in deck) available[name] = (available[name] ?: 0) - n
        fun take(name: String): Boolean {
            val have = available[name] ?: 0
            if (have < 1) return false
            available[name] = have - 1
            return true
        }
        for (choice in conspiracies) {
            val rules = cards[choice.card]?.script?.conspiracy
            if (rules == null || !take(choice.card)) return "Unavailable conspiracy: ${choice.card}"
            if (choice.names.size != rules.hiddenNames || choice.names.any { it.isBlank() || it != it.trim() } ||
                choice.names.distinctBy { it.lowercase() }.size != rules.hiddenNames
            ) return "Choose ${rules.hiddenNames} distinct card names for ${choice.card}"
            if (if (rules.chooseManaValue) choice.manaValue !in 1..3 else choice.manaValue != null) {
                return "Invalid number for ${choice.card}"
            }
            if (rules.excludesBasics && deck.any { (name, n) ->
                    n > 0 && (SideboardDerivation.isSuppliedBasic(name) || cards[name]?.typeLine?.isBasicLand == true)
                }) return "${choice.card} requires a deck with no basic lands"
        }
        for ((ability, names) in exiled) {
            val source = pool.firstOrNull { it.script.draftAbility == ability }
            val count = source?.let { deck[it.name] } ?: 0
            if (count <= 0 || names.isEmpty() || !ability.canExile(names.size, count)) {
                return "Invalid number of cards to exile for ${source?.name ?: ability}"
            }
            for (name in names) {
                if (cards[name]?.let { ability.mayExile(it) } != true || !take(name)) {
                    return "Cannot exile $name for ${source?.name}"
                }
            }
        }
        return null
    }

    /** Each selected copy leaves the sideboard exactly once. Exiled cards move in GameInitializer. */
    fun withoutConspiracies(sideboard: Map<String, Int>): Map<String, Int> {
        if (conspiracies.isEmpty()) return sideboard
        val taken = conspiracies.groupingBy { it.card }.eachCount()
        return sideboard.mapValues { (name, count) -> count - (taken[name] ?: 0) }.filterValues { it > 0 }
    }

    fun forGame(player: LobbyPlayerState, deck: Map<String, Int>, sideboard: Map<String, Int>): DraftSetup {
        val pool = player.cardPool
        val counts = pool.groupingBy { it.name }.eachCount()
        val selected = conspiracies.groupingBy { it.card }.eachCount()
        val all = counts.all { (name, n) -> (deck[name] ?: 0) + (selected[name] ?: 0) >= n }
        // An intervening ante transfer can take a previously selected card out of the pool.
        val remaining = sideboard.toMutableMap()
        val actual = buildMap {
            for ((ability, names) in exiled) {
                val count = pool.firstOrNull { it.script.draftAbility == ability }?.let { deck[it.name] } ?: continue
                val candidates = names.filter { name ->
                    val have = remaining[name] ?: 0
                    if (have > 0) remaining[name] = have - 1
                    have > 0
                }
                if (count > 0 && candidates.isNotEmpty() && ability.canExile(candidates.size, count)) put(ability, candidates)
            }
        }
        return DraftSetup(conspiracies, actual, player.draftNotes, all)
    }

    companion object {
        /** Prefer repeated creatures for agendas and expensive free spells or copies for exile. */
        fun forBot(pool: List<CardDefinition>, deck: Map<String, Int>): DraftSelections {
            val main = pool.filter { (deck[it.name] ?: 0) > 0 }
            val names = main.distinctBy { it.name }.sortedWith(
                compareByDescending<CardDefinition> { it.isCreature }.thenByDescending { deck[it.name] }
                    .thenBy { it.isLand }.thenBy { it.cmc }
            ).map { it.name }
            val conspiracies = pool.mapNotNull { card ->
                val rules = card.script.conspiracy ?: return@mapNotNull null
                if (rules.excludesBasics || rules.hiddenNames > names.size ||
                    (rules.prohibitInstantsAndSorceries && main.any { it.isInstant || it.isSorcery })) return@mapNotNull null
                val mana = if (rules.chooseManaValue) (1..3).maxBy { mv ->
                    main.count { it.isCreature && it.cmc == mv }
                } else null
                ConspiracyChoice(card.name, names.take(rules.hiddenNames), mana)
            }
            val left = SideboardDerivation.fromPool(pool, deck).toMutableMap()
            val exiled = buildMap {
                for (ability in main.mapNotNull { it.script.draftAbility }.distinct()) {
                    val copies = main.first { it.script.draftAbility == ability }.let { deck.getValue(it.name) }
                    val n = if (ability == DraftAbility.VOLATILE_CHIMERA) 3 else copies
                    val options = pool.filter { ability.mayExile(it) }
                        .sortedByDescending { it.cmc }.mapNotNull { card ->
                            val have = left[card.name] ?: 0
                            if (have <= 0) null else card.name.also { left[it] = have - 1 }
                        }
                    val used = options.take(n).takeIf { ability.canExile(it.size, copies) }.orEmpty()
                    if (used.isNotEmpty()) put(ability, used)
                    for (name in options.drop(used.size)) left[name] = (left[name] ?: 0) + 1
                }
            }
            return DraftSelections(conspiracies, exiled)
        }
    }
}

private fun DraftAbility.canExile(n: Int, copies: Int) = when (this) {
    DraftAbility.ARCANE_SAVANT, DraftAbility.CALLER_OF_THE_UNTAMED -> n in 1..copies
    DraftAbility.VOLATILE_CHIMERA -> n >= 3
    else -> false
}

private fun DraftAbility.mayExile(card: CardDefinition) = when (this) {
    DraftAbility.ARCANE_SAVANT -> card.isInstant || card.isSorcery
    DraftAbility.CALLER_OF_THE_UNTAMED, DraftAbility.VOLATILE_CHIMERA -> card.isCreature
    else -> false
}
