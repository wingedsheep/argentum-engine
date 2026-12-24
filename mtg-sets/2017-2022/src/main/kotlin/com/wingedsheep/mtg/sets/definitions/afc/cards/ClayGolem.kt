package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ClayGolem = card("Clay Golem") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 4
    toughness = 4
    oracleText = "{6}, Roll a d8: Monstrosity X, where X is the result. (If this creature isn't monstrous, put X " +
        "+1/+1 counters on it and it becomes monstrous.)\n" +
        "Berserk — When this creature becomes monstrous, destroy target permanent."

    activatedAbility {
        cost = Costs.Mana("{6}")
        effect = Effects.Monstrosity(DynamicAmounts.xValue())
        rollForX = 8
        description = "{6}, Roll a d8: Monstrosity X, where X is the result."
    }

    triggeredAbility {
        trigger = Triggers.self.becomesMonstrous()
        val t = target(TargetFilter.Permanent)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "58"
        artist = "Andrey Kuzinskiy"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a949c88-07bb-4526-9460-9324574cc466.jpg?1783926238"
        ruling("2021-07-23", "An effect that says “choose a target, then roll a d20” or similar still uses the normal process of putting an ability on the stack and resolving it. Choosing targets is part of putting the ability on the stack and rolling the d20 happens later, as the ability resolves.")
        ruling("2021-07-23", "While playing Planechase, rolling the planar die will cause any ability that triggers whenever a player rolls one or more dice to trigger. However, any effect that refers to a numerical result will ignore the rolling of the planar die.")
        ruling("2021-07-23", "An ability that tells you to roll a die will also specify what to do with the result of that roll. Most often, this is in the form of a “results table” in the card text.")
        ruling("2021-07-23", "Monstrous isn't an ability that a creature has. It's just something true about that creature. If the creature stops being a creature or loses its abilities, it will continue to be monstrous.")
        ruling("2021-07-23", "Some effects instruct you to roll again. This uses the same number and type of dice as the original roll, and that roll will use the same set of possible outcomes.")
        ruling("2021-07-23", "Some effects may modify the result of a die roll. This may be part of the instruction to roll a die or it may come from other cards. Anything that references the “result” of a die roll is looking for the result after these modifications. Anything that is looking for the “natural result” is looking for the number shown on the face of the die before these modifications.")
        ruling("2021-07-23", "The instruction to roll a die and the effect that occurs because of the result are all part of the same ability. Players do not get the chance to respond to the ability after knowing the result of the roll.")
        ruling("2021-07-23", "Dice used must have equally likely outcomes and the roll must be fair. Although physical dice are recommended, digital substitutes are allowed, provided they have the same number of equally likely outcomes as specified in the original roll instruction.")
        ruling("2021-07-23", "Some abilities, like that of Pixie Guide and Barbarian Class, replace rolling a die with rolling extra dice and ignoring the lowest roll. The ignored rolls are not considered for the effect that instructed you to roll a die, and do not cause abilities to trigger. For all intents and purposes, once you determine which dice count, any extra dice were never rolled.")
        ruling("2021-07-23", "Once a creature becomes monstrous, it can't become monstrous again. If the creature is already monstrous when the monstrosity ability resolves, nothing happens. However, because rolling the d8 is part of the cost of activating the ability, if you don't like what you rolled and have another {6} handy, you can respond to the ability by activating the ability again. Good luck!")
        ruling("2021-07-23", "An ability that triggers when a creature becomes monstrous won't trigger if that creature isn't on the battlefield when its monstrosity ability resolves.")
        ruling("2021-07-23", "Dice are identified by the number of faces each one has. For example, a d20 is a twenty-sided die.")
        ruling("2021-07-23", "You can activate Clay Golem's first ability even after it has become monstrous. It won't become monstrous again and you won't put any counters on it, but you will roll a die to activate the ability, which may cause abilities of other permanents to trigger.")
        ruling("2021-07-23", "Tournament events have more specific rules regarding dice and die-rolling. For more information, please see the most recent version of the Magic Tournament Rules at https://wpn.wizards.com/en/document/magic-gathering-tournament-rules.")
    }
}
