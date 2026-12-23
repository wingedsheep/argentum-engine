package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.BlockerQuota
import com.wingedsheep.sdk.scripting.MustBeBlocked

val ElvishBard = card("Elvish Bard") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Shaman Bard"
    power = 2
    toughness = 4
    oracleText = "All creatures able to block this creature do so."

    staticAbility {
        ability = MustBeBlocked(quota = BlockerQuota.EVERY)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "87"
        artist = "Susan Van Camp"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62261004-ed32-4865-824a-4320548f4234.jpg?1783947173"
    }
}
