package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val MyojinOfBloomingDawn = card("Myojin of Blooming Dawn") {
    manaCost = "{5}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Spirit"
    power = 4
    toughness = 6
    oracleText = "Myojin of Blooming Dawn enters with an indestructible counter on it if you cast it from your hand.\n" +
        "Remove an indestructible counter from Myojin of Blooming Dawn: Create a 1/1 colorless Spirit " +
        "creature token for each permanent you control."

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.INDESTRUCTIBLE,
            count = 1,
            selfOnly = true,
            condition = Conditions.YouCastIt(Zone.HAND)
        )
    )

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.INDESTRUCTIBLE)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent).count(),
            creatureTypes = setOf("Spirit"),
            imageUri = "https://cards.scryfall.io/normal/front/c/a/ca20548f-6324-4858-adbe-87303ff1ca52.jpg?1783923715"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Yigit Koroglu"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/afd718b5-040b-4bb7-9f0c-b72373d786d4.jpg?1783923987"
    }
}
