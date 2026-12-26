package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RighteousIndignation = card("Righteous Indignation") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature blocks a black or red creature, the blocking creature gets +1/+1 until end of " +
        "turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).blocks(
            attackerFilter = GameObjectFilter.Creature.withAnyColor(Color.BLACK, Color.RED)
        )
        effect = Effects.ModifyStats(1, 1, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "46"
        artist = "Val Mayerik"
        flavorText = "\"You are the disease that plagues Mercadia. I am the healer's knife that will cut you out.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c1fb6335-cfd8-438c-b936-09b850d61b28.jpg?1783945975"
    }
}
