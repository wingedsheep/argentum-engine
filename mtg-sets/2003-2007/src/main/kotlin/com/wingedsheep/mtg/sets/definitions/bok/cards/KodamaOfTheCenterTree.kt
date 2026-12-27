package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.soulshift
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val KodamaOfTheCenterTree = card("Kodama of the Center Tree") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Spirit"
    oracleText = "Kodama of the Center Tree's power and toughness are each equal to the number of Spirits you control.\n" +
        "Kodama of the Center Tree has soulshift X, where X is the number of Spirits you control. (When this creature dies, you may return target Spirit card with mana value X or less from your graveyard to your hand.)"

    val spirits = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Spirit")).count()
    dynamicStats(spirits)
    soulshift(spirits)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "131"
        artist = "Jim Murray"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b9264c5-1ecd-48cc-a12d-d4bd8050cfae.jpg?1783944184"
        ruling("2005-02-01", "Soulshift is a leaves the battlefield trigger, so the gamestate is referenced immediately before the Soulshift trigger to determine the value of X. Soulshift X includes Kodama of the Center Tree. So, X is always at least 1.")
        ruling("2005-02-01", "Kodama of the Center Tree can return itself to its owner’s hand if you control five or more Spirits when it is put into a graveyard from the battlefield.")
    }
}
