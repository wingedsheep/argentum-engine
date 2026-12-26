package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.UntapLimitPerStep

val Crackdown = card("Crackdown") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Nonwhite creatures with power 3 or greater don't untap during their controllers' untap steps."

    staticAbility {
        ability = UntapLimitPerStep(GameObjectFilter.Creature.notColor(Color.WHITE).powerAtLeast(3), 0)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Rebecca Guay"
        flavorText = "\"There is no place for mercy in defense of our lives.\"\n—Ta-Spon, Cho-Arrim executioner"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a7009fd8-1d80-41bb-a1b0-fea9c909c63d.jpg?1783945982"
    }
}
