package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.BlockTax
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val HeatWave = card("Heat Wave") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {R} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "Blue creatures can't block creatures you control.\n" +
        "Nonblue creatures can't block creatures you control unless their controller pays 1 life for each " +
        "blocking creature they control."

    cumulativeUpkeep(ManaCost.parse("{R}"))

    staticAbility {
        ability = CantBeBlockedBy(
            blockerFilter = GameObjectFilter.Creature.withColor(Color.BLUE),
            filter = GroupFilter.AllCreaturesYouControl
        )
    }

    staticAbility {
        ability = BlockTax(amountPerBlocker = DynamicAmounts.fixed(0), lifePerBlocker = 1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "83"
        artist = "Alan Rabinowitz"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42dd0810-4528-4a88-add8-923bb2057821.jpg?1783946988"
    }
}
