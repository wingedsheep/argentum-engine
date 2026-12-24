package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SetMaximumHandSize
import com.wingedsheep.sdk.scripting.SkipStepOrPhase

val Recycle = card("Recycle") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Skip your draw step.\n" +
        "Whenever you play a card, draw a card.\n" +
        "Your maximum hand size is two."

    staticAbility {
        ability = SkipStepOrPhase(TurnPart.DRAW_STEP)
    }

    triggeredAbility {
        trigger = Triggers.or(Triggers.you.casts(), Triggers.you.playsLand())
        effect = Effects.DrawCards(1)
    }

    staticAbility {
        ability = SetMaximumHandSize(amount = DynamicAmounts.fixed(2))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "248"
        artist = "Phil Foglio"
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae984b86-ac6d-45e2-9c8d-0b7ac50021a1.jpg?1783946613"
        ruling("2018-07-13", "To play a card means to play a land or to cast a spell that's a card (and not a copy of a card).")
        ruling("2009-10-01", "If multiple effects modify your hand size, apply them in timestamp order. For example, if you put Spellbook (an artifact that says you have no maximum hand size) onto the battlefield and then put Recycle onto the battlefield, your maximum hand size will be two. However, if those permanents entered in the opposite order, you would have no maximum hand size.")
        ruling("2007-02-01", "Your maximum hand size is checked only during the cleanup step of your turn. At any other time, you may have any number of cards in hand.")
        ruling("2007-02-01", "Countering a spell that has been cast will not prevent you from drawing the card.")
    }
}
