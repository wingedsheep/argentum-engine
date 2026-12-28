package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Parity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AttemptedMurder = card("Attempted Murder") {
    manaCost = "{X}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Choose target creature. Roll X six-sided dice. For each even result, put two -1/-1 counters on that creature. For each odd result, create a 1/2 blue Bird creature token with flying named Storm Crow."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.RollDice(
            count = DynamicAmounts.xValue(),
            parityCounts = mapOf("odd" to Parity.ODD, "even" to Parity.EVEN)
        ) then
            Effects.AddDynamicCounters(CounterType.MINUS_ONE_MINUS_ONE, DynamicAmounts.storedNumber("even") * 2, t) then
            Effects.CreateToken(
                power = 1, toughness = 2, colors = setOf(Color.BLUE),
                creatureTypes = setOf("Bird"), keywords = setOf(Keyword.FLYING),
                name = "Storm Crow", count = DynamicAmounts.storedNumber("odd")
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "66"
        artist = "Greg Staples"
        flavorText = "Squawks was quick to establish the social pecking order."
        imageUri = "https://cards.scryfall.io/normal/front/8/4/840dd63f-55c7-4bf3-b748-b157721054ad.jpg?1783920586"
        ruling("2022-10-07", "Each die is identified by the number of faces it has. A six-sided die is a die with six equally likely outcomes: 1, 2, 3, 4, 5, and 6. The roll must be fair. Although physical dice are recommended, digital substitutes are allowed except in cases where the physical die is required for the effect.")
        ruling("2022-10-07", "Results can be numbers not ordinarily possible on a six-sided die. Spells like Scooch can change the result to 0 or 7, for example.")
        ruling("2022-10-07", "If X is a very large number, you may be required to roll more dice than you physically can in a reasonable time frame. In such cases, we encourage you to use digital resources for simulating die rolls or generating random numbers.")
        ruling("2022-10-07", "Some effects may modify the result of a die roll. This may be part of the instruction to roll a die, or it may come from other cards. Anything that references the \"result\" of a die roll is looking for the result after these modifications.")
        ruling("2022-10-07", "In an Un- game, if X is actually infinite (Urza's Fun House is a pathway to many game states some consider to be unnatural), you can assume that every natural result on a six-sided die is rolled infinite times, leading to infinite -1/-1 counters and infinite Storm Crows. If abilities trigger from you rolling those results, they will each trigger infinite times. Have fun!")
        ruling("2022-10-07", "If an ability triggers \"whenever you roll a die,\" it will trigger whenever you roll any die, including the planar die. This is a change from previous Un- rules. Some abilities use the result to determine part of the effect. If you get a non-numerical result (currently just the planar die, but the future is long), that part of the effect won't do anything.")
        ruling("2022-10-07", "Something in the game must tell you to roll a die. If you roll a die for any other reason (to simulate a coin flip, to choose pizza toppings, to create alternate timelines), that roll doesn't count.")
        ruling("2022-10-07", "If a die is rerolled, the original roll essentially never happened: it doesn't cause any abilities to trigger, and no effect that cares about die rolls will consider it.")
    }
}
