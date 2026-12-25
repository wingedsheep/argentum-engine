package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.EmitKeywordCostPaidEventEffect
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/** The tail of every paid cumulative upkeep: announces the payment, for `keywordCostPaid`. */
private val upkeepPaid = EmitKeywordCostPaidEventEffect(Keyword.CUMULATIVE_UPKEEP)

/**
 * Add Cumulative upkeep [cost] (CR 702.24) — the display keyword plus the triggered ability it
 * abbreviates:
 *
 * > **CR 702.24a** — "Cumulative upkeep [cost]" means "At the beginning of your upkeep, if this
 * > permanent is on the battlefield, put an age counter on this permanent. Then you may pay [cost]
 * > for each age counter on it. If you don't, sacrifice it." … either the entire set of costs is
 * > paid, or none of them is paid. Partial payments aren't allowed.
 *
 * Pure composition, one triggered ability per call:
 *  - `Triggers.you.beginningOf(UPKEEP)` with the intervening `if` [Conditions.SourceInZone]
 *    (BATTLEFIELD), so a permanent that left with the trigger on the stack does nothing;
 *  - [Effects.AddCounters] one [CounterType.AGE] counter on itself, then
 *  - [Effects.MayPay] of `cost × age counters` as one [Effects.PayDynamicMana] — counted at
 *    resolution, after the new counter, and all-or-nothing — whose `otherwise` sacrifices it.
 *    An unaffordable total skips the prompt straight to the sacrifice.
 *
 * Paying announces itself once, however many age counters were paid for, so "whenever you pay this
 * permanent's cumulative upkeep" is `Triggers.self.keywordCostPaid(Keyword.CUMULATIVE_UPKEEP, by =
 * Player.You)` (Hibernation's End). The nonmana and life builders below announce it the same way.
 *
 * Multiple calls add multiple abilities, which trigger separately and each count *all* the age
 * counters on the permanent when they resolve (CR 702.24b).
 *
 * The full mana cost is paid at once, including mixed costs such as {U}{R}. A choice of colors
 * ("cumulative upkeep {W} or {U}") is one hybrid pip, so the choice is made separately for each age
 * counter (CR 702.24a); pass the printed wording as [costText].
 *
 * [rewardedColors] are colors another ability counts among the mana spent ("for each {B} or {R} spent
 * this way", Balduvian Fallen), read with `ManaPayment.KEYWORD_COST`: the payer then picks the sources.
 */
fun CardBuilder.cumulativeUpkeep(
    cost: ManaCost,
    costText: String = cost.toString(),
    rewardedColors: Set<Color> = emptySet(),
    whenUnpaid: (TargetedEffectBuilder.(ageCounters: DynamicAmount) -> Unit)? = null
) {
    triggeredAbilities += cumulativeUpkeepAbility(cost, costText, rewardedColors, whenUnpaid)
    keywordSet.add(Keyword.CUMULATIVE_UPKEEP)
}

/** The same cumulative upkeep trigger for a token's copiable abilities. */
fun cumulativeUpkeepAbility(
    cost: ManaCost,
    costText: String = cost.toString(),
    rewardedColors: Set<Color> = emptySet(),
    whenUnpaid: (TargetedEffectBuilder.(ageCounters: DynamicAmount) -> Unit)? = null
): TriggeredAbility {
    require(cost.cmc > 0 && cost.symbols.all {
        it is ManaSymbol.Generic || it is ManaSymbol.Colored || it is ManaSymbol.Hybrid || it is ManaSymbol.Snow
    }) {
        "Cumulative upkeep requires a positive mana cost of generic, colored, hybrid or snow symbols"
    }
    val age = DynamicAmounts.countersOn(EffectTarget.Self, CounterType.AGE)
    val sacrifice = Effects.SacrificeTarget(EffectTarget.Self)
    // Capture the count before the sacrifice takes the source off the battlefield.
    // The unpaid trigger chooses its own targets on the stack after upkeep resolves.
    val unpaid = if (whenUnpaid == null) sacrifice else Effects.Pipeline {
        val count = storeNumber(age)
        run(Effects.ReflexiveTrigger(action = sacrifice, optional = false) {
            whenUnpaid(count.amount)
        })
    }
    return upkeepAbility(
        cost = Effects.PayDynamicMana(age, costPerUnit = cost, cumulativeUpkeep = true, rewardedColors = rewardedColors),
        prompt = "Pay cumulative upkeep ($costText for each age counter), or sacrifice this permanent?",
        text = "Cumulative upkeep $costText (At the beginning of your upkeep, put an age counter on " +
            "this permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)",
        unpaid = unpaid,
    )
}

