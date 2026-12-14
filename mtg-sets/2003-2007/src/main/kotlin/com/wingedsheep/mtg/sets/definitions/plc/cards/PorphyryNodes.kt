package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Porphyry Nodes — Planar Chaos #28
 * {W} · Enchantment
 *
 * At the beginning of your upkeep, destroy the creature with the least power. It can't be
 * regenerated. If two or more creatures are tied for least power, you choose one of them.
 * When there are no creatures on the battlefield, sacrifice this enchantment.
 *
 * The white Drop of Honey. The destroy doesn't target: the least-power creature is found, and a tie
 * broken, as the trigger resolves, never offering one with indestructible.
 */
val PorphyryNodes = card("Porphyry Nodes") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, destroy the creature with the least power. " +
        "It can't be regenerated. If two or more creatures are tied for least power, you choose one of them.\n" +
        "When there are no creatures on the battlefield, sacrifice this enchantment."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.DestroyLeastPowerCreature(noRegenerate = true)
        description = "At the beginning of your upkeep, destroy the creature with the least power. " +
            "It can't be regenerated. If two or more creatures are tied for least power, you choose one of them."
    }

    stateTriggeredAbility {
        condition = Conditions.NoCreaturesOnBattlefield
        effect = Effects.SacrificeTarget(EffectTarget.Self)
        description = "When there are no creatures on the battlefield, sacrifice this enchantment."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/21a8f0e5-8fec-45b2-a6a0-59d7b493a259.jpg?1783943165"
        ruling("2021-03-19", "The first ability of Porphyry Nodes doesn't target. You can destroy a creature with shroud or protection from white.")
        ruling("2021-03-19", "No player can take actions between the time you choose which creature to destroy and the time it's destroyed.")
        ruling("2021-03-19", "If one of the creatures with the least power has indestructible, you must destroy one without indestructible. If all creatures with the least power have indestructible, you don't destroy any creature.")
        ruling("2021-03-19", "If all creatures on the battlefield leave and immediately return (perhaps because Momentary Blink exiled and returned the only creature), the last ability of Porphyry Nodes triggers. You'll sacrifice it even though a creature's on the battlefield by the time the ability resolves.")
    }
}
