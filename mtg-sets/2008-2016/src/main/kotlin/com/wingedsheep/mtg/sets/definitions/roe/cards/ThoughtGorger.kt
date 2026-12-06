package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Thought Gorger
 * {2}{B}{B}
 * Creature — Horror
 * 2/2
 *
 * Trample
 * When this creature enters, put a +1/+1 counter on it for each card in your hand. If you do,
 * discard your hand.
 * When this creature leaves the battlefield, draw a card for each +1/+1 counter on it.
 *
 * Modeling notes:
 *  - "If you do" is an [Effects.IfYouDo] gated on [SuccessCriterion.CountersAdded]: the hand is
 *    discarded only when counters were actually placed. If the Gorger has left the battlefield
 *    before the trigger resolves it is a new object (CR 400.7), no counters land, and the hand is
 *    kept (first ruling). An empty hand places zero counters and discards nothing either way.
 *  - The hand is counted before it is discarded, inside the same resolution, so every counted
 *    card is discarded (third ruling).
 *  - The leaves trigger counts *all* +1/+1 counters the Gorger had as it last existed on the
 *    battlefield (second ruling) — [DynamicAmounts.lastKnownSourceCounters] reads the
 *    leaves-the-battlefield snapshot, since the counters are gone by resolution.
 */
val ThoughtGorger = card("Thought Gorger") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 2
    toughness = 2
    oracleText = "Trample\n" +
        "When this creature enters, put a +1/+1 counter on it for each card in your hand. " +
        "If you do, discard your hand.\n" +
        "When this creature leaves the battlefield, draw a card for each +1/+1 counter on it."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.IfYouDo(
            action = Effects.AddDynamicCounters(
                CounterType.PLUS_ONE_PLUS_ONE,
                DynamicAmounts.cardsInYourHand(),
                EffectTarget.Self,
            ),
            then = Patterns.Hand.discardHand(),
            successCriterion = SuccessCriterion.CountersAdded,
            descriptionOverride = "Put a +1/+1 counter on this creature for each card in your hand. " +
                "If you do, discard your hand.",
        )
        description = "When this creature enters, put a +1/+1 counter on it for each card in your " +
            "hand. If you do, discard your hand."
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.DrawCards(DynamicAmounts.lastKnownSourceCounters(CounterType.PLUS_ONE_PLUS_ONE))
        description = "When this creature leaves the battlefield, draw a card for each +1/+1 counter on it."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "129"
        artist = "Jason Felix"
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f9b6b512-6252-4899-bb9c-5c304f37d10a.jpg?1783941980"
        ruling("2010-06-15", "As Thought Gorger's first ability resolves, putting a +1/+1 counter on it for each card in your hand is mandatory. The effect says \"if you do\" because performing that action might be impossible. If Thought Gorger has left the battlefield by the time the ability resolves, you can't put any +1/+1 counters on it, so you won't discard your hand.")
        ruling("2010-06-15", "When Thought Gorger's second ability resolves, its last existence on the battlefield is checked to see how many +1/+1 counters it had on it. All of them are counted, not just the ones put on it by its \"enters\" ability.")
        ruling("2010-06-15", "Once an ability starts to resolve, it's too late to respond to it. For example, you can't count a card in your hand while determining how many +1/+1 counters Thought Gorger gets and then cast it in response. If a card is counted, it'll be discarded.")
    }
}
