package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PulseOfTheTangle = card("Pulse of the Tangle") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Create a 3/3 green Beast creature token. Then if an opponent controls more creatures than you, " +
        "return Pulse of the Tangle to its owner's hand."

    spell {
        effect = Effects.CreateToken(
            power = 3,
            toughness = 3,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Beast")
        ) then Effects.If(
            condition = Conditions.OpponentControlsMoreCreatures,
            then = Effects.ReturnToHand(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "80"
        artist = "Wayne England"
        flavorText = "Before predators or prey, there was life."
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88cf1c67-9edc-42dd-ba7f-96baab25813a.jpg?1783944435"
    }
}
