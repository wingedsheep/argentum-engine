package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DrillSkimmer = card("Drill-Skimmer") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Thopter"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "This creature has shroud as long as you control another artifact creature. (It can't be the " +
        "target of spells or abilities.)"

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.SHROUD, GroupFilter.source()),
            condition = Conditions.YouControl(GameObjectFilter.ArtifactCreature, excludeSelf = true)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "118"
        artist = "Mark Zug"
        flavorText = "In close proximity, their magnetic energies merge and form a field of protection."
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b60dc6a-3b38-4dde-9dd4-aa49a53f29ae.jpg?1783944425"
    }
}
