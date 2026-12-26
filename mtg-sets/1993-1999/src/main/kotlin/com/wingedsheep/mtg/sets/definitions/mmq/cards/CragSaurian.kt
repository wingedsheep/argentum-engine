package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CragSaurian = card("Crag Saurian") {
    manaCost = "{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard"
    power = 4
    toughness = 4
    oracleText = "Whenever a source deals damage to this creature, that source's controller gains control of this " +
        "creature."

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage(by = GameObjectFilter.Any)
        effect = Effects.GiveControl(EffectTarget.Self, EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "185"
        artist = "Matthew D. Wilson"
        flavorText = "It follows the strongest leader—the one with the longest whip."
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f0907a5-938e-4ef4-aa85-e7c1ae4317a6.jpg?1783945941"
    }
}
