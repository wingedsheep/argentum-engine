package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.effects.PayDynamicManaCostEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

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
 * Multiple calls add multiple abilities, which trigger separately and each count *all* the age
 * counters on the permanent when they resolve (CR 702.24b).
 *
 * The full mana cost is paid at once, including mixed costs such as {U}{R}.
 */
fun CardBuilder.cumulativeUpkeep(cost: ManaCost) {
    require(cost.cmc > 0 && cost.symbols.all { it is ManaSymbol.Generic || it is ManaSymbol.Colored }) {
        "Cumulative upkeep requires a positive generic or colored mana cost"
    }
    val age = DynamicAmounts.countersOn(EffectTarget.Self, CounterType.AGE)
    val payment = when {
        cost.symbols.all { it is ManaSymbol.Generic } -> Effects.PayDynamicMana(age * cost.cmc)
        cost.symbols.all { it is ManaSymbol.Colored } && cost.colors.size == 1 ->
            Effects.PayDynamicMana(age * cost.cmc, color = cost.colors.single())
        else -> PayDynamicManaCostEffect(age, costPerUnit = cost)
    }
    keywordSet.add(Keyword.CUMULATIVE_UPKEEP)
    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.SourceInZone(Zone.BATTLEFIELD)
        effect = Effects.AddCounters(CounterType.AGE, 1, EffectTarget.Self) then
            Effects.MayPay(
                cost = payment,
                then = Effects.Nothing,
                otherwise = Effects.SacrificeTarget(EffectTarget.Self),
                descriptionOverride = "Pay cumulative upkeep ($cost for each age counter), or sacrifice this permanent?",
            )
        description = "Cumulative upkeep $cost (At the beginning of your upkeep, put an age counter on " +
            "this permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)"
    }
}
