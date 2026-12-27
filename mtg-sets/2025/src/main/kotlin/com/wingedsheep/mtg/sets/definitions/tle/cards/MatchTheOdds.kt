package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CREATED_TOKENS
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MatchTheOdds = card("Match the Odds") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery — Lesson"
    oracleText = "Create a 1/1 white Ally creature token. Put a +1/+1 counter on it for each creature your opponents " +
        "control."

    spell {
        effect = Effects.CreateToken(1, 1, setOf(Color.WHITE), setOf("Ally"), count = 1) then
            Effects.AddDynamicCounters(
                CounterType.PLUS_ONE_PLUS_ONE,
                DynamicAmounts.battlefield(Player.EachOpponent, GameObjectFilter.Creature).count(),
                EffectTarget.PipelineTarget(CREATED_TOKENS, 0)
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "253"
        artist = "Eilene Cherie"
        flavorText = "\"Here's your chance, Earthbenders! Take it! Your fate is in your own hands!\"\n—Katara"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28494ff6-efb7-4d3b-a7b3-21425df80490.jpg?1783904774"
    }
}
