package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MyrMatrix = card("Myr Matrix") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Indestructible (Effects that say \"destroy\" don't destroy this artifact.)\n" +
        "Myr creatures get +1/+1.\n" +
        "{5}: Create a 1/1 colorless Myr artifact creature token."

    keywords(Keyword.INDESTRUCTIBLE)

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.withSubtype("Myr")))
    }

    activatedAbility {
        cost = Costs.Mana("{5}")
        effect = Effects.CreateToken(1, 1, creatureTypes = setOf("Myr"), artifactToken = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "132"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a1af62e-d566-4f39-a467-244602c9240b.jpg?1783944421"
    }
}
