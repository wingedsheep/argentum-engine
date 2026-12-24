package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BerserkersFrenzy = card("Berserker's Frenzy") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Cast this spell only before combat or during combat before blockers are declared.\n" +
        "Roll two d20 and ignore the lower roll.\n" +
        "1—14 | Choose any number of creatures. They block this turn if able.\n" +
        "15—20 | You choose which creatures block this turn and how those creatures block."

    spell {
        castOnlyIf(Conditions.BeforeBlockersDeclared)
        effect = Effects.Pipeline {
            val result = runStoringNumber { key ->
                Effects.RollDice(DynamicAmounts.fixed(2), sides = 20, ignoreLowest = 1, storeTotalAs = key)
            }
            ifThen(Conditions.CompareAmounts(result.amount, ComparisonOperator.LT, 15)) {
                val choices = chooseAnyNumber(
                    gather(GameObjectFilter.Creature), useTargetingUI = true,
                    prompt = "Choose creatures that must block this turn if able"
                )
                run(Effects.ForEachInCollection(choices, Effects.MarkMustBlockThisTurn(EffectTarget.IterationEntity)))
            }
            ifThen(Conditions.CompareAmounts(result.amount, ComparisonOperator.GTE, 15)) {
                run(Effects.ChooseBlockersThisTurn())
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Caio Monteiro"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/36b50ed5-321f-4840-82d7-54fec200984d.jpg?1783926246"
        ruling("2021-07-23", "If there's a cost associated with having a creature block and you choose for that creature to block, its controller can choose to pay that cost or not. If that player doesn't pay that cost, you must propose a new set of blocking creatures.")
        ruling("2021-07-23", "Some abilities, like that of Pixie Guide and Barbarian Class, replace rolling a die with rolling extra dice and ignoring the lowest roll. The ignored rolls are not considered for the effect that instructed you to roll a die, and do not cause abilities to trigger. For all intents and purposes, once you determine which dice count, any extra dice were never rolled.")
        ruling("2021-07-23", "Dice used must have equally likely outcomes and the roll must be fair. Although physical dice are recommended, digital substitutes are allowed, provided they have the same number of equally likely outcomes as specified in the original roll instruction.")
        ruling("2021-07-23", "If you roll doubles, ignore one of the rolls and use the result of the other.")
        ruling("2021-07-23", "An effect that says “choose a target, then roll a d20” or similar still uses the normal process of putting an ability on the stack and resolving it. Choosing targets is part of putting the ability on the stack and rolling the d20 happens later, as the ability resolves.")
        ruling("2021-07-23", "Some effects instruct you to roll again. This uses the same number and type of dice as the original roll, and that roll will use the same set of possible outcomes.")
        ruling("2021-07-23", "While playing Planechase, rolling the planar die will cause any ability that triggers whenever a player rolls one or more dice to trigger. However, any effect that refers to a numerical result will ignore the rolling of the planar die.")
        ruling("2021-07-23", "The instruction to roll a die and the effect that occurs because of the result are all part of the same ability. Players do not get the chance to respond to the ability after knowing the result of the roll.")
        ruling("2021-07-23", "An ability that tells you to roll a die will also specify what to do with the result of that roll. Most often, this is in the form of a “results table” in the card text.")
        ruling("2021-07-23", "Some effects may modify the result of a die roll. This may be part of the instruction to roll a die or it may come from other cards. Anything that references the “result” of a die roll is looking for the result after these modifications. Anything that is looking for the “natural result” is looking for the number shown on the face of the die before these modifications.")
        ruling("2021-07-23", "Tournament events have more specific rules regarding dice and die-rolling. For more information, please see the most recent version of the Magic Tournament Rules at https://wpn.wizards.com/en/document/magic-gathering-tournament-rules.")
        ruling("2021-07-23", "An ignored roll effectively never happens. No abilities will trigger because of an ignored roll.")
        ruling("2021-07-23", "Dice are identified by the number of faces each one has. For example, a d20 is a twenty-sided die.")
        ruling("2021-07-23", "When choosing blocks for creatures you don't control, you must still make legal choices. For example, you can't choose to have a creature without flying or reach block a creature with flying.")
    }
}
