package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ProperBurial = card("Proper Burial") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control dies, you gain life equal to that creature's toughness."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dies()
        effect = Effects.GainLife(DynamicAmounts.triggeringToughness())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Luca Zontini"
        flavorText = "Properly honored dead gain the peace of the grave and freedom from the call of the Ghost Quarter."
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae8a4756-d82b-4c6d-b652-5c3722d3edec.jpg?1783943443"
    }
}
