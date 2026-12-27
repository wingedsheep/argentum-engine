package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DissatisfiedCustomer = card("Dissatisfied Customer") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Guest"
    power = 2
    toughness = 1
    oracleText = "Flying, haste\n" +
        "When this creature enters, roll a six-sided die. If the result is 3 or less, you lose that much life."

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.RollDice(storeTotalAs = "roll") then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.storedNumber("roll"), ComparisonOperator.LTE, 3),
                Effects.LoseLife(DynamicAmounts.storedNumber("roll"), EffectTarget.Controller)
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "72"
        artist = "Yangtian Li"
        flavorText = "The mirrors weren't fun for everyone."
        imageUri = "https://cards.scryfall.io/normal/front/e/f/ef5df2dd-0a16-4f3c-9352-91bd87b955b4.jpg?1783920584"
        ruling("2022-10-07", "If a die is rerolled, the original roll essentially never happened: it doesn't cause any abilities to trigger, and no effect that cares about die rolls will consider it.")
        ruling("2022-10-07", "Something in the game must tell you to roll a die. If you roll a die for any other reason (to simulate a coin flip, to choose pizza toppings, to create alternate timelines), that roll doesn't count.")
        ruling("2022-10-07", "Some effects may modify the result of a die roll. This may be part of the instruction to roll a die, or it may come from other cards. Anything that references the \"result\" of a die roll is looking for the result after these modifications.")
        ruling("2022-10-07", "Each die is identified by the number of faces it has. A six-sided die is a die with six equally likely outcomes: 1, 2, 3, 4, 5, and 6. The roll must be fair. Although physical dice are recommended, digital substitutes are allowed except in cases where the physical die is required for the effect.")
        ruling("2022-10-07", "Results can be numbers not ordinarily possible on a six-sided die. Spells like Scooch can change the result to 0 or 7, for example.")
        ruling("2022-10-07", "If an ability triggers \"whenever you roll a die,\" it will trigger whenever you roll any die, including the planar die. This is a change from previous Un- rules. Some abilities use the result to determine part of the effect. If you get a non-numerical result (currently just the planar die, but the future is long), that part of the effect won't do anything.")
        ruling("2022-10-07", "If the result is 0 or less, because of modifications to the result, you won't lose any life. You also won't gain any life if the result is somehow negative.")
    }
}
