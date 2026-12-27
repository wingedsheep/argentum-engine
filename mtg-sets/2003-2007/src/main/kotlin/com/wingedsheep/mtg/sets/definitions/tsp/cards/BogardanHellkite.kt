package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.AnyTarget

/**
 * Bogardan Hellkite
 * {6}{R}{R}
 * Creature — Dragon
 * 5/5
 * Flash
 * Flying
 * When this creature enters, it deals 5 damage divided as you choose among any number of targets.
 *
 * Targets and the division are chosen as the trigger goes on the stack, each target getting at
 * least 1 damage, so "any number" caps at five targets (the Pyrotechnics shape on an ETB trigger).
 */
val BogardanHellkite = card("Bogardan Hellkite") {
    manaCost = "{6}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    oracleText = "Flash\nFlying\nWhen this creature enters, it deals 5 damage divided as you choose among any number of targets."
    power = 5
    toughness = 5

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        target = AnyTarget(count = 5, minCount = 0, optional = true)
        effect = Effects.DividedDamage(total = 5, minTargets = 0, maxTargets = 5)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "147"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/5852f528-92aa-45cf-8436-5774691676d3.jpg?1783943224"
        ruling(
            "2017-11-17",
            "You choose how many targets Bogardan Hellkite's triggered ability has and how the damage is divided " +
                "as you put the ability onto the stack. Each target must receive at least 1 damage.",
        )
        ruling(
            "2017-11-17",
            "If some of the creatures or players are illegal targets as Bogardan Hellkite's triggered ability tries " +
                "to resolve, the original division of damage still applies and the damage that would have been dealt " +
                "to the illegal targets is lost. It won't be dealt instead to a legal target.",
        )
    }
}
