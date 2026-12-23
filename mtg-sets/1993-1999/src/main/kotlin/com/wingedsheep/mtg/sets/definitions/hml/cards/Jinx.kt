package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Jinx = card("Jinx") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target land becomes the basic land type of your choice until end of turn.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val land = target(TargetFilter.Land)
        effect = Effects.Pipeline {
            val type = chooseOption(OptionType.BASIC_LAND_TYPE)
            run(Effects.SetLandType(target = land, fromChosen = type, duration = Duration.EndOfTurn))
        } then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "29"
        artist = "Mike Kimble"
        flavorText = "\"What wizards upset, the land soon rights.\"\n—Gemma, Willow Priestess"
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f81fca41-2315-4d12-b05c-d921a4c3c19e.jpg?1783947297"
    }
}
