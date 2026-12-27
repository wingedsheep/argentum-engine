package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Reverence = card("Reverence") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Creatures with power 2 or less can't attack you."

    staticAbility {
        ability = CantAttackYou(GroupFilter(GameObjectFilter.Creature.powerAtMost(2)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Ittoku"
        flavorText = "\"Despite the massive forces that allied against him, Konda never once believed he would lose the Kami War.\"\n—Masako the Humorless"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d5e65e1-be52-4023-81cc-ee4948444195.jpg?1783944168"
        ruling("2014-02-01", "Unless some effect explicitly says otherwise, a creature that can’t attack you can still attack a planeswalker you control.")
    }
}
