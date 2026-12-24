package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HeatOfBattle = card("Heat of Battle") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature blocks, this enchantment deals 1 damage to that creature's controller."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).blocks()
        effect = Effects.DealDamage(1, EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "88"
        artist = "Matthew D. Wilson"
        flavorText = "\"Takara, it's me!\" shouted Starke. It was no use—she obeyed Volrath."
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8dbb98db-f2ee-446f-9170-dd05b1a7dbd8.jpg?1783946555"
    }
}
