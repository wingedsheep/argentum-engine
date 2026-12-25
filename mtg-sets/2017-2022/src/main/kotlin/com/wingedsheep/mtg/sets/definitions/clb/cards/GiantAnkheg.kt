package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val GiantAnkheg = card("Giant Ankheg") {
    manaCost = "{6}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Insect"
    power = 8
    toughness = 8
    oracleText = "Trample\n" +
        "Ward {2} (Whenever this creature becomes the target of a spell or ability an opponent controls, " +
        "counter it unless that player pays {2}.)\n" +
        "Other creatures you control have trample and ward {2}."

    keywords(Keyword.TRAMPLE)

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter.OtherCreaturesYouControl)
    }

    staticAbility {
        ability = GrantWard(WardCost.Mana("{2}"), GroupFilter.OtherCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "233"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bc420f2c-09fa-4f90-a1c3-7d151ecaa8b3.jpg?1783922711"
    }
}
