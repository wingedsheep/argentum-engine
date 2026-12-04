package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Putrefax
 * {3}{G}{G}
 * Creature — Phyrexian Horror
 * 5/3
 *
 * Trample, haste
 * Infect
 * At the beginning of the end step, sacrifice this creature.
 *
 * "The end step" is every end step, not just yours: [Triggers.anyPlayer] (Ball Lightning's shape).
 */
val Putrefax = card("Putrefax") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Horror"
    power = 5
    toughness = 3
    oracleText = "Trample, haste\n" +
        "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "At the beginning of the end step, sacrifice this creature."

    keywords(Keyword.TRAMPLE, Keyword.HASTE, Keyword.INFECT)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.SacrificeTarget(EffectTarget.Self)
        description = "At the beginning of the end step, sacrifice this creature."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "126"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b2b2c3f9-a831-4fd2-80e8-b67b0df3e98b.jpg?1783941717"
    }
}
