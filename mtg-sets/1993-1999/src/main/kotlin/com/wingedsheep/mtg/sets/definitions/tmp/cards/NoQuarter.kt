package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NoQuarter = card("No Quarter") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature becomes blocked by a creature with lesser power, destroy the blocking creature.\n" +
        "Whenever a creature blocks a creature with lesser power, destroy the attacking creature."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).blocksOrBecomesBlocked(
            by = GameObjectFilter.Creature.powerLessThanEntity(EffectTarget.TriggeringEntity)
        )
        effect = Effects.Destroy(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "193"
        artist = "Doug Chaffee"
        flavorText = "As Gerrard and Greven neared each other, the moggs caught between them realized they should flee."
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7c317ee7-ed92-4e3e-92bb-502099caccf8.jpg?1783946626"
    }
}
