package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val BelisariusCawl = card("Belisarius Cawl") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Artifact Creature — Human"
    power = 2
    toughness = 4
    oracleText = "Ultima Founding — {T}, Tap two untapped artifacts you control: Create a 2/2 white Astartes " +
        "Warrior creature token with vigilance.\n" +
        "Master of Machines — {T}, Tap X untapped creatures you control: Look at the top X cards of your " +
        "library. You may reveal an artifact card from among them and put it into your hand. Put the rest " +
        "on the bottom of your library in a random order."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.TapPermanents(2, GameObjectFilter.Artifact, excludeSelf = true))
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Astartes", "Warrior"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.VIGILANCE),
            imageUri = "https://cards.scryfall.io/normal/front/2/0/2077e1c1-744b-4379-b4ab-220642873c2d.jpg?1783920668"
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.TapPermanentsVariable(GameObjectFilter.Creature, minCount = 0, excludeSelf = true))
        effect = Patterns.Library.lookAtTopRevealMatchingToHand(
            DynamicAmounts.xValue(), GameObjectFilter.Artifact,
            "You may reveal an artifact and put it into your hand"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "106"
        artist = "Lie Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/102746f5-ba25-45f2-943e-55f9a4458fa7.jpg?1783920865"
    }
}
