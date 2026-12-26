package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Massacre = card("Massacre") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "If an opponent controls a Plains and you control a Swamp, you may cast this spell without paying " +
        "its mana cost.\n" +
        "All creatures get -2/-2 until end of turn."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        condition = Conditions.All(
            Conditions.OpponentControls(GameObjectFilter.Land.withSubtype("Plains")),
            Conditions.YouControl(GameObjectFilter.Land.withSubtype("Swamp"))
        )
    )

    spell {
        effect = Patterns.Group.modifyStatsForAll(-2, -2, GroupFilter.AllCreatures)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "58"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f05f5d93-50d1-4aa6-af05-383a6808345b.jpg?1783945827"
    }
}
