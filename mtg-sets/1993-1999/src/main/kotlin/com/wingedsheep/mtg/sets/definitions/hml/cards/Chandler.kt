package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Chandler = card("Chandler") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Rogue"
    power = 3
    toughness = 3
    oracleText = "{R}{R}{R}, {T}: Destroy target artifact creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}{R}{R}"), Costs.Tap)
        val creature = target(TargetFilter(GameObjectFilter.ArtifactCreature))
        effect = Effects.Destroy(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "69"
        artist = "Douglas Shuler"
        flavorText = "\"Never brag about the latest wonder you've created, students. Chandler might be listening.\"\n—Reveka, Wizard Savant"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4dd3a8e3-9a90-44f4-996c-57242d3c47a5.jpg?1783947284"
    }
}
