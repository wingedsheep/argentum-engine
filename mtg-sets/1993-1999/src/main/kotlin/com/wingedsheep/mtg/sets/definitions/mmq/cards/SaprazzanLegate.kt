package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

val SaprazzanLegate = card("Saprazzan Legate") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Soldier"
    power = 1
    toughness = 3
    oracleText = "If an opponent controls a Mountain and you control an Island, you may cast this spell without " +
        "paying its mana cost.\n" +
        "Flying"

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        condition = Conditions.All(
            Conditions.OpponentControls(GameObjectFilter.Land.withSubtype(Subtype.MOUNTAIN)),
            Conditions.YouControl(GameObjectFilter.Land.withSubtype(Subtype.ISLAND))
        )
    )

    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "100"
        artist = "Andrew Goldhawk"
        imageUri = "https://cards.scryfall.io/normal/front/d/b/db9adf84-ee7e-472b-bd96-9abf853afa83.jpg?1783945961"
    }
}
