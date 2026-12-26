package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PowerstoneMinefield = card("Powerstone Minefield") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature attacks or blocks, this enchantment deals 2 damage to it."

    triggeredAbility {
        val creature = Triggers.a(GameObjectFilter.Creature)
        trigger = Triggers.or(creature.attacks(), creature.blocks())
        effect = Effects.DealDamage(2, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "115"
        artist = "Greg Hildebrandt"
        flavorText = "\"We have fought this far and lost too much. We will not turn back.\"\n—Grizzlegom"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b17807b9-8feb-48ac-813a-829577f5b9e8.jpg?1783945331"
    }
}
