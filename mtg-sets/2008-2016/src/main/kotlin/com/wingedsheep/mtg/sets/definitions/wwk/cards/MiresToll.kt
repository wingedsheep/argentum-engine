package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Mire's Toll — Worldwake #60
 * {B} · Sorcery · Common
 *
 * Target player reveals a number of cards from their hand equal to the number of Swamps you
 * control. You choose one of them. That player discards that card.
 *
 * Same two-chooser pipeline as Disciple of Phenax: the targeted player picks which cards to reveal
 * (clamped to their hand size), then the caster picks one of those to be discarded. Swamps (any
 * land with the Swamp subtype) are counted on resolution; with none, nothing is revealed or discarded.
 */
val MiresToll = card("Mire's Toll") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player reveals a number of cards from their hand equal to the number of Swamps " +
        "you control. You choose one of them. That player discards that card."

    spell {
        target(Targets.Player)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.TargetPlayer))
            val revealed = chooseExactly(
                DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Swamp")).count(),
                from = hand,
                chooser = Chooser.TargetPlayer,
                prompt = "Choose cards to reveal",
                selectedLabel = "Reveal"
            )
            reveal(revealed)
            val chosen = chooseExactly(
                1,
                from = revealed,
                chooser = Chooser.Controller,
                prompt = "Choose a revealed card for that player to discard",
                selectedLabel = "Discard"
            )
            move(
                chosen,
                CardDestination.ToZone(Zone.GRAVEYARD, Player.TargetPlayer),
                moveType = MoveType.Discard
            )
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "60"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d6976c2-f2a0-4993-a428-9469ada5ca37.jpg"
        flavorText = "As the bridge snapped, Berko was sure he heard the swamp laughing at him."
    }
}
