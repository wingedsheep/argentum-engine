package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Celebr8000 = card("Celebr-8000") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Clown Robot"
    power = 3
    toughness = 3
    oracleText = "At the beginning of combat on your turn, roll two six-sided dice. For each result of 1, this creature gets +1/+1 until end of turn. For each other result, it gains the indicated ability until end of turn. If you rolled doubles, it also gains double strike until end of turn.\n" +
        "• 2 — menace\n" +
        "• 3 — vigilance\n" +
        "• 4 — lifelink\n" +
        "• 5 — flying\n" +
        "• 6 — indestructible"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.RollDice(
            count = DynamicAmounts.fixed(2),
            storeResultsAs = listOf("first", "second"),
            resultCounts = (1..6).associate { "rolled$it" to setOf(it) }
        ) then
            Effects.ModifyStats(
                DynamicAmounts.storedNumber("rolled1"), DynamicAmounts.storedNumber("rolled1"), EffectTarget.Self
            ) then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.storedNumber("rolled2"), ComparisonOperator.GT, 0),
                Effects.GrantKeyword(Keyword.MENACE, EffectTarget.Self)
            ) then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.storedNumber("rolled3"), ComparisonOperator.GT, 0),
                Effects.GrantKeyword(Keyword.VIGILANCE, EffectTarget.Self)
            ) then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.storedNumber("rolled4"), ComparisonOperator.GT, 0),
                Effects.GrantKeyword(Keyword.LIFELINK, EffectTarget.Self)
            ) then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.storedNumber("rolled5"), ComparisonOperator.GT, 0),
                Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
            ) then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.storedNumber("rolled6"), ComparisonOperator.GT, 0),
                Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.Self)
            ) then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.storedNumber("first"), ComparisonOperator.EQ, DynamicAmounts.storedNumber("second")),
                Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, EffectTarget.Self)
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "185"
        artist = "Ralph Horsley"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1aa7b481-9332-4140-9a46-11e4e384d8f1.jpg?1783920532"
        ruling("2022-10-07", "If an ability triggers \"whenever you roll a die,\" it will trigger whenever you roll any die, including the planar die. This is a change from previous Un- rules. Some abilities use the result to determine part of the effect. If you get a non-numerical result (currently just the planar die, but the future is long), that part of the effect won't do anything.")
        ruling("2022-10-07", "If you roll a result higher than 6 because of modifications to the results, Celebr-8000 won't gain any ability from that roll. If you roll doubles of such a number, it will still gain double strike until end of turn.")
        ruling("2022-10-07", "If a die is rerolled, the original roll essentially never happened: it doesn't cause any abilities to trigger, and no effect that cares about die rolls will consider it.")
        ruling("2022-10-07", "Something in the game must tell you to roll a die. If you roll a die for any other reason (to simulate a coin flip, to choose pizza toppings, to create alternate timelines), that roll doesn't count.")
        ruling("2022-10-07", "Each die is identified by the number of faces it has. A six-sided die is a die with six equally likely outcomes: 1, 2, 3, 4, 5, and 6. The roll must be fair. Although physical dice are recommended, digital substitutes are allowed except in cases where the physical die is required for the effect.")
        ruling("2022-10-07", "Results can be numbers not ordinarily possible on a six-sided die. Spells like Scooch can change the result to 0 or 7, for example.")
        ruling("2022-10-07", "Some effects may modify the result of a die roll. This may be part of the instruction to roll a die, or it may come from other cards. Anything that references the \"result\" of a die roll is looking for the result after these modifications.")
    }
}
