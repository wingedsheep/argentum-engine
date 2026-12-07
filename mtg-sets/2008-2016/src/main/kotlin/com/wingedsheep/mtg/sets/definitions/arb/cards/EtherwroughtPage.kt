package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Etherwrought Page
 * {1}{W}{U}{B}
 * Artifact
 * At the beginning of your upkeep, choose one —
 * • You gain 2 life.
 * • Surveil 1.
 * • Each opponent loses 1 life.
 */
val EtherwroughtPage = card("Etherwrought Page") {
    manaCost = "{1}{W}{U}{B}"
    colorIdentity = "BUW"
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep, choose one —\n" +
        "• You gain 2 life.\n" +
        "• Surveil 1. (Look at the top card of your library. You may put that card into your graveyard.)\n" +
        "• Each opponent loses 1 life."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = ModalEffect.chooseOne(
            Mode.noTarget(Effects.GainLife(2), "You gain 2 life"),
            Mode.noTarget(Effects.Surveil(1), "Surveil 1"),
            Mode.noTarget(
                Effects.LoseLife(1, EffectTarget.PlayerRef(Player.EachOpponent)),
                "Each opponent loses 1 life"
            ),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "108"
        artist = "Howard Lyon"
        flavorText = "An unbound page is a riddle, free of cover and of context, a favorite token of the hegemon."
        imageUri = "https://cards.scryfall.io/normal/front/5/6/568785f1-47c7-4011-926f-44693f7e0233.jpg"
    }
}
