package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val YunasWhistle = card("Yuna's Whistle") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Reveal cards from the top of your library until you reveal a creature card. Put that card into " +
        "your hand and the rest on the bottom of your library in a random order. When you reveal a " +
        "creature card this way, put X +1/+1 counters on target creature you control, where X is the mana " +
        "value of that card."

    spell {
        effect = Effects.Pipeline {
            val (hit, seen) = gatherUntilMatch(GameObjectFilter.Creature)
            toHand(hit, revealed = true)
            toLibraryBottom(exclude(seen, hit), order = CardOrder.Random)
            ifNotEmpty(hit) {
                run(Effects.ReflexiveTrigger(action = Effects.Nothing, optional = false) {
                    val t = target(TargetFilter.CreatureYouControl)
                    effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.manaValueOf(hit), t)
                })
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "75"
        artist = "Norikatsu Miyoshi"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e591a23-15c3-4a65-a9d2-d1ce0f83552c.jpg?1783906349"
        ruling("2025-06-06", "You don't choose a target for Yuna's Whistle at the time you cast it. Rather, a second \"reflexive\" ability triggers when you reveal a creature card this way. You choose a target for that ability as it goes on the stack. Each player may respond to this triggered ability as normal.")
        ruling("2025-06-06", "If the revealed card has {X} in its mana cost, X is 0 for the purpose of determining its mana value.")
    }
}
