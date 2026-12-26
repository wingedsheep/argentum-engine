package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Whipkeeper = card("Whipkeeper") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dwarf"
    power = 1
    toughness = 1
    oracleText = "{T}: This creature deals damage to target creature equal to the damage already dealt to it this " +
        "turn."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(DynamicAmounts.damageDealtToThisTurn(t), t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "228"
        artist = "Ron Spencer"
        flavorText = "\"If you don't hit your adversaries while they're down, they might get up again.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3d86db25-3ec1-42f3-8b02-2729d50dd201.jpg?1783945221"
        ruling("2004-10-04", "If the creature regenerated during the turn, and thereby had all damage on it removed, the damage before it regenerated was still dealt that turn and will be counted.")
        ruling("2004-10-04", "This counts all damage that was dealt during the turn. This does not include any damage that was prevented.")
    }
}
