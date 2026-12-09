package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Impelled Giant — Eventide #58
 * {4}{R}{R} · Creature — Giant Warrior · 3/3
 *
 * Trample
 * Tap an untapped red creature you control other than this creature: This creature gets +X/+0
 * until end of turn, where X is the power of the creature tapped this way.
 *
 * X is read as the ability resolves: the tapped creature's live power while it is on the
 * battlefield, else its power as it last existed there (the engine re-stamps the cost's capture
 * when the creature leaves, so a pump after the tap counts).
 */
val ImpelledGiant = card("Impelled Giant") {
    manaCost = "{4}{R}{R}"
    typeLine = "Creature — Giant Warrior"
    power = 3
    toughness = 3
    oracleText = "Trample\nTap an untapped red creature you control other than this creature: This creature " +
        "gets +X/+0 until end of turn, where X is the power of the creature tapped this way."

    keywords(Keyword.TRAMPLE)

    activatedAbility {
        cost = Costs.TapPermanents(1, GameObjectFilter.Creature.withColor(Color.RED), excludeSelf = true)
        effect = Effects.ModifyStats(
            DynamicAmounts.powerOf(EffectTarget.TappedAsCost(0)),
            DynamicAmounts.fixed(0),
            EffectTarget.Self,
        )
        description = "Tap an untapped red creature you control other than this creature: This creature gets " +
            "+X/+0 until end of turn, where X is the power of the creature tapped this way."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "58"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b768940-409a-4876-809f-ef311002b944.jpg?1783942682"
        ruling(
            "2008-08-01",
            "Since the activated ability doesn't have a tap symbol in its cost, you can tap creatures that " +
                "haven't been under your control since your most recent turn began to pay the cost."
        )
        ruling(
            "2008-08-01",
            "The power of the creature you tap is checked as the ability resolves, not as the creature is " +
                "tapped, and not at any later time should the power of that creature change. If that creature " +
                "is no longer on the battlefield as the ability resolves, use the power it had when it was last " +
                "on the battlefield."
        )
    }
}
