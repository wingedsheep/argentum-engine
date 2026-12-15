package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate

/**
 * Dead // Gone (PLC 113) — split-layout spell.
 *
 * Dead {R} — Instant
 *   Dead deals 2 damage to target creature.
 *
 * Gone {2}{R} — Instant
 *   Return target creature you don't control to its owner's hand.
 */
val DeadGone = card("Dead // Gone") {
    layout = CardLayout.SPLIT
    colorIdentity = "R"

    face("Dead") {
        manaCost = "{R}"
        typeLine = "Instant"
        oracleText = "Dead deals 2 damage to target creature."

        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.DealDamage(2, creature)
        }
    }

    face("Gone") {
        manaCost = "{2}{R}"
        typeLine = "Instant"
        oracleText = "Return target creature you don't control to its owner's hand."

        spell {
            val creature = target(
                TargetFilter(
                    GameObjectFilter.Creature.withControllerPredicate(ControllerPredicate.Not(ControllerPredicate.ControlledByYou)),
                ),
            )
            effect = Effects.ReturnToHand(creature)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "113"
        artist = "Tomas Giorello"
        imageUri = "https://cards.scryfall.io/normal/front/9/6/96fd8d8e-8f2a-4240-bcb7-18f73fd47bd5.jpg?1783943145"
        ruling("2022-12-08", "To cast a split card, choose one of its halves to cast. There's no way to cast both halves of this split card.")
        ruling("2022-12-08", "Split cards have two card faces on a single card. The characteristics of the half you didn't cast are ignored while the spell is on the stack.")
        ruling("2022-12-08", "Each split card is a single card. For example, if you discard a split card, you've discarded one card, not two. If an effect counts the number of sorcery cards in your graveyard, Assault // Battery counts once, not twice.")
        ruling("2022-12-08", "Each split card has two names. If an effect instructs you to choose a card name, you may choose one of those names, but not both.")
        ruling("2022-12-08", "A split card's characteristics are a combination of its two halves while it is not on the stack. For example, Assault // Battery has a mana value of 5 while it is in your library. If an effect allows you to search your library for a card with mana value 4 or less, you can't find Assault // Battery.")
        ruling("2022-12-08", "If an effect allows you to cast a spell with certain characteristics, consider only the characteristics of the half you're casting. For example, if an effect allows you to cast a sorcery spell with mana value 2 or less from among cards in your graveyard, you could cast Assault this way, but not Battery.")
        ruling("2022-12-08", "If you copy a spell that's half of a split card, the copy copies that same half. For example, if you copy Assault, the copy is also Assault, not Battery.")
    }
}
