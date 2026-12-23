package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val GorillaPack = card("Gorilla Pack") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ape"
    power = 3
    toughness = 3
    oracleText = "This creature can't attack unless defending player controls a Forest.\n" +
        "When you control no Forests, sacrifice this creature."

    staticAbility {
        ability = CantAttackUnless(Conditions.DefendingPlayerControlsLandType("Forest"))
    }

    stateTriggeredAbility {
        condition = Conditions.YouControl(GameObjectFilter.Land.withSubtype(Subtype.FOREST), negate = true)
        effect = SacrificeSelfEffect
        description = "When you control no Forests, sacrifice this creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "247"
        artist = "Anthony S. Waters"
        flavorText = "\"We learned this at a dear price: once you cross the great river, get through the Yavimaya forest at top speed.\"\n—Disa the Restless, journal entry"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/046f6b76-5f17-4728-aa34-72b7eff1d4c9.jpg?1783947476"
    }
}
