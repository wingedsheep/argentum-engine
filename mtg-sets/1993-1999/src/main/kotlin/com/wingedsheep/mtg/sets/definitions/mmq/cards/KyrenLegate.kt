package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

val KyrenLegate = card("Kyren Legate") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 1
    toughness = 1
    oracleText = "If an opponent controls a Plains and you control a Mountain, you may cast this spell without " +
        "paying its mana cost.\n" +
        "Haste"

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        condition = Conditions.All(
            Conditions.OpponentControls(GameObjectFilter.Land.withSubtype(Subtype.PLAINS)),
            Conditions.YouControl(GameObjectFilter.Land.withSubtype(Subtype.MOUNTAIN))
        )
    )

    keywords(Keyword.HASTE)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "197"
        artist = "Dave Dorman"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f0e9806-be8c-4b88-a4be-0111d1be81d9.jpg?1783945937"
    }
}
