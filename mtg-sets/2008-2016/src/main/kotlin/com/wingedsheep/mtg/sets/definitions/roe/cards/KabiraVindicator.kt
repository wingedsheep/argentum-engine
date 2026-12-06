package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Kabira Vindicator
 * {3}{W}
 * Creature — Human Knight
 * 2/4
 *
 * Level up {2}{W} ({2}{W}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 2-4 — 3/6, Other creatures you control get +1/+1.
 * LEVEL 5+ — 4/8, Other creatures you control get +2/+2.
 */
val KabiraVindicator = card("Kabira Vindicator") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    oracleText = "Level up {2}{W} ({2}{W}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 2-4\n3/6\nOther creatures you control get +1/+1.\n" +
        "LEVEL 5+\n4/8\nOther creatures you control get +2/+2."
    power = 2
    toughness = 4

    levelUp("{2}{W}")
    levelStriation(2, 4, power = 3, toughness = 6) {
        staticAbility(ModifyStats(1, 1, GroupFilter.OtherCreaturesYouControl))
    }
    levelStriation(5, power = 4, toughness = 8) {
        staticAbility(ModifyStats(2, 2, GroupFilter.OtherCreaturesYouControl))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "28"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d31551a-ab7a-4e49-b545-77afb3be72d3.jpg?1783942007"
    }
}
