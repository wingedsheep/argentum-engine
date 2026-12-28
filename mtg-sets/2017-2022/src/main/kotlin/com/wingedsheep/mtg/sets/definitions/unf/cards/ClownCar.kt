package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Parity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ClownCar = card("Clown Car") {
    manaCost = "{X}"
    colorIdentity = ""
    typeLine = "Artifact — Vehicle"
    power = 1
    toughness = 1
    oracleText = "When this Vehicle enters, roll X six-sided dice. For each odd result, create a 1/1 white Clown Robot artifact creature token. For each even result, put a +1/+1 counter on this Vehicle.\n" +
        "Crew 2"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.RollDice(
            count = DynamicAmounts.xValue(),
            parityCounts = mapOf("odd" to Parity.ODD, "even" to Parity.EVEN)
        ) then
            Effects.CreateToken(
                power = 1, toughness = 1, colors = setOf(Color.WHITE),
                creatureTypes = setOf("Clown", "Robot"), count = DynamicAmounts.storedNumber("odd"), artifactToken = true
            ) then
            Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.storedNumber("even"), EffectTarget.Self)
    }

    keywordAbility(KeywordAbility.crew(2))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "186"
        artist = "Ralph Horsley"
        flavorText = "It runs on laughing gas."
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c6667e4f-f0f6-4416-940a-d03bed75f5a7.jpg?1783920532"
        ruling("2022-10-07", "If X is a very large number, you may be required to roll more dice than you physically can in a reasonable time frame. In such cases, we encourage you to use digital resources for simulating die rolls or generating random numbers.")
        ruling("2022-10-07", "If an ability triggers \"whenever you roll a die,\" it will trigger whenever you roll any die, including the planar die. This is a change from previous Un- rules. Some abilities use the result to determine part of the effect. If you get a non-numerical result (currently just the planar die, but the future is long), that part of the effect won't do anything.")
        ruling("2022-10-07", "Results can be numbers not ordinarily possible on a six-sided die. Spells like Scooch can change the result to 0 or 7, for example.")
        ruling("2022-10-07", "Something in the game must tell you to roll a die. If you roll a die for any other reason (to simulate a coin flip, to choose pizza toppings, to create alternate timelines), that roll doesn't count.")
        ruling("2022-10-07", "In an Un- game, if X is actually infinite (Urza's Fun House is a pathway to many game states some consider to be unnatural), you can assume that every natural result on a six-sided die is rolled infinite times, leading to infinite Clown Robot tokens and infinite +1/+1 counters on Clown Car. If abilities trigger from you rolling those results, they will each trigger infinite times. Have fun!")
        ruling("2022-10-07", "Each die is identified by the number of faces it has. A six-sided die is a die with six equally likely outcomes: 1, 2, 3, 4, 5, and 6. The roll must be fair. Although physical dice are recommended, digital substitutes are allowed except in cases where the physical die is required for the effect.")
        ruling("2022-10-07", "Some effects may modify the result of a die roll. This may be part of the instruction to roll a die, or it may come from other cards. Anything that references the \"result\" of a die roll is looking for the result after these modifications.")
        ruling("2022-10-07", "If a die is rerolled, the original roll essentially never happened: it doesn't cause any abilities to trigger, and no effect that cares about die rolls will consider it.")
    }
}
