package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Squeaking Pie Grubfellows — Morningtide #78
 * {3}{B} · Creature — Goblin Shaman · 3/2
 *
 * Kinship — At the beginning of your upkeep, you may look at the top card of your library. If it
 * shares a creature type with this creature, you may reveal it. If you do, each opponent discards
 * a card.
 *
 * Same kinship pipeline as Wolf-Skull Shaman: an optional look, a peek at the top card (it stays
 * on top), an optional pick restricted to cards sharing a creature type with the Grubfellows, and
 * [Patterns.Hand.eachOpponentDiscards] only when a card was revealed ("If you do").
 */
val SqueakingPieGrubfellows = card("Squeaking Pie Grubfellows") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Goblin Shaman"
    power = 3
    toughness = 2
    oracleText = "Kinship — At the beginning of your upkeep, you may look at the top card of your " +
        "library. If it shares a creature type with this creature, you may reveal it. If you do, " +
        "each opponent discards a card."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(
            Effects.Pipeline {
                val looked = gather(CardSource.TopOfLibrary(1))
                val (revealed, _) = chooseUpToSplit(
                    1,
                    from = looked,
                    filter = GameObjectFilter.Any.sharingCreatureTypeWith(EffectTarget.Self),
                    prompt = "Reveal it to have each opponent discard a card?",
                    selectedLabel = "Reveal",
                    remainderLabel = "Keep it hidden",
                    showAllCards = true,
                )
                ifNotEmpty(revealed) {
                    reveal(revealed)
                    run(Patterns.Hand.eachOpponentDiscards(1))
                }
            },
            prompt = "Look at the top card of your library?",
        )
        description = "Kinship — At the beginning of your upkeep, you may look at the top card of " +
            "your library. If it shares a creature type with this creature, you may reveal it. If " +
            "you do, each opponent discards a card."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "78"
        artist = "Jim Pavelec"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81290ae9-9217-482a-ae1a-be1a0ef47b5d.jpg?1783942789"
        ruling(
            "2008-04-01",
            "You don't have to reveal the top card of your library, even if it shares a creature " +
                "type with the creature that has the kinship ability."
        )
        ruling(
            "2008-04-01",
            "After the kinship ability finishes resolving, the card you looked at remains on top of " +
                "your library."
        )
        ruling(
            "2008-04-01",
            "If you have multiple creatures with kinship abilities, each triggers and resolves " +
                "separately. You'll look at the same card for each one, unless you have some method " +
                "of shuffling your library or moving that card to a different zone."
        )
        ruling(
            "2008-04-01",
            "If the top card of your library is already revealed (due to Magus of the Future, for " +
                "example), you still have the option to reveal it or not as part of a kinship " +
                "ability's effect."
        )
    }
}
