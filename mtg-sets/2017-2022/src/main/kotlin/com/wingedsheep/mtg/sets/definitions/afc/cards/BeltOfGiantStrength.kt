package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic

val BeltOfGiantStrength = card("Belt of Giant Strength") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature has base power and toughness 10/10.\n" +
        "Equip {10}. This ability costs {X} less to activate, where X is the power of the creature it " +
        "targets."

    staticAbility {
        ability = SetBasePowerToughnessStatic(10, 10)
    }

    equipAbility("{10}", genericCostReduction = DynamicAmounts.targetPower())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Viko Menezes"
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4ef2b9aa-4f7c-4640-bb34-9775e1be0935.jpg?1783926245"
        ruling("2021-07-23", "Belt of Giant Strength will overwrite any previous effects that set the creature's power and toughness to specific numbers. Effects that otherwise modify the equipped creature's power and toughness will still apply no matter when they took effect. The same is true for +1/+1 counters.")
    }
}
