package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats

/**
 * Divinity of Pride
 * {W/B}{W/B}{W/B}{W/B}{W/B}
 * Creature — Spirit Avatar
 * 4/4
 * Flying, lifelink
 * This creature gets +4/+4 as long as you have 25 or more life.
 */
val DivinityOfPride = card("Divinity of Pride") {
    manaCost = "{W/B}{W/B}{W/B}{W/B}{W/B}"
    colorIdentity = "WB"
    typeLine = "Creature — Spirit Avatar"
    power = 4
    toughness = 4
    oracleText = "Flying, lifelink\n" +
        "This creature gets +4/+4 as long as you have 25 or more life."

    keywords(Keyword.FLYING, Keyword.LIFELINK)

    staticAbility {
        condition = Conditions.LifeAtLeast(25)
        ability = ModifyStats(4, 4, Filters.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "86"
        artist = "Greg Staples"
        flavorText = "\"She spoke of mystery and portent, of such unfathomable things that my mind screamed for pity.\"\n—*The Seer's Parables*"
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cfb71651-7ede-4348-89a4-b441da72491b.jpg?1783942676"
    }
}
