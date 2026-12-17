package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

/**
 * Add Echo [cost] (CR 702.30) — the display keyword plus the triggered ability it abbreviates:
 *
 * > **CR 702.30a** — "Echo [cost]" means "At the beginning of your upkeep, if this permanent came
 * > under your control since the beginning of your last upkeep, sacrifice it unless you pay [cost]."
 *
 * [cost] is any [PayCost]: mana (`Costs.pay.Mana("{1}{R}")`, or the [ManaCost] overload), "Echo—Discard
 * a card" (`Costs.pay.Discard()`, Deepcavern Imp), "Echo—Sacrifice two lands".
 *
 * Pure composition:
 *  - `Triggers.you.beginningOf(UPKEEP)` with the intervening `if` "on the battlefield and *not*
 *    [GameObjectFilter.controlledSinceYourLastUpkeep]" — so it asks on the first upkeep after it
 *    entered or changed control, never again while you keep controlling it, and again after it
 *    leaves your control and comes back (a new controller, or a blink, owes the echo anew);
 *  - [Effects.PayOrSuffer] of [cost] whose suffer sacrifices it. An unaffordable cost skips the
 *    prompt straight to the sacrifice. Marked as Echo's cost (`keyword = Keyword.ECHO`), so paying
 *    announces it, for "when this creature's echo cost is paid"
 *    (`Triggers.self.keywordCostPaid(Keyword.ECHO)`, Shah of Naar Isle), and a
 *    [com.wingedsheep.sdk.scripting.FreeKeywordCosts] grant offers {0} instead (Thick-Skinned Goblin).
 */
fun CardBuilder.echo(cost: PayCost) {
    // Mana is printed after a space ("Echo {1}{R}"), any other cost after a dash ("Echo—Discard a card").
    val mana = ((cost as? PayCost.Atom)?.atom as? CostAtom.Mana)?.cost
    val printed = mana?.let { "Echo $it" } ?: "Echo—${cost.description.replaceFirstChar { it.uppercase() }}."
    keywordSet.add(Keyword.ECHO)
    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.All(
            Conditions.SourceInZone(Zone.BATTLEFIELD),
            Conditions.Not(Conditions.SourceMatches(GameObjectFilter.Any.controlledSinceYourLastUpkeep())),
        )
        effect = Effects.PayOrSuffer(
            cost = cost,
            suffer = SacrificeSelfEffect,
            keyword = Keyword.ECHO,
        )
        description = "$printed (At the beginning of your upkeep, if this came under your control since " +
            "the beginning of your last upkeep, sacrifice it unless you pay its echo cost.)"
    }
}

/** Echo with a mana [cost] — "Echo {1}{R}". */
fun CardBuilder.echo(cost: ManaCost) = echo(Costs.pay.Mana(cost))
