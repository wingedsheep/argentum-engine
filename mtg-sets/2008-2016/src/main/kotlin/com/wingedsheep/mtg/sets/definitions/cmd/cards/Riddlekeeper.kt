package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Riddlekeeper = card("Riddlekeeper") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Homunculus"
    power = 1
    toughness = 4
    oracleText = "Whenever a creature attacks you or a planeswalker you control, that creature's controller mills " +
        "two cards."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.attackingYouOrYourPlaneswalkers()).attacks()
        effect = Patterns.Library.mill(2, EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Steve Prescott"
        flavorText = "Fools surrender their sanity to his riddles. Even greater fools try to solve them."
        imageUri = "https://cards.scryfall.io/normal/front/9/4/949bcd1d-5987-4819-b2c4-fa80aa65079f.jpg?1783941235"
        ruling("2011-09-22", "Riddlekeeper doesn’t impose a cost to attack. Creatures can attack you or a planeswalker you control even if their controller has no cards left in their library.")
    }
}
