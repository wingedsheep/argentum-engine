package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Sirocco = card("Sirocco") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Target player reveals their hand. For each blue instant card revealed this way, that player " +
        "discards that card unless they pay 4 life."

    spell {
        target(Targets.Player)
        effect = Effects.ForEachPlayer(Player.TargetPlayer, Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.You), revealed = true)
            val instants = filter(hand, GameObjectFilter.Instant.withColor(Color.BLUE))
            run(Effects.ForEachInCollection(
                instants,
                Effects.MayPay(
                    cost = Effects.PayLife(4),
                    then = Effects.Nothing,
                    otherwise = Effects.Pipeline {
                        discard(gather(CardSource.Entity(EffectTarget.IterationEntity)))
                    },
                    subject = EffectTarget.IterationEntity
                )
            ))
        })
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "192"
        artist = "Alan Rabinowitz"
        flavorText = "\"Blow, fiery wind, / strip illusion from the eye. / Blow, fiery wind of truth.\"\n—Femeref chant"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ce37492e-4f07-4171-97d4-84f28fb4e2be.jpg?1783947074"
        ruling("2014-02-01", "If you target yourself with this spell, you must reveal your entire hand to the other players just as any other player would.")
    }
}
