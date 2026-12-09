package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Cinder Pyromancer
 * {2}{R}
 * Creature — Elemental Shaman
 * 0/1
 * {T}: This creature deals 1 damage to target player or planeswalker.
 * Whenever you cast a red spell, you may untap this creature.
 */
val CinderPyromancer = card("Cinder Pyromancer") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Shaman"
    power = 0
    toughness = 1
    oracleText = "{T}: This creature deals 1 damage to target player or planeswalker.\n" +
        "Whenever you cast a red spell, you may untap this creature."

    activatedAbility {
        cost = Costs.Tap
        val victim = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(1, victim)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.RED))
        optional = true
        effect = Effects.Untap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "50"
        artist = "Greg Staples"
        flavorText = "\"If the whole world burns, I'll never grow cold.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6125689-0098-4e52-bed8-24840d22cdc1.jpg"
    }
}
