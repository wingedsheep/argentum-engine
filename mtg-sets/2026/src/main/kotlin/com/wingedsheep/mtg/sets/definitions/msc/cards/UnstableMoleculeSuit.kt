package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val UnstableMoleculeSuit = card("Unstable Molecule Suit") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+2 and has indestructible.\n" +
        "Equip commander {2}\n" +
        "Equip {4}"

    staticAbility {
        ability = ModifyStats(2, 2, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, Filters.EquippedCreature)
    }

    equipAbility("{2}", quality = "commander", targetFilter = TargetFilter(GameObjectFilter.Creature.youControl().commander()))

    equipAbility("{4}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "116"
        artist = "Jurijus Chitrovas"
        flavorText = "\"Clothes that won't burn off? Finally!\"\n—Human Torch, Johnny Storm"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e24bfd5-1bc1-4c4b-9268-8e3b9829784d.jpg?1783903254"
    }
}
