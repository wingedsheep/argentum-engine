package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AnimateLandGroup
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val LivingTerrain = card("Living Terrain") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "Enchanted land is a 5/6 green Treefolk creature that's still a land."

    auraTarget = TargetObject(filter = TargetFilter.Land)

    staticAbility {
        ability = AnimateLandGroup(
            filter = GroupFilter(GameObjectFilter.Land, scope = Scope.AttachedTo),
            power = 5,
            toughness = 6,
            creatureSubtypes = listOf("Treefolk"),
            colors = setOf(Color.GREEN)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "117"
        artist = "Andrew Goldhawk"
        flavorText = "Keldons were accustomed to rugged terrain, but they never expected it to be aggressive."
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64558128-7990-470c-88c9-d47d622e44db.jpg?1783945773"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn’t matter how long the permanent has been a creature.")
        ruling("2004-10-04", "This can be placed on any land, not just Forests.")
        ruling("2004-10-04", "It does give the land a color and creature type, which is unlike most other ways to animate a land.")
    }
}
