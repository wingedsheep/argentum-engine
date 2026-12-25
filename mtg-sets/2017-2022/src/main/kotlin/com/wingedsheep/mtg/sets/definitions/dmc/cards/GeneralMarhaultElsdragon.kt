package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GeneralMarhaultElsdragon = card("General Marhault Elsdragon") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Elf Warrior"
    power = 4
    toughness = 4
    oracleText = "Whenever a creature you control becomes blocked, it gets +3/+3 until end of turn for each " +
        "creature blocking it."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).becomesBlocked()
        effect = Effects.ModifyStats(DynamicAmounts.numberOfBlockers() * 3, DynamicAmounts.numberOfBlockers() * 3, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "31"
        artist = "Heonhwa"
        flavorText = "Driven by rage, directed by his emperor's claw."
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf2931bd-bedc-45e8-b3f0-e2a220dbac1b.jpg?1783921465"
        ruling("2022-09-09", "The ability triggers only once, no matter how many creatures are blocking it. The number of creatures blocking it is determined as the ability resolves.")
    }
}
