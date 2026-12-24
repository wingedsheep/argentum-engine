package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SkipStepOrPhase

val DamiaSageOfStone = card("Damia, Sage of Stone") {
    manaCost = "{4}{B}{G}{U}"
    colorIdentity = "UBG"
    typeLine = "Legendary Creature — Gorgon Wizard"
    power = 4
    toughness = 4
    oracleText = "Deathtouch\n" +
        "Skip your draw step.\n" +
        "At the beginning of your upkeep, if you have fewer than seven cards in hand, draw cards equal to " +
        "the difference."

    keywords(Keyword.DEATHTOUCH)
    staticAbility {
        ability = SkipStepOrPhase(TurnPart.DRAW_STEP)
    }
    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CardsInHandAtMost(6)
        effect = Effects.DrawCards(7 - DynamicAmounts.cardsInYourHand())
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "191"
        artist = "Steve Argyle"
        flavorText = "Ask your query and be on your way. Just don't look her in the eye."
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9ecadcd7-f40d-4c4e-b897-366c7bcae5f1.jpg?1783941181"
        ruling("2011-09-22", "The number of cards in your hand is checked at the beginning of your upkeep before you have the opportunity to cast spells and activate abilities. If you have seven or more cards in your hand at that time, Damia’s last ability won’t trigger.")
        ruling("2011-09-22", "Effects can modify the number of cards you’ll draw. For example, if you have four cards in your hand and control Thought Reflection (“If you would draw a card, draw two cards instead.”), you’ll draw six cards.")
        ruling("2011-09-22", "When Damia’s triggered ability tries to resolve, if you have seven or more cards in your hand, it will have no effect. If you have fewer than seven cards in your hand, you’ll determine the difference and draw that many cards.")
        ruling("2011-09-22", "After the ability has triggered but before it resolves, you have the opportunity to cast spells and activate abilities.")
    }
}
