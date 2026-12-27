package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val ViridianLorebearers = card("Viridian Lorebearers") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Shaman"
    power = 3
    toughness = 3
    oracleText = "{3}{G}, {T}: Target creature gets +X/+X until end of turn, where X is the number of artifacts " +
        "your opponents control."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{G}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        val artifacts = DynamicAmounts.count(Player.EachOpponent, Zone.BATTLEFIELD, GameObjectFilter.Artifact)
        effect = Effects.ModifyStats(artifacts, artifacts, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "99"
        artist = "Darrell Riche"
        flavorText = "A small band of elves pledged many years ago to avoid the Edges of Forgetting. They have remained hidden until now."
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85673b93-39b7-44e1-b27d-b716bde42f0b.jpg?1783944387"
    }
}
