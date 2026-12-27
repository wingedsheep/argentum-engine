package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.Duration

/**
 * Add Forecast — [cost], Reveal this card from your hand: [effect][ActivatedAbilityBuilder.effect]
 * (CR 702.57) — the display keyword plus the hand-activated ability.
 *
 * > **CR 702.57b** — "A forecast ability may be activated only during the upkeep step of the card's
 * > owner and only once each turn. The controller of the forecast ability reveals the card with that
 * > ability from their hand as the ability is activated. That player plays with that card revealed in
 * > their hand until it leaves the player's hand or until a step or phase that isn't an upkeep step
 * > begins, whichever comes first."
 *
 * Pure composition: [cost] plus a [Costs.RevealSelf] that lasts [Duration.UntilStepOtherThan] the
 * upkeep, `activateFromZone = Zone.HAND`, and the upkeep and once-each-turn restrictions. The card
 * stays in hand, so it can be cast later or forecast again on the next turn; a card that leaves the
 * hand and comes back is a new object (CR 400.7) and may be forecast again the same turn.
 *
 * [init] configures the targets and effect exactly like `activatedAbility`; the cost and the zone are
 * forecast's own.
 *
 * ```kotlin
 * forecast("{W}{U}") {
 *     effect = Effects.Tap(target(TargetFilter.Creature))
 * }
 * ```
 */
fun CardBuilder.forecast(cost: AbilityCost, init: ActivatedAbilityBuilder.() -> Unit) {
    keywords(Keyword.FORECAST)
    activatedAbility {
        init()
        val revealed = Costs.RevealSelf(until = Duration.UntilStepOtherThan(Step.UPKEEP))
        this.cost = Costs.Composite(((cost as? AbilityCost.Composite)?.costs ?: listOf(cost)) + revealed)
        activateFromZone = Zone.HAND
        restrictions = restrictions + listOf(
            ActivationRestriction.OnlyDuringYourTurn,
            ActivationRestriction.DuringStep(Step.UPKEEP),
            ActivationRestriction.OncePerTurn,
        )
        if (description == null) {
            description = "Forecast — ${cost.description}, ${revealed.description}: " +
                effect?.description.orEmpty().replaceFirstChar { it.uppercase() }
        }
    }
}

/** [forecast] for the usual all-mana cost: `forecast("{1}{W}") { … }`. */
fun CardBuilder.forecast(manaCost: String, init: ActivatedAbilityBuilder.() -> Unit) =
    forecast(Costs.Mana(manaCost), init)
