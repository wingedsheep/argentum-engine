package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Tormentor Exarch
 * {3}{R}
 * Creature — Phyrexian Cleric
 * 2/2
 * When this creature enters, choose one —
 * • Target creature gets +2/+0 until end of turn.
 * • Target creature gets -0/-2 until end of turn.
 */
val TormentorExarch = card("Tormentor Exarch") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phyrexian Cleric"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, choose one —\n" +
        "• Target creature gets +2/+0 until end of turn.\n" +
        "• Target creature gets -0/-2 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = ModalEffect.chooseOne(
            mode("Target creature gets +2/+0 until end of turn") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.ModifyStats(2, 0, creature)
            },
            mode("Target creature gets -0/-2 until end of turn") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.ModifyStats(0, -2, creature)
            }
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "97"
        artist = "Brad Rigney"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/4886eb6a-0f6a-4ea7-8e85-4a27d1a6f03b.jpg?1783941304"
    }
}
