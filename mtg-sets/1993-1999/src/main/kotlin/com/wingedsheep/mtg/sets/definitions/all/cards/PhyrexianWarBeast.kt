package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PhyrexianWarBeast = card("Phyrexian War Beast") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Phyrexian Beast"
    power = 3
    toughness = 4
    oracleText = "When this creature leaves the battlefield, sacrifice a land and this creature deals 1 damage to you."

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.SacrificeOwn(GameObjectFilter.Land) then Effects.DealDamage(1, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "127a"
        artist = "Bill Sienkiewicz"
        flavorText = "\"Deal with the spawn of Phyrexia cautiously; only with time may we control them.\"\n—Arcum Dagsson, Soldevi Machinist"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e7a83384-8762-4028-8cab-b690593790a6.jpg?1783947162"
    }
}
