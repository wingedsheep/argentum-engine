package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Joven = card("Joven") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Rogue"
    power = 3
    toughness = 3
    oracleText = "{R}{R}{R}, {T}: Destroy target noncreature artifact."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}{R}{R}"), Costs.Tap)
        val artifact = target(TargetFilter(GameObjectFilter.Artifact.notCreature()))
        effect = Effects.Destroy(artifact)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "77"
        artist = "Douglas Shuler"
        flavorText = "\"Joven, you're almost as good a thief as I. But Eron hates you even more.\"\n—Chandler"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0dabe3af-cd5b-461e-95a4-aad046646419.jpg?1783947283"
    }
}
