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
 * Sensor Splicer
 * {4}{W}
 * Creature — Phyrexian Artificer
 * 1/1
 * When this creature enters, create a 3/3 colorless Phyrexian Golem artifact creature token.
 * Golem creatures you control have vigilance.
 */
val SensorSplicer = card("Sensor Splicer") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Phyrexian Artificer"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, create a 3/3 colorless Phyrexian Golem artifact creature token.\n" +
        "Golem creatures you control have vigilance."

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
            Keyword.VIGILANCE,
            GroupFilter(GameObjectFilter.Creature.withSubtype("Golem").youControl())
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "22"
        artist = "Izzy"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/79076264-d71c-4b30-aac9-702a4d229933.jpg?1783941323"
    }
}
