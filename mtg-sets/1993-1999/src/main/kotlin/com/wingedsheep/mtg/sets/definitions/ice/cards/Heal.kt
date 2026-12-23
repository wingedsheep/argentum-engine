package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming

val Heal = card("Heal") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent the next 1 damage that would be dealt to any target this turn.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val recipient = target(Targets.Any)
        effect = Effects.PreventNextDamage(1, recipient) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30"
        artist = "Mark Tedin"
        flavorText = "\"Sometimes even the smallest boon can save a life.\"\n—Halvor Arenson, Kjeldoran Priest"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e6b2704-685e-4c74-875a-25846175e5e4.jpg?1783947524"
        ruling("2009-10-01", "You draw a card at the beginning of the next turn’s upkeep after Heal resolves, regardless of whether 1 damage was actually prevented.")
    }
}
