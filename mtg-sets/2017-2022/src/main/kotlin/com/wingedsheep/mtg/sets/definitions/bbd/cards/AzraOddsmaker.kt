package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val AzraOddsmaker = card("Azra Oddsmaker") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Azra Warrior"
    power = 3
    toughness = 3
    oracleText = "At the beginning of combat on your turn, you may discard a card. If you do, choose a creature. Whenever that creature deals combat damage to a player this turn, you draw two cards."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.May(Effects.IfYouDo(
            Effects.Discard(1),
            Effects.Pipeline {
                val creature = selectTarget(TargetObject(filter = TargetFilter.Creature), nonTargeting = true)
                run(Effects.CreateDelayedTrigger(
                    trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer),
                    watchedTarget = creature.asTarget,
                    effect = Effects.DrawCards(2)
                ))
            }
        ))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "75"
        artist = "Josh Hass"
        flavorText = "\"I never give odds on my own fights. Unless, of course, you want to bet *against* me . . .\""
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f5e6a5a-18ee-438f-ab16-694e19a2410e.jpg?1783934852"
    }
}
