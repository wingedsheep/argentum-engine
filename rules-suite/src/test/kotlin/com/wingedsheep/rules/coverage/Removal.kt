package com.wingedsheep.rules.coverage

import com.wingedsheep.rules.support.Game
import com.wingedsheep.rules.support.Without
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import java.util.concurrent.ConcurrentHashMap

/**
 * Every ability that simply is there has to stop when its permanent loses all abilities (CR 613.1f) or
 * is turned face down (CR 708.2).
 *
 * No test says so. Instead a rule is played again with the ability taken away, and then has to fail:
 * what it states was that ability's doing. One rule per ability is enough, since others may use the
 * ability in passing, or state what it does *not* do. After a full run [neverStops] is what no rule
 * depended on.
 */
object Removal {
    private val seen: MutableSet<String> = ConcurrentHashMap.newKeySet()
    private val stopped: MutableSet<String> = ConcurrentHashMap.newKeySet()

    val neverStops: List<String> get() = (seen - stopped - EXEMPT.keys).sorted()

    /** Plays [rule] again without each of the abilities its [permanents] showed, unless that ability is known to stop. */
    fun check(permanents: List<CardDefinition>, rule: (Without) -> Unit) = permanents.forEachIndexed { index, card ->
        val ability = abilityOf(card) ?: return@forEachIndexed
        for (how in Without.How.entries) {
            val label = "$ability when its permanent ${how.words}"
            seen += label
            if (label in stopped) continue
            try { rule(Without(index, how)) } catch (_: Throwable) { stopped += label }
        }
    }

    /** The one ability of [card], or null when it has several and a failing rule wouldn't say which mattered. */
    private fun abilityOf(card: CardDefinition): String? =
        (card.script.staticAbilities + card.script.replacementEffects).singleOrNull()
            ?.let { if (it is ConditionalStaticAbility) it.ability else it }?.javaClass?.simpleName

    /** Abilities for which being taken away can't show. Each says why. */
    val EXEMPT: Map<String, String> = buildMap {
        for (ability in listOf("AnimateLandGroup", "GrantAdditionalTypesToGroup", "GrantCardType", "GrantColor", "GrantSubtype", "SetColors", "SetLandTypesForGroup")) {
            put("$ability when its permanent lost its abilities", "types and colors are settled in layers 4 and 5, before abilities are lost in layer 6")
        }
        put("ControlEnchantedPermanent when its permanent lost its abilities", "control is settled in layer 2, before abilities are lost in layer 6")
        for (ability in listOf("EntersOnlyIfPaid", "EntersTapped", "EntersWithChoice", "EntersWithDevour", "OnEnterRun")) {
            put("$ability when its permanent lost its abilities", "it is about this permanent's own entry, which is over by then")
        }
    }
}
