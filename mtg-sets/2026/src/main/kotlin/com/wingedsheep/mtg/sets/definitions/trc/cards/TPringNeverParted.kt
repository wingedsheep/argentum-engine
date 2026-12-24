package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TPringNeverParted = card("T'Pring, Never Parted") {
    manaCost = "{3}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Vulcan Citizen"
    power = 3
    toughness = 3
    oracleText = "Kal-if-fee — When T'Pring enters, choose another target creature you control and target creature " +
        "an opponent controls. You may have the chosen creatures fight each other. Whenever a creature " +
        "that fought this way dies this turn, you draw a card."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val first = target(TargetFilter.CreatureYouControl.other())
        val second = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.May(Effects.IfYouDo(
            Effects.Fight(first, second),
            Effects.CreateDelayedTrigger(trigger = Triggers.self.dies(), watchedTarget = first, effect = Effects.DrawCards(1)) then
                Effects.CreateDelayedTrigger(trigger = Triggers.self.dies(), watchedTarget = second, effect = Effects.DrawCards(1)),
            successCriterion = SuccessCriterion.Performed(SuccessCriterion.Action.FOUGHT)
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "106"
        artist = "Jason Pastrana"
        flavorText = "\"As the years went by, I came to know that I did not want to be the consort of a legend.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c80275f8-eac0-4541-a62c-1bd77f3591dd.jpg?1793281275"
    }
}
