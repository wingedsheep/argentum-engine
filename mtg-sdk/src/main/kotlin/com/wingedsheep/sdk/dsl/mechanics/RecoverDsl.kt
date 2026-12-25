package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.PayManaCostEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Add Recover [cost] (CR 702.59) — the display keyword plus the triggered ability it abbreviates:
 *
 * > **CR 702.59a** — Recover is a triggered ability that functions only while the card with recover
 * > is in a player's graveyard. "Recover [cost]" means "When a creature is put into your graveyard
 * > from the battlefield, you may pay [cost]. If you do, return this card from your graveyard to
 * > your hand. Otherwise, exile this card."
 *
 * Pure composition:
 *  - a `dies` trigger on a creature *owned* by you ("your graveyard" is ownership, not control),
 *    active only in the graveyard. The card must be there before the creature dies, so it sees
 *    neither its own death, nor a creature dying alongside it, nor one its own spell destroys;
 *  - [Effects.MayPay] of [cost], whose `then` returns the card and whose `otherwise` exiles it. A
 *    cost that can't be paid skips the prompt straight to the exile. Both moves only find the card
 *    in the graveyard: when two creatures die together, declining the second trigger doesn't exile
 *    the card the first one returned to hand.
 *
 * [cost] is any payment [Effects.MayPay] takes, with [costText] its printed wording: Garza's
 * Assassin's "Recover—Pay half your life, rounded up." is `recover(Effects.PayDynamicLife(
 * DynamicAmounts.lifeTotal(Player.You) divRoundedUp 2), "Pay half your life, rounded up")`.
 */
fun CardBuilder.recover(cost: Effect, costText: String) {
    recover(cost, printed = "Recover—$costText.", payment = costText.replaceFirstChar { it.lowercase() })
}

/** Recover with a mana [cost] — "Recover {1}{B}{B}". */
fun CardBuilder.recover(cost: ManaCost) {
    recover(PayManaCostEffect(cost), printed = "Recover $cost", payment = "pay $cost")
}

private fun CardBuilder.recover(cost: Effect, printed: String, payment: String) {
    val offer = "you may $payment. If you do, return this card from your graveyard to your hand. " +
        "Otherwise, exile this card."
    keywordSet.add(Keyword.RECOVER)
    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.ownedByYou()).dies()
        triggerZone = Zone.GRAVEYARD
        effect = Effects.MayPay(
            cost = cost,
            then = Effects.Move(EffectTarget.Self, Zone.HAND, fromZone = Zone.GRAVEYARD),
            otherwise = Effects.Move(EffectTarget.Self, Zone.EXILE, fromZone = Zone.GRAVEYARD),
            descriptionOverride = offer.replaceFirstChar { it.uppercase() },
        )
        description = "$printed (When a creature is put into your graveyard from the battlefield, $offer)"
    }
}
