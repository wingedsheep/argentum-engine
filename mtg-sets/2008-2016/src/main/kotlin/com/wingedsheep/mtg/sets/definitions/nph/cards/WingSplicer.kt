package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Wing Splicer
 * {3}{U}
 * Creature — Phyrexian Human Artificer
 * 1/1
 * When this creature enters, create a 3/3 colorless Phyrexian Golem artifact creature token.
 * Golem creatures you control have flying.
 */
val WingSplicer = card("Wing Splicer") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Phyrexian Human Artificer"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, create a 3/3 colorless Phyrexian Golem artifact creature token.\n" +
        "Golem creatures you control have flying."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 3,
            toughness = 3,
            creatureTypes = setOf("Phyrexian", "Golem"),
            artifactToken = true
        )
    }

    staticAbility {
        ability = GrantKeyword(
            Keyword.FLYING,
            GroupFilter(GameObjectFilter.Creature.withSubtype("Golem").youControl())
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "50"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e2dbfb1b-092c-44a3-932d-a8b27be0a72b.jpg?1783941316"
    }
}
