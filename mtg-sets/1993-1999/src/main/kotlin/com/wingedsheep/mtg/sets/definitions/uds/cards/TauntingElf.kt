package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.BlockerQuota
import com.wingedsheep.sdk.scripting.MustBeBlocked

val TauntingElf = card("Taunting Elf") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf"
    power = 0
    toughness = 1
    oracleText = "All creatures able to block this creature do so."

    staticAbility {
        ability = MustBeBlocked(quota = BlockerQuota.EVERY)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "122"
        artist = "Scott M. Fischer"
        flavorText = "Much to Multani's chagrin, Rofellos gleefully tutored Yavimaya's elves on the rudest and most vulgar words spoken in Llanowar."
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85bfa6b9-c898-4bb6-a444-6cf336bfb260.jpg?1783946059"
    }
}
