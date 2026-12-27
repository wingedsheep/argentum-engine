package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val ClowningAround = card("Clowning Around") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Create two 1/1 white Clown Robot artifact creature tokens, then roll a six-sided die. If the result is equal to or less than the number of Robots you control, create a 1/1 white Clown Robot artifact creature token."

    spell {
        effect = Effects.CreateToken(
            power = 1, toughness = 1, colors = setOf(Color.WHITE),
            creatureTypes = setOf("Clown", "Robot"), count = 2, artifactToken = true
        ) then
            Effects.RollDice(storeTotalAs = "roll") then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.storedNumber("roll"), ComparisonOperator.LTE, DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Robot")).count()),
                Effects.CreateToken(
                    power = 1, toughness = 1, colors = setOf(Color.WHITE),
                    creatureTypes = setOf("Clown", "Robot"), count = 1, artifactToken = true
                )
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "6"
        artist = "Ralph Horsley"
        flavorText = "The Astrotorium's Clown-Bots are programmed to delight attendees by any means necessary."
        imageUri = "https://cards.scryfall.io/normal/front/8/5/859428e7-0795-423b-b16f-fdb4335de2b8.jpg?1783920617"
        ruling("2022-10-07", "If a die is rerolled, the original roll essentially never happened: it doesn't cause any abilities to trigger, and no effect that cares about die rolls will consider it.")
        ruling("2022-10-07", "Each die is identified by the number of faces it has. A six-sided die is a die with six equally likely outcomes: 1, 2, 3, 4, 5, and 6. The roll must be fair. Although physical dice are recommended, digital substitutes are allowed except in cases where the physical die is required for the effect.")
        ruling("2022-10-07", "Some effects may modify the result of a die roll. This may be part of the instruction to roll a die, or it may come from other cards. Anything that references the \"result\" of a die roll is looking for the result after these modifications.")
        ruling("2022-10-07", "Results can be numbers not ordinarily possible on a six-sided die. Spells like Scooch can change the result to 0 or 7, for example.")
        ruling("2022-10-07", "If an ability triggers \"whenever you roll a die,\" it will trigger whenever you roll any die, including the planar die. This is a change from previous Un- rules. Some abilities use the result to determine part of the effect. If you get a non-numerical result (currently just the planar die, but the future is long), that part of the effect won't do anything.")
        ruling("2022-10-07", "Something in the game must tell you to roll a die. If you roll a die for any other reason (to simulate a coin flip, to choose pizza toppings, to create alternate timelines), that roll doesn't count.")
        ruling("2022-10-07", "Robot is a creature type. There may be creatures that appear to be robotic in nature that don't have the Robot creature type. They don't count.")
    }
}
