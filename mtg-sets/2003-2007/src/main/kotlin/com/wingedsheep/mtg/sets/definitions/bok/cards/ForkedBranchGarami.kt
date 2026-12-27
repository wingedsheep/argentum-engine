package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.soulshift
import com.wingedsheep.sdk.model.Rarity

val ForkedBranchGarami = card("Forked-Branch Garami") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spirit"
    power = 4
    toughness = 4
    oracleText = "Soulshift 4, soulshift 4 (When this creature dies, you may return up to two target Spirit cards with mana value 4 or less from your graveyard to your hand.)"

    soulshift(4)
    soulshift(4)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "125"
        artist = "Dany Orizio"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0ff39ae5-a241-4607-903e-201f56c675f9.jpg?1783944184"
        ruling("2005-02-01", "Each soulshift ability can return one Spirit, or both abilities can attempt to return just one Spirit (causing the second ability to be countered).")
        ruling("2005-02-01", "Forked-Branch Garami is special in that it has two soulshift abilities. When it is put into a graveyard from the battlefield, both soulshift abilities trigger.")
    }
}
