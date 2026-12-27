package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AkkiUnderling = card("Akki Underling") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 2
    toughness = 1
    oracleText = "As long as you have seven or more cards in hand, this creature gets +2/+1 and has first strike."

    val active = Conditions.CardsInHandAtLeast(7)

    staticAbility {
        condition = active
        ability = ModifyStats(2, 1, GroupFilter.source())
    }

    staticAbility {
        condition = active
        ability = GrantKeyword(Keyword.FIRST_STRIKE, GroupFilter.source())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Franz Vohwinkel"
        flavorText = "\"I lost my hounds in the war and thus found myself employing akki as servants. I found their training to be remarkably similar.\"\n—Kensuke, houndmaster"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/106382db-56aa-4061-9d1e-17821937f1de.jpg?1783944149"
    }
}
