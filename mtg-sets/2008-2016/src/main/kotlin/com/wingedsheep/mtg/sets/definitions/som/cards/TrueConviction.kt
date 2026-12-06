package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * True Conviction
 * {3}{W}{W}{W}
 * Enchantment
 *
 * Creatures you control have double strike and lifelink.
 */
val TrueConviction = card("True Conviction") {
    manaCost = "{3}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Creatures you control have double strike and lifelink."

    staticAbility {
        ability = GrantKeyword(Keyword.DOUBLE_STRIKE, GroupFilter.AllCreaturesYouControl)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.LIFELINK, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Svetlin Velinov"
        flavorText = "Dozens of spells known only to the Auriok elders were lost, but the next generation, galvanized by war, devised even more potent magic."
        imageUri = "https://cards.scryfall.io/normal/front/2/3/23a1d384-1b36-42d0-957f-48103f9cdbdd.jpg?1783941741"
    }
}
