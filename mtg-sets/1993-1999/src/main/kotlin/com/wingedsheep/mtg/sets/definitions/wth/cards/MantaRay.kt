package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val MantaRay = card("Manta Ray") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Fish"
    power = 3
    toughness = 3
    oracleText = "This creature can't attack unless defending player controls an Island.\n" +
        "This creature can't be blocked except by blue creatures.\n" +
        "When you control no Islands, sacrifice this creature."

    staticAbility {
        ability = CantAttackUnless(Conditions.DefendingPlayerControlsLandType("Island"))
    }

    staticAbility {
        ability = CantBeBlockedExceptBy(blockerFilter = GameObjectFilter.Creature.withColor(Color.BLUE))
    }

    stateTriggeredAbility {
        condition = Conditions.YouControl(GameObjectFilter.Land.withSubtype("Island"), negate = true)
        effect = SacrificeSelfEffect
        description = "When you control no Islands, sacrifice this creature"
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "42"
        artist = "Una Fricker"
        imageUri = "https://cards.scryfall.io/normal/front/8/0/80f74884-9b82-419d-9e97-c947a6b7d09f.jpg?1783946741"
    }
}
