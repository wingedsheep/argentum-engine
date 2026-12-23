package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val FaerieNoble = card("Faerie Noble") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Faerie Noble"
    power = 1
    toughness = 2
    oracleText = "Flying\n" +
        "Other Faerie creatures you control get +0/+1.\n" +
        "{T}: Other Faerie creatures you control get +1/+0 until end of turn."

    keywords(Keyword.FLYING)

    val others = GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.FAERIE).youControl(), excludeSelf = true)
    staticAbility {
        ability = ModifyStats(0, 1, others)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Patterns.Group.modifyStatsForAll(1, 0, others)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "86"
        artist = "Susan Van Camp"
        flavorText = "\"Faeries talk all in riddles and tricky bits, 'cept the Nobles. Now, *there's* some straight talkers.\"\n—Joskun, An-Havva Constable"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00f8931e-6402-483c-a9e8-63ee344c36a7.jpg?1783947280"
    }
}
