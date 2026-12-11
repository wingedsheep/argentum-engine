package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Elvish Berserker — Exodus #110
 * {G}
 * Creature — Elf Berserker
 * 1/1
 * Whenever this creature becomes blocked, it gets +1/+1 until end of turn for each creature blocking it.
 */
val ElvishBerserker = card("Elvish Berserker") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Berserker"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature becomes blocked, it gets +1/+1 until end of turn for each creature blocking it."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Effects.ModifyStats(
            DynamicAmounts.numberOfBlockers(),
            DynamicAmounts.numberOfBlockers(),
            EffectTarget.TriggeringEntity
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "110"
        artist = "Paolo Parente"
        flavorText = "Their fury scatters enemies like a pile of dry leaves."
        imageUri = "https://cards.scryfall.io/normal/front/d/f/dfa69a8e-1b75-4d93-918d-d772cec69e99.jpg?1783946506"
    }
}
