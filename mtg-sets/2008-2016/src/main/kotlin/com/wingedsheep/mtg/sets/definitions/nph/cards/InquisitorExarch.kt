package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode

/**
 * Inquisitor Exarch
 * {W}{W}
 * Creature — Phyrexian Cleric
 * 2/2
 * When this creature enters, choose one —
 * • You gain 2 life.
 * • Target opponent loses 2 life.
 */
val InquisitorExarch = card("Inquisitor Exarch") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Phyrexian Cleric"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, choose one —\n" +
        "• You gain 2 life.\n" +
        "• Target opponent loses 2 life."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = ModalEffect.chooseOne(
            Mode.noTarget(Effects.GainLife(2), "You gain 2 life"),
            mode("Target opponent loses 2 life") {
                val opponent = target(Targets.Opponent)
                effect = Effects.LoseLife(2, opponent)
            }
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "12"
        artist = "Igor Kieryluk"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49e241a0-a027-494b-8187-6ecb006d1d33.jpg?1783941326"
    }
}
