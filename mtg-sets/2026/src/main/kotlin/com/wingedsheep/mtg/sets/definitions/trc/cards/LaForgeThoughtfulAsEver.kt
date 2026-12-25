package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val LaForgeThoughtfulAsEver = card("La Forge, Thoughtful as Ever") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Artificer"
    power = 2
    toughness = 4
    oracleText = "{T}: For each permanent you control that you've put a counter on this turn, create a 1/1 blue " +
        "Faerie creature token with flying."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.receivedCounterThisTurn(placedByController = true)).count(),
            creatureTypes = setOf("Faerie"),
            colors = setOf(Color.BLUE),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/d/1/d1c0556e-ba3c-4a8e-b704-8eaa7c4dba1c.jpg?1783908591"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "188"
        artist = "Alexander Gering"
        imageUri = "https://cards.scryfall.io/normal/front/0/9/09ee57fa-c301-4278-9db6-8d6ebab7ce38.jpg?1793187674"
    }
}
