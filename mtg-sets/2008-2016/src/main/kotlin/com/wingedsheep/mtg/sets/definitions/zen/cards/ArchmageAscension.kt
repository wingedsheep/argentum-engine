package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.ReplaceDrawWith
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Archmage Ascension — Zendikar #42
 * {2}{U} · Enchantment · Rare
 *
 * At the beginning of each end step, if you drew two or more cards this turn, you may put a quest
 * counter on this enchantment.
 * As long as this enchantment has six or more quest counters on it, if you would draw a card, you
 * may instead search your library for a card, put that card into your hand, then shuffle.
 *
 * Modeling notes:
 *  - The quest trigger is an intervening-if on the per-player draw count
 *    ([Conditions.YouDrewCardsThisTurn]), which counts every draw this turn, even ones made before
 *    the enchantment entered.
 *  - The second ability is an optional [ReplaceDrawWith] gated through its `restrictions` slot on
 *    [Conditions.SourceCounterCountAtLeast] — the replacement processor evaluates restrictions with
 *    this enchantment as the source, so the gate reads its own quest counters. The engine offers it
 *    per individual draw (ruling: a multi-card draw is replaced one card at a time, each with its own
 *    search and shuffle). The found card is put into hand, not drawn.
 */
val ArchmageAscension = card("Archmage Ascension") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each end step, if you drew two or more cards this turn, you may " +
        "put a quest counter on this enchantment.\n" +
        "As long as this enchantment has six or more quest counters on it, if you would draw a card, " +
        "you may instead search your library for a card, put that card into your hand, then shuffle."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.YouDrewCardsThisTurn(2)
        optional = true
        effect = Effects.AddCounters(CounterType.QUEST, 1, EffectTarget.Self)
        description = "At the beginning of each end step, if you drew two or more cards this turn, " +
            "you may put a quest counter on this enchantment."
    }

    replacementEffect(
        ReplaceDrawWith(
            replacementEffect = Patterns.Library.searchLibrary(),
            optional = true,
            appliesTo = EventPattern.DrawEvent(player = Player.You),
            restrictions = listOf(Conditions.SourceCounterCountAtLeast(CounterType.QUEST, 6))
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/d/b/dbfe803d-88d7-4ad2-b3d8-c41c123d8bf3.jpg?1783942166"
        ruling(
            "2009-10-01",
            "Archmage Ascension's first ability has an \"intervening 'if' clause.\" It won't trigger at all unless you've already drawn two or more cards by the time the end step begins."
        )
        ruling(
            "2009-10-01",
            "If an effect would cause you to draw multiple cards while Archmage Ascension has six or more quest counters on it, each individual draw may be replaced by Archmage Ascension's effect. Process the draws one at a time. Even if you use the reasonable shortcut of finding all of the cards at once and only physically shuffling once, the game will consider you to have searched and shuffled once per card."
        )
        ruling(
            "2009-10-01",
            "If a spell or ability causes you to put cards in your hand without specifically using the word \"draw,\" Archmage Ascension's abilities ignore it."
        )
        ruling(
            "2009-10-01",
            "If two or more replacement effects would apply to a card-drawing event, the player who's drawing the card chooses what order to apply them. It's possible that after applying one of them, the others will no longer be applicable because the player would no longer draw a card. For example, if you control more than one Archmage Ascension with six quest counters on it and you would draw a card, each Archmage Ascension's replacement effect could apply. Once you use one, the rest are no longer applicable."
        )
    }
}
