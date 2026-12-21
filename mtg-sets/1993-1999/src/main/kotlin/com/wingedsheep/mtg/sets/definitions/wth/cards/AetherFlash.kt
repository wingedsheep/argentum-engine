package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AetherFlash = card("Aether Flash") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature enters, this enchantment deals 2 damage to it."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).enters()
        effect = Effects.DealDamage(2, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "88"
        artist = "Ron Spencer"
        flavorText = "\"You can't get there from here. Well, you *can*—it just won't be fun.\"\n—Ertai, wizard adept"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28f6642d-393d-49a5-8c49-c1f62524ea20.jpg?1783946731"
        ruling("2004-10-04", "This is not a targeted ability, so it deals damage to creatures that can’t be targeted by spells and abilities.")
    }
}
