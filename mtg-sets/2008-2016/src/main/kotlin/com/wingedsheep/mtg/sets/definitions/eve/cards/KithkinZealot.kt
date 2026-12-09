package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Kithkin Zealot
 * {1}{W}
 * Creature — Kithkin Cleric
 * 1/3
 * When this creature enters, you gain 1 life for each black and/or red permanent target opponent controls.
 *
 * The count is a battlefield aggregate over [Player.TargetOpponent], read on resolution; a permanent
 * that is both black and red counts once.
 */
val KithkinZealot = card("Kithkin Zealot") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kithkin Cleric"
    power = 1
    toughness = 3
    oracleText = "When this creature enters, you gain 1 life for each black and/or red permanent " +
        "target opponent controls."

    triggeredAbility {
        trigger = Triggers.self.enters()
        target(Targets.Opponent)
        effect = Effects.GainLife(
            DynamicAmounts.battlefield(
                Player.TargetOpponent,
                GameObjectFilter.Permanent.withAnyColor(Color.BLACK, Color.RED)
            ).count()
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "9"
        artist = "Scott Altmann"
        flavorText = "The more his flock fears, the more power he wields."
        imageUri = "https://cards.scryfall.io/normal/front/7/6/76f9a29c-9219-424f-a703-dccffbf23cdc.jpg"
    }
}
