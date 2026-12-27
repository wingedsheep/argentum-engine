package com.wingedsheep.gameserver.lobby

import com.wingedsheep.engine.limited.SideboardDerivation
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CompanionEligibility
import com.wingedsheep.sdk.model.ConspiracyChoice
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.DraftSetup
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.ZoneScopedStaticAbility
import com.wingedsheep.sdk.scripting.references.Player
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
    fun nameError(registry: CardRegistry): String? {
        if (conspiracies.all { it.names.isEmpty() }) return null
        val known = registry.cardNamesIn(CardNamePool.ANY)
        for (choice in conspiracies) {
            val unknown = choice.names.firstOrNull { it !in known } ?: continue
            return "${choice.card}: \"$unknown\" is not the name of a Magic card"
        }
        return null
    }

    fun deckMinimum(pool: List<CardDefinition>, base: Int = 40): Int = (base - conspiracies.sumOf { selected ->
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
            if (if (rules.numberChoices.isEmpty()) choice.number != null else choice.number !in rules.numberChoices) {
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
                    card.forbidsCastingAnyOf(main)) return@mapNotNull null
                val number = rules.numberChoices.maxByOrNull { mv -> main.count { it.isCreature && it.cmc == mv } }
                ConspiracyChoice(card.name, names.take(rules.hiddenNames), number)
            }
            val left = SideboardDerivation.fromPool(pool, deck).toMutableMap()
            val exiled = buildMap {
                for (ability in main.mapNotNull { it.script.draftAbility }.distinct()) {
                    val rule = ability.pregameExile ?: continue
                    val copies = main.first { it.script.draftAbility == ability }.let { deck.getValue(it.name) }
                    val n = if (rule.onePerRevealedCopy) copies else rule.minimum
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

private fun CardDefinition.forbidsCastingAnyOf(cards: List<CardDefinition>) =
    script.staticAbilities.map { (it as? ZoneScopedStaticAbility)?.ability ?: it }
        .filterIsInstance<PlayersCantCastSpells>().any { ban ->
            (ban.affected == Player.You || ban.affected == Player.Each) &&
                cards.any { !it.isLand && CompanionEligibility.matchesPrinted(it, ban.spellFilter) }
        }

private fun DraftAbility.canExile(n: Int, copies: Int): Boolean {
    val rule = pregameExile ?: return false
    return n >= rule.minimum && (!rule.onePerRevealedCopy || n <= copies)
}

internal fun DraftAbility.mayExile(card: CardDefinition): Boolean =
    pregameExile?.let { CompanionEligibility.matchesPrinted(card, it.filter) } == true
