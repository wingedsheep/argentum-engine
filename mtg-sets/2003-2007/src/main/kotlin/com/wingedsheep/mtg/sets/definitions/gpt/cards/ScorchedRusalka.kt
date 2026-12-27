package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ScorchedRusalka = card("Scorched Rusalka") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "{R}, Sacrifice a creature: This creature deals 1 damage to target player or planeswalker."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Sacrifice(GameObjectFilter.Creature))
        val recipient = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(1, recipient)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "74"
        artist = "Luca Zontini"
        flavorText = "Each small blaze she sets jogs her memory, letting her piece together the mystery of her own fiery end."
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f955164-ddb8-484c-a063-967621abce87.jpg"
    }
}
