package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SerrasBlessing = card("Serra's Blessing") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Creatures you control have vigilance. (Attacking doesn't cause them to tap.)"

    staticAbility { ability = GrantKeyword(Keyword.VIGILANCE, GroupFilter.AllCreaturesYouControl) }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "25"
        artist = "Rebecca Guay"
        flavorText = "\"I have seen your strength imbued in angels' wings, and I have felt your sorrow rain down on the ruins brought by the Lord of the Wastes.\"\n—Hanna, *Weatherlight* navigator"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/2794cca9-3df0-4864-8a98-4de71a2bcf17.jpg?1783946745"
    }
}
