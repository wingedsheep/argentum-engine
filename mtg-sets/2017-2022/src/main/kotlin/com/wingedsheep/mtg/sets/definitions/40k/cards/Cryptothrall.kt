package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Cryptothrall = card("Cryptothrall") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 3
    toughness = 3
    oracleText = "Protector — Other artifact creatures you control have hexproof."

    staticAbility {
        ability = GrantKeyword(Keyword.HEXPROOF, GroupFilter(GameObjectFilter.ArtifactCreature.youControl(), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "155"
        artist = "Henry Peters"
        flavorText = "Bound to a cryptek, the cryptothrall exists for one reason: to defend its master to the death."
        imageUri = "https://cards.scryfall.io/normal/front/0/8/086d94a0-763e-495e-b952-5c13383657c9.jpg?1783920823"
    }
}
