package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats

val SaddleOfTheCavalier = card("Saddle of the Cavalier") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +3/+3 and can't be blocked by creatures with power 3 or less.\n" +
        "Equip {3}"

    staticAbility {
        ability = ModifyStats(3, 3, Filters.EquippedCreature)
    }

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.powerAtMost(3), Filters.EquippedCreature)
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "251"
        artist = "Franz Vohwinkel"
        flavorText = "\". . . and I will need an equally righteous but slightly smaller saddle for my space hamster companion.\"\n—Minsc, beloved ranger"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7fc8d802-33bd-48c1-bb4f-31fefac85a5a.jpg?1783922704"
        ruling("2022-06-10", "Reducing a creature's power after it has blocked a creature equipped with Saddle of the Cavalier will not remove that blocking creature from combat or make the equipped creature unblocked.")
    }
}
