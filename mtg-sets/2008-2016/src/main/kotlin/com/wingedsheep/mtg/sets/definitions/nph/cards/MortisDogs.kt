package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Mortis Dogs
 * {3}{B}
 * Creature — Phyrexian Dog
 * 2/2
 * Whenever this creature attacks, it gets +2/+0 until end of turn.
 * When this creature dies, target player loses life equal to its power.
 */
val MortisDogs = card("Mortis Dogs") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Dog"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature attacks, it gets +2/+0 until end of turn.\n" +
        "When this creature dies, target player loses life equal to its power."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(2, 0, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        val t = target(Targets.Player)
        effect = Effects.LoseLife(DynamicAmounts.sourcePower(), t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "66"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3cae1f40-0e43-41d8-bc5c-aa9873f7d7d5.jpg?1783941312"
    }
}
