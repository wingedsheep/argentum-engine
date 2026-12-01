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
 * Maul Splicer
 * {6}{G}
 * Creature — Phyrexian Human Artificer
 * 1/1
 * When this creature enters, create two 3/3 colorless Phyrexian Golem artifact creature tokens.
 * Golem creatures you control have trample.
 */
val MaulSplicer = card("Maul Splicer") {
    manaCost = "{6}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Human Artificer"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, create two 3/3 colorless Phyrexian Golem artifact creature tokens.\n" +
        "Golem creatures you control have trample."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 3,
            toughness = 3,
            creatureTypes = setOf("Phyrexian", "Golem"),
            count = 2,
            artifactToken = true
        )
    }

    staticAbility {
        ability = GrantKeyword(
            Keyword.TRAMPLE,
            GroupFilter(GameObjectFilter.Creature.withSubtype("Golem").youControl())
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "114"
        artist = "Jason Chan"
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d2c6a6d-5b59-47d7-b290-df3640d9555f.jpg?1783941301"
    }
}
