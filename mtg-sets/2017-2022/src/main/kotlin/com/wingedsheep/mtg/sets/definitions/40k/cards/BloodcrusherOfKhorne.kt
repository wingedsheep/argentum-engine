package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val BloodcrusherOfKhorne = card("Bloodcrusher of Khorne") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Demon Knight"
    power = 3
    toughness = 3
    oracleText = "Trample\n" +
        "Devastating Charge — Other creatures you control have trample."

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter.OtherCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "72★"
        artist = "Games Workshop"
        flavorText = "The Brazen Thunder, foremost of the bloodcrusher legions, are named for the sound they make as they ride into battle."
        imageUri = "https://cards.scryfall.io/normal/front/7/6/763d1bbf-c5bc-4ca7-a4cd-0d2952eb65d0.jpg?1783920893"
    }
}
