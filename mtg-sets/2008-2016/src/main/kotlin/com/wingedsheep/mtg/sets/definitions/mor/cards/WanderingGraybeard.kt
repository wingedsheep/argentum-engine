package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Wandering Graybeard — Morningtide #27
 * {3}{W}{W} · Creature — Giant Wizard · 4/4
 *
 * Kinship — At the beginning of your upkeep, you may look at the top card of your library. If it
 * shares a creature type with this creature, you may reveal it. If you do, you gain 4 life.
 *
 * Same kinship pipeline as Wolf-Skull Shaman: an optional look, a peek at the top card (it stays
 * on top), an optional pick restricted to cards sharing a creature type with the Graybeard, and the
 * life gain only when a card was revealed ("If you do").
 */
val WanderingGraybeard = card("Wandering Graybeard") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Giant Wizard"
    power = 4
    toughness = 4
    oracleText = "Kinship — At the beginning of your upkeep, you may look at the top card of your " +
        "library. If it shares a creature type with this creature, you may reveal it. If you do, " +
        "you gain 4 life."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(
            Effects.Pipeline {
                val looked = gather(CardSource.TopOfLibrary(1))
                val (revealed, _) = chooseUpToSplit(
                    1,
                    from = looked,
                    filter = GameObjectFilter.Any.sharingCreatureTypeWith(EffectTarget.Self),
                    prompt = "Reveal it to gain 4 life?",
                    selectedLabel = "Reveal",
                    remainderLabel = "Keep it hidden",
                    showAllCards = true,
                )
                ifNotEmpty(revealed) {
                    reveal(revealed)
                    run(Effects.GainLife(4))
                }
            },
            prompt = "Look at the top card of your library?",
        )
        description = "Kinship — At the beginning of your upkeep, you may look at the top card of " +
            "your library. If it shares a creature type with this creature, you may reveal it. If " +
            "you do, you gain 4 life."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "27"
        artist = "Nils Hamm"
        flavorText = "His tales are as tall as he is, and only a giant's life is long enough to listen to them all."
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ea5c82f9-4bc5-4326-92c0-d2aa4b4838a5.jpg?1783942802"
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
