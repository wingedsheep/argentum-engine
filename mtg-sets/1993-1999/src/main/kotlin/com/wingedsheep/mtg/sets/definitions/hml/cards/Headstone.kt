package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Headstone = card("Headstone") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Exile target card from a graveyard.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val card = target(TargetFilter.CardInGraveyard)
        effect = Effects.Exile(card) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "David A. Cherry"
        flavorText = "\"Your headstone is the last page in the book of your life.\"\n—Murat, Death Speaker"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2fdae7fa-1076-4ff3-b771-fc3f5d9ba89f.jpg?1783947289"
    }
}
