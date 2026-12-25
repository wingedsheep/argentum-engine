package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost

val NeverwinterHydra = card("Neverwinter Hydra") {
    manaCost = "{X}{X}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Hydra"
    power = 0
    toughness = 0
    oracleText = "As this creature enters, roll X d6. It enters with a number of +1/+1 counters on it equal to the " +
        "total of those results.\n" +
        "Trample\n" +
        "Ward {4} (Whenever this creature becomes the target of a spell or ability an opponent controls, " +
        "counter it unless that player pays {4}.)"

    keywords(Keyword.TRAMPLE)

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{4}")))

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.xValue(), rollSides = 6))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Lucas Graciano"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e57338ac-e794-41a0-8c3c-61df9c099cfb.jpg?1783926244"
        ruling("2021-07-23", "Some effects may modify the result of a die roll. This may be part of the instruction to roll a die or it may come from other cards. Anything that references the “result” of a die roll is looking for the result after these modifications. Anything that is looking for the “natural result” is looking for the number shown on the face of the die before these modifications.")
        ruling("2021-07-23", "Dice are identified by the number of faces each one has. For example, a d20 is a twenty-sided die.")
        ruling("2021-07-23", "Some abilities, like that of Pixie Guide and Barbarian Class, replace rolling a die with rolling extra dice and ignoring the lowest roll. The ignored rolls are not considered for the effect that instructed you to roll a die, and do not cause abilities to trigger. For all intents and purposes, once you determine which dice count, any extra dice were never rolled.")
        ruling("2021-07-23", "Dice used must have equally likely outcomes and the roll must be fair. Although physical dice are recommended, digital substitutes are allowed, provided they have the same number of equally likely outcomes as specified in the original roll instruction.")
        ruling("2021-07-23", "If a player casts a spell that targets multiple permanents their opponent controls with ward, each of those ward abilities will trigger. If that player doesn't pay for all of them, the spell will be countered.")
        ruling("2021-07-23", "While playing Planechase, rolling the planar die will cause any ability that triggers whenever a player rolls one or more dice to trigger. However, any effect that refers to a numerical result will ignore the rolling of the planar die.")
        ruling("2021-07-23", "The instruction to roll a die and the effect that occurs because of the result are all part of the same ability. Players do not get the chance to respond to the ability after knowing the result of the roll.")
        ruling("2021-07-23", "Some effects instruct you to roll again. This uses the same number and type of dice as the original roll, and that roll will use the same set of possible outcomes.")
        ruling("2021-07-23", "An ability that tells you to roll a die will also specify what to do with the result of that roll. Most often, this is in the form of a “results table” in the card text.")
        ruling("2021-07-23", "An effect that says “choose a target, then roll a d20” or similar still uses the normal process of putting an ability on the stack and resolving it. Choosing targets is part of putting the ability on the stack and rolling the d20 happens later, as the ability resolves.")
        ruling("2021-07-23", "Tournament events have more specific rules regarding dice and die-rolling. For more information, please see the most recent version of the Magic Tournament Rules at https://wpn.wizards.com/en/document/magic-gathering-tournament-rules.")
    }
}
