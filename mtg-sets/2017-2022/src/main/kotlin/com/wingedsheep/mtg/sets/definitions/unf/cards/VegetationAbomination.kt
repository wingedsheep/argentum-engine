package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val VegetationAbomination = card("Vegetation Abomination") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Artifact Creature — Plant Mutant Food"
    power = 2
    toughness = 2
    oracleText = "Deathtouch\n" +
        "{T}, Sacrifice this creature: Roll a six-sided die. You gain life equal to the result."

    keywords(Keyword.DEATHTOUCH)

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.RollDice(storeTotalAs = "roll") then
            Effects.GainLife(DynamicAmounts.storedNumber("roll"))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "160"
        artist = "Mike Burns"
        flavorText = "The animal and vegetable categories kind of merged over time."
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78514029-667b-4102-bfea-e154a341be3c.jpg?1783920545"
        ruling("2022-10-07", "Something in the game must tell you to roll a die. If you roll a die for any other reason (to simulate a coin flip, to choose pizza toppings, to create alternate timelines), that roll doesn't count.")
        ruling("2022-10-07", "Each die is identified by the number of faces it has. A six-sided die is a die with six equally likely outcomes: 1, 2, 3, 4, 5, and 6. The roll must be fair. Although physical dice are recommended, digital substitutes are allowed except in cases where the physical die is required for the effect.")
        ruling("2022-10-07", "If a die is rerolled, the original roll essentially never happened: it doesn't cause any abilities to trigger, and no effect that cares about die rolls will consider it.")
        ruling("2022-10-07", "If an ability triggers \"whenever you roll a die,\" it will trigger whenever you roll any die, including the planar die. This is a change from previous Un- rules. Some abilities use the result to determine part of the effect. If you get a non-numerical result (currently just the planar die, but the future is long), that part of the effect won't do anything.")
        ruling("2022-10-07", "Some effects may modify the result of a die roll. This may be part of the instruction to roll a die, or it may come from other cards. Anything that references the \"result\" of a die roll is looking for the result after these modifications.")
        ruling("2022-10-07", "Results can be numbers not ordinarily possible on a six-sided die. Spells like Scooch can change the result to 0 or 7, for example.")
    }
}
