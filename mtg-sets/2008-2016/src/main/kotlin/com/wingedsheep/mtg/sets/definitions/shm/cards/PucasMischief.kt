package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Puca's Mischief
 * {3}{U}
 * Enchantment
 *
 * At the beginning of your upkeep, you may exchange control of target nonland permanent you
 * control and target nonland permanent an opponent controls with equal or lesser mana value.
 *
 * - The second target's filter reads the first target's mana value, so the targets are chosen
 *   in order and only a first target with a legal partner is offered (2008-05-01 ruling).
 * - The "may" is the exchange, not the targeting: targets are still chosen when the trigger is
 *   put on the stack, and the choice to exchange is made on resolution.
 */
val PucasMischief = card("Puca's Mischief") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, you may exchange control of target nonland permanent you control and target nonland permanent an opponent controls with equal or lesser mana value."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        optional = true
        description = "You may exchange control of the two targeted nonland permanents."
        val yours = target(TargetFilter.NonlandPermanent.youControl())
        val theirs = target(TargetFilter.NonlandPermanent.opponentControls().manaValueAtMostEntity(yours))
        effect = Effects.ExchangeControl(yours, theirs)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Scott Altmann"
        imageUri = "https://cards.scryfall.io/normal/front/8/3/8380bd90-35f2-4936-995b-af6427f61752.jpg?1783942759"
        ruling("2008-05-01", "You choose two targets such that as a set, all of the targeting conditions are met. That means, for example, that if you control a nonland permanent whose mana value is lower than any of your opponents' nonland permanents, you can't choose it as a target. (If you did, you'd be unable to choose a second target.)")
        ruling("2008-05-01", "Even if you don't plan on exchanging control of any permanents, if you can choose two legal targets when the ability triggers, you must do so. If you can't, then you don't choose any targets.")
        ruling("2008-05-01", "If either one of the targets becomes illegal (because it leaves the battlefield or for any other reason) by the time the ability resolves, the exchange won't happen. If both targets become illegal, the ability doesn't resolve.")
    }
}