/** CR 702.24a around one all-or-nothing [cost] for every age counter, which the player must be able to afford. */
private fun upkeepAbility(
    cost: Effect,
    prompt: String,
    text: String,
    unpaid: Effect = Effects.SacrificeTarget(EffectTarget.Self),
): TriggeredAbility = grantedTriggeredAbility {
    trigger = Triggers.you.beginningOf(Step.UPKEEP)
    interveningIf = Conditions.SourceInZone(Zone.BATTLEFIELD)
    effect = Effects.AddCounters(CounterType.AGE, 1, EffectTarget.Self) then
        Effects.MayPay(cost = cost, then = upkeepPaid, otherwise = unpaid, descriptionOverride = prompt)
    description = text
}

/**
 * Nonmana cumulative upkeep. [cost] describes the entire payment, evaluated after adding
 * the age counter. An unaffordable [canPay] skips the offer; with no age counters (Solemnity) there is
 * nothing to pay, so it isn't asked. [whenUnpaid] goes on the stack
 * separately, so the permanent has already been sacrificed when players can respond.
 */
fun CardBuilder.cumulativeUpkeep(
    cost: Effect,
    costText: String,
    whenUnpaid: Effect? = null,
    canPay: Condition? = null,
) {
    keywordSet.add(Keyword.CUMULATIVE_UPKEEP)
    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.SourceInZone(Zone.BATTLEFIELD)
        val sacrifice = Effects.SacrificeTarget(EffectTarget.Self)
        val unpaid = whenUnpaid?.let {
            Effects.ReflexiveTrigger(action = sacrifice, reflexiveEffect = it, optional = false)
        } ?: sacrifice
        val offer = Effects.May(
            effect = cost then upkeepPaid,
            otherwise = unpaid,
            prompt = "Pay cumulative upkeep ($costText for each age counter), or sacrifice this permanent?",
        )
        effect = Effects.AddCounters(CounterType.AGE, 1, EffectTarget.Self) then
            (canPay?.let {
                val nothingToPay = Conditions.Not(Conditions.SourceHasCounter(CounterType.AGE))
                Effects.If(Conditions.Any(nothingToPay, it), offer, unpaid)
            } ?: offer)
        description = "Cumulative upkeep—$costText."
    }
}

/**
 * Pay [life] life, optionally together with [mana], for each age counter. Use one may-pay
 * gate so the player must be able to afford both parts before either one is collected.
 */
fun CardBuilder.cumulativeUpkeepLife(life: Int, mana: ManaCost? = null) {
    keywordSet.add(Keyword.CUMULATIVE_UPKEEP)
    triggeredAbilities += cumulativeUpkeepLifeAbility(life, mana)
}

/** The same life-paying trigger for a permanent that is granted it (Decomposition). */
fun cumulativeUpkeepLifeAbility(life: Int, mana: ManaCost? = null): TriggeredAbility {
    require(life > 0)
    val age = DynamicAmounts.countersOn(EffectTarget.Self, CounterType.AGE)
    val lifeCost = Effects.PayDynamicLife(age * life)
    val text = (mana?.let { "$it and " } ?: "") + "$life life"
    return upkeepAbility(
        cost = if (mana == null) lifeCost else
            Effects.PayDynamicMana(age, costPerUnit = mana, cumulativeUpkeep = true) then lifeCost,
        prompt = "Pay $text for each age counter, or sacrifice this permanent?",
        text = "Cumulative upkeep—Pay $text.",
    )
}

/**
 * "Cumulative upkeep—Sacrifice a creature." ([filter]): that many different permanents at once, chosen
 * on payment. Only permanents that can be sacrificed count towards affording it; the source may be one.
 */
fun CardBuilder.cumulativeUpkeepSacrifice(filter: GameObjectFilter, costText: String) {
    keywordSet.add(Keyword.CUMULATIVE_UPKEEP)
    triggeredAbilities += upkeepAbility(
        cost = Effects.Sacrifice(filter, DynamicAmounts.countersOnSelf(CounterType.AGE), EffectTarget.Controller),
        prompt = "Pay cumulative upkeep ($costText for each age counter), or sacrifice this permanent?",
        text = "Cumulative upkeep—$costText.",
    )
}
