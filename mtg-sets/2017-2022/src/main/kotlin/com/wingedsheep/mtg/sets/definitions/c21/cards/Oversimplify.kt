package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination

val Oversimplify = card("Oversimplify") {
    manaCost = "{3}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Sorcery"
    oracleText = "Exile all creatures. Each player creates a 0/0 green and blue Fractal creature token and puts a " +
        "number of +1/+1 counters on it equal to the total power of creatures they controlled that were " +
        "exiled this way."

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature)
            val controllers = captureControllers(creatures, capturePower = true)
            val exiled = moveTracked(creatures, CardDestination.ToZone(Zone.EXILE))
            forEachCaptured(exiled, creatures, controllers, includeEmpty = true) { totalPower ->
                run(Effects.CreateToken(
                    power = 0,
                    toughness = 0,
                    colors = setOf(Color.GREEN, Color.BLUE),
                    creatureTypes = setOf("Fractal"),
                    imageUri = "https://cards.scryfall.io/normal/front/9/1/910f48ab-b04e-4874-b31d-a86a7bc5af14.jpg?1783927192",
                ) then Effects.AddCountersToCollection(
                    CollectionSlot.CreatedTokens,
                    CounterType.PLUS_ONE_PLUS_ONE,
                    DynamicAmounts.nonNegative(totalPower.amount),
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "72"
        artist = "Liiga Smilshkalne"
        flavorText = "\"A fine example of addition by subtraction.\"\n—Deekah, professor of fractal theory"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/56eae179-f850-4661-b3f0-4d10be77ed8a.jpg?1783927585"
        ruling("2021-04-16", "Oversimplify counts the total power of the creatures as they last existed on the battlefield, not the power of those cards in exile.")
        ruling("2021-04-16", "If a commander is exiled this way, its power will be counted along with the other creatures. Once Oversimplify finishes resolving, that commander's owner may move it to the command zone.")
    }
}
