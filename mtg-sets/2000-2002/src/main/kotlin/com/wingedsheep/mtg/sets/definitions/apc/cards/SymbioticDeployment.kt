package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SkipStepOrPhase

val SymbioticDeployment = card("Symbiotic Deployment") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Skip your draw step.\n" +
        "{1}, Tap two untapped creatures you control: Draw a card."

    staticAbility {
        ability = SkipStepOrPhase(TurnPart.DRAW_STEP)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.TapPermanents(count = 2, filter = GameObjectFilter.Creature))
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "88"
        artist = "Kev Walker"
        flavorText = "\"You know your orders. I know your hearts. Now the stronghold will know defeat.\"\n—Eladamri"
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a6e2b7e9-d52b-478e-b118-e890a81fd471.jpg?1783945338"
    }
}
