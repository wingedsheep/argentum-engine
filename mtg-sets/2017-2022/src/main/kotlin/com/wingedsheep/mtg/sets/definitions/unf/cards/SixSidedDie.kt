package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SixSidedDie = card("Six-Sided Die") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Choose target creature. Roll a six-sided die.\n" +
        "1 — It has base toughness 1 until end of turn.\n" +
        "2 — Put two -1/-1 counters on it.\n" +
        "3 — Six-Sided Die deals 3 damage to it and you gain 3 life.\n" +
        "4 — It gets -4/-4 until end of turn.\n" +
        "5 — Destroy it.\n" +
        "6 — Exile it."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.RollDice(storeTotalAs = "roll") then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.storedNumber("roll"), ComparisonOperator.EQ, 1),
                Effects.SetBaseToughness(t, DynamicAmounts.fixed(1), Duration.EndOfTurn)
            ) then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.storedNumber("roll"), ComparisonOperator.EQ, 2),
                Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 2, t)
            ) then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.storedNumber("roll"), ComparisonOperator.EQ, 3),
                Effects.DealDamage(3, t) then Effects.GainLife(3)
            ) then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.storedNumber("roll"), ComparisonOperator.EQ, 4),
                Effects.ModifyStats(-4, -4, t)
            ) then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.storedNumber("roll"), ComparisonOperator.EQ, 5),
                Effects.Destroy(t)
            ) then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.storedNumber("roll"), ComparisonOperator.EQ, 6),
                Effects.Exile(t)
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "92"
        artist = "Ben Wootten"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81f0902a-1bc7-4231-8530-2b0fe28a6030.jpg?1783920576"
        ruling("2022-10-07", "Some effects may modify the result of a die roll. This may be part of the instruction to roll a die, or it may come from other cards. Anything that references the \"result\" of a die roll is looking for the result after these modifications.")
        ruling("2022-10-07", "Each die is identified by the number of faces it has. A six-sided die is a die with six equally likely outcomes: 1, 2, 3, 4, 5, and 6. The roll must be fair. Although physical dice are recommended, digital substitutes are allowed except in cases where the physical die is required for the effect.")
        ruling("2022-10-07", "Results can be numbers not ordinarily possible on a six-sided die. Spells like Scooch can change the result to 0 or 7, for example.")
        ruling("2022-10-07", "Something in the game must tell you to roll a die. If you roll a die for any other reason (to simulate a coin flip, to choose pizza toppings, to create alternate timelines), that roll doesn't count.")
        ruling("2022-10-07", "You choose the target creature as you cast Six-Sided Die. You don't roll the die until the spell begins resolving. At that point, it's too late for players to respond.")
        ruling("2022-10-07", "If an ability triggers \"whenever you roll a die,\" it will trigger whenever you roll any die, including the planar die. This is a change from previous Un- rules. Some abilities use the result to determine part of the effect. If you get a non-numerical result (currently just the planar die, but the future is long), that part of the effect won't do anything.")
        ruling("2022-10-07", "If a die is rerolled, the original roll essentially never happened: it doesn't cause any abilities to trigger, and no effect that cares about die rolls will consider it.")
    }
}
