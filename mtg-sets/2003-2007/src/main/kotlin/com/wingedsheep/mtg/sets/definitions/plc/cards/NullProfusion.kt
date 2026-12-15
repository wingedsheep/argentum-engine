package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SetMaximumHandSize
import com.wingedsheep.sdk.scripting.SkipStepOrPhase
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate

/**
 * Null Profusion — Planar Chaos #89
 * {4}{B}{B} · Enchantment
 *
 * Skip your draw step.
 * Whenever you play a card, draw a card.
 * Your maximum hand size is two.
 *
 * "Play a card" is playing a land or casting a card as a spell, so the trigger is one ability over
 * both events (`Triggers.or`). The cast side requires [SpellCastPredicate.IsCard]: casting a copy
 * of a card (Isochron Scepter) isn't playing a card, per the ruling. The draw trigger fires on cast,
 * so countering the spell doesn't stop it.
 */
val NullProfusion = card("Null Profusion") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Skip your draw step.\n" +
        "Whenever you play a card, draw a card.\n" +
        "Your maximum hand size is two."

    staticAbility {
        ability = SkipStepOrPhase(TurnPart.DRAW_STEP)
    }

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.you.casts(requires = setOf(SpellCastPredicate.IsCard)),
            Triggers.you.playsLand()
        )
        effect = Effects.DrawCards(1)
        description = "Whenever you play a card, draw a card."
    }

    staticAbility {
        ability = SetMaximumHandSize(amount = DynamicAmounts.fixed(2))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "89"
        artist = "Kev Walker"
        flavorText = "\"Some say that time is cyclical and that history inevitably repeats. My will is my own. " +
            "I won't bow to fate.\"\n—Volrath"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c996792c-0846-4b78-bce5-1c6ad29640f6.jpg?1783943150"
        ruling(
            "2009-10-01",
            "If multiple effects modify your hand size, apply them in timestamp order. For example, if you put " +
                "Spellbook (an artifact that says you have no maximum hand size) onto the battlefield and then put " +
                "Null Profusion onto the battlefield, your maximum hand size will be two. However, if those " +
                "permanents entered in the opposite order, you would have no maximum hand size."
        )
        ruling(
            "2007-02-01",
            "The triggered ability will trigger when you play a land card or cast a nonland card as a spell. " +
                "It won't trigger when you play a copy of a card, such as with Isochron Scepter."
        )
        ruling(
            "2007-02-01",
            "Your maximum hand size is checked only during the cleanup step of your turn. At any other time, " +
                "you may have any number of cards in hand."
        )
        ruling("2007-02-01", "Countering a spell that has been cast will not prevent you from drawing the card.")
    }
}
