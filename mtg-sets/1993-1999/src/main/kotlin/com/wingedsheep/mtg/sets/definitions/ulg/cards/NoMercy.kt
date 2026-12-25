package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NoMercy = card("No Mercy") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature deals damage to you, destroy it."

    triggeredAbility {
        trigger = Triggers.you.isDealtDamage(GameObjectFilter.Creature)
        effect = Effects.Destroy(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "Mark Tedin"
        flavorText = "\"We had years to prepare, while they had mere minutes.\"\n—Kerrick, sleeper agent"
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4e2fc29c-0223-4b03-864f-eb9149abc921.jpg?1783946242"
        ruling("2022-12-08", "No Mercy’s ability triggers whenever any creature, including creatures you control, deals damage to you, not only combat damage.")
    }
}
