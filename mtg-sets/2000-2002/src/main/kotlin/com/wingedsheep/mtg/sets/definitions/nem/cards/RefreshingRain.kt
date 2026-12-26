package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

val RefreshingRain = card("Refreshing Rain") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "If an opponent controls a Swamp and you control a Forest, you may cast this spell without paying " +
        "its mana cost.\n" +
        "Target player gains 6 life."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        condition = Conditions.All(
            Conditions.OpponentControls(GameObjectFilter.Land.withSubtype("Swamp")),
            Conditions.YouControl(GameObjectFilter.Land.withSubtype("Forest"))
        )
    )

    spell {
        val t = target(Targets.Player)
        effect = Effects.GainLife(6, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "110"
        artist = "Don Hazeltine"
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c5e24850-bd9b-40ab-878f-b8a554da1956.jpg?1783945814"
    }
}
