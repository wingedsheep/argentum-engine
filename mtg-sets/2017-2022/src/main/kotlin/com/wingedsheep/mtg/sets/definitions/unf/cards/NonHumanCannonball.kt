package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NonHumanCannonball = card("Non-Human Cannonball") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Artifact Creature — Clown Robot"
    power = 4
    toughness = 3
    oracleText = "When this creature dies, roll a six-sided die. If the result is 4 or less, this creature deals that much damage to you."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.RollDice(storeTotalAs = "roll") then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.storedNumber("roll"), ComparisonOperator.LTE, 4),
                Effects.DealDamage(DynamicAmounts.storedNumber("roll"), EffectTarget.Controller)
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "115"
        artist = "Ralph Horsley"
        flavorText = "Designed for maximum impact, comedic and otherwise."
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cbc051b2-9119-4a12-a8eb-8369954442be.jpg?1783920565"
        ruling("2022-10-07", "If a die is rerolled, the original roll essentially never happened: it doesn't cause any abilities to trigger, and no effect that cares about die rolls will consider it.")
        ruling("2022-10-07", "If the result is somehow negative because of effects that modify the die roll, Non-Human Cannonball deals 0 damage to you.")
        ruling("2022-10-07", "Results can be numbers not ordinarily possible on a six-sided die. Spells like Scooch can change the result to 0 or 7, for example.")
        ruling("2022-10-07", "Each die is identified by the number of faces it has. A six-sided die is a die with six equally likely outcomes: 1, 2, 3, 4, 5, and 6. The roll must be fair. Although physical dice are recommended, digital substitutes are allowed except in cases where the physical die is required for the effect.")
        ruling("2022-10-07", "If an ability triggers \"whenever you roll a die,\" it will trigger whenever you roll any die, including the planar die. This is a change from previous Un- rules. Some abilities use the result to determine part of the effect. If you get a non-numerical result (currently just the planar die, but the future is long), that part of the effect won't do anything.")
        ruling("2022-10-07", "Something in the game must tell you to roll a die. If you roll a die for any other reason (to simulate a coin flip, to choose pizza toppings, to create alternate timelines), that roll doesn't count.")
        ruling("2022-10-07", "Some effects may modify the result of a die roll. This may be part of the instruction to roll a die, or it may come from other cards. Anything that references the \"result\" of a die roll is looking for the result after these modifications.")
    }
}
