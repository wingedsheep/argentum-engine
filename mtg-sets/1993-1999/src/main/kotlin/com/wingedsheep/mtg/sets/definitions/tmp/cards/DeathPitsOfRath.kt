package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DeathPitsOfRath = card("Death Pits of Rath") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature is dealt damage, destroy it. It can't be regenerated."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).isDealtDamage()
        effect = Effects.Destroy(EffectTarget.TriggeringEntity, noRegenerate = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "127"
        artist = "Joel Biske"
        flavorText = "As the sludge below began to shift and take shapes, Gerrard turned from the railing to Orim. \"I suppose,\" he said, \"it's a little too late for prayer, isn't it?\""
        imageUri = "https://cards.scryfall.io/normal/front/7/2/72122e8f-97ab-495e-aade-5d736c432873.jpg?1783946643"
    }
}
