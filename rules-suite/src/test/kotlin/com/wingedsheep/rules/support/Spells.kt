package com.wingedsheep.rules.support

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetRequirement

/* The few spells that most tests use as a tool rather than as their subject. All are free instants. */

/** "Destroy target permanent." */
val destroySpell = targeting(TargetFilter.Permanent) { Effects.Destroy(it) }

/** "Counter target spell." */
val counterSpell = targeting(TargetFilter.SpellOnStack) { Effects.CounterSpell() }

/** "This spell deals [amount] damage to any target." */
fun damageSpell(amount: Int, cost: String = "{0}"): CardDefinition = instant(cost) {
    val any = target(Targets.Any)
    effect = Effects.DealDamage(amount, any)
}

/** A free instant with one target, doing [effect] to it. */
fun targeting(filter: TargetFilter, cost: String = "{0}", effect: (EffectTarget) -> Effect): CardDefinition =
    instant(cost) {
        val chosen = target(filter)
        this.effect = effect(chosen)
    }

/** A free instant that just does [effect]. */
fun spell(effect: Effect, cost: String = "{0}"): CardDefinition = instant(cost) { this.effect = effect }

/** Casts for the alternative cost of [type]: `casts(card, paying = "{1}", with = via(FLASHBACK))`. */
fun via(type: AlternativeCostType, costs: AdditionalCostPayment? = null): CastSpell.() -> CastSpell =
    { copy(useAlternativeCost = true, alternativeCostType = type, additionalCostPayment = costs) }

/** Casts paying the optional additional cost recorded in [slot], [times] times. */
fun paying(slot: ChoiceSlot, times: Int = 1, costs: AdditionalCostPayment? = null): CastSpell.() -> CastSpell =
    { copy(declaredCostSlot = slot, declaredCostTimes = times, additionalCostPayment = costs) }

/**
 * An additional cost paid by sacrificing, tapping, returning, ... the permanents and cards named.
 * [choosing] is for costs met by any number of permanents ("tap any number of creatures you control").
 */
fun costs(
    sacrificing: List<Obj> = emptyList(),
    tapping: List<Obj> = emptyList(),
    choosing: List<Obj>? = null,
    returning: List<Obj> = emptyList(),
    exiling: List<Obj> = emptyList(),
    discarding: List<Obj> = emptyList(),
    revealing: List<Obj> = emptyList(),
    beholding: List<Obj> = emptyList(),
    puttingOnLibrary: List<Obj> = emptyList(),
    puttingCountersOn: List<Obj> = emptyList(),
    blighting: List<Obj> = emptyList(),
) = AdditionalCostPayment(
    sacrificedPermanents = sacrificing.map { it.id },
    tappedPermanents = tapping.map { it.id },
    variableCostPermanents = choosing?.map { it.id },
    bouncedPermanents = returning.map { it.id },
    exiledCards = exiling.map { it.id },
    discardedCards = discarding.map { it.id },
    revealedCards = revealing.map { it.id },
    beheldCards = beholding.map { it.id },
    cardsPutOnLibrary = puttingOnLibrary.map { it.id },
    counterPlacementTargets = puttingCountersOn.map { it.id },
    blightTargets = blighting.map { it.id },
)

/** "You gain [amount] life", the plainest way to see that something resolved, and how many times. */
fun gainLife(amount: Int = 1): Effect = Effects.GainLife(amount)

/* One-shot effects, tested bare: the seat casts a free instant that does just this, and it resolves. */

fun Seat.does(effect: Effect): Obj = resolves(spell(effect))

/** "Do [effect] to target ...", whatever [target] is: a player, a permanent, a card in a graveyard or in exile, or a spell. */
fun Seat.does(target: Target, effect: (EffectTarget) -> Effect): Obj =
    resolves(instant { this.effect = effect(target(targetable(target))) }, target)

fun Seat.does(first: Target, second: Target, effect: (EffectTarget, EffectTarget) -> Effect): Obj =
    resolves(instant { this.effect = effect(target(targetable(first)), target(targetable(second))) }, first, second)

private fun targetable(target: Target): TargetRequirement = when ((target as? Obj)?.zone) {
    null -> Targets.Player
    Zone.STACK -> TargetObject(filter = TargetFilter.SpellOnStack)
    Zone.BATTLEFIELD -> TargetObject(filter = TargetFilter.Permanent)
    else -> TargetObject(filter = TargetFilter(GameObjectFilter.Any, zone = target.zone!!))
}
