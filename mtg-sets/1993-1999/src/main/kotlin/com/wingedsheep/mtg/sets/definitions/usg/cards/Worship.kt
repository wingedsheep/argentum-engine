package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LifeLossFloor

val Worship = card("Worship") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "If you control a creature, damage that would reduce your life total to less than 1 reduces it to " +
        "1 instead."

    replacementEffect(LifeLossFloor(restrictions = listOf(Conditions.YouControl(GameObjectFilter.Creature))))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Mark Zug"
        flavorText = "\"Believe in the ideal, not the idol.\"\n—Serra"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/908781a0-1ba4-4027-bd9d-13f9faf08686.jpg?1783946364"
        ruling("2004-10-04", "Worship does not prevent damage. It causes some damage to be unable to lower your life total. So any damage rendered useless by Worship was still dealt and is counted by effects that track the amount of damage done to a player. In addition, Worship does not prevent loss of life, so loss of life bypasses Worship.")
        ruling("2004-10-04", "It reduces your life total to 1, not the damage to 1.")
    }
}
