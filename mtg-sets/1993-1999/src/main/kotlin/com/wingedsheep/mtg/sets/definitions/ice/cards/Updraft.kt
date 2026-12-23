package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Updraft = card("Updraft") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target creature gains flying until end of turn.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.FLYING, creature) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "105"
        artist = "Allen Williams"
        flavorText = "\"The power of flight has but one equal in battle: surprise. Understanding how to use both is the key to victory.\"\n—Arnjlot Olasson, Sky Mage"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d1bd4e16-27fe-4c7b-ae25-78ed77d8e8e7.jpg?1783947507"
    }
}
