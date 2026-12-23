package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ClockworkGnomes = card("Clockwork Gnomes") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Gnome"
    power = 2
    toughness = 2
    oracleText = "{3}, {T}: Regenerate target artifact creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val creature = target(TargetFilter(GameObjectFilter.ArtifactCreature))
        effect = Effects.Regenerate(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "102"
        artist = "Douglas Shuler"
        flavorText = "\"Until I came to the Floating Isle, I never had to oil the servants.\"\n—Baki, Wizard Attendant"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e0ca2ea-e059-4742-8ce4-22876762048c.jpg?1783947275"
    }
}
