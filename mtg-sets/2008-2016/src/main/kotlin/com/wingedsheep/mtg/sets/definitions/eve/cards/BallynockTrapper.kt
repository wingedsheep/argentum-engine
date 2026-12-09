package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Ballynock Trapper
 * {3}{W}
 * Creature — Kithkin Soldier
 * 2/2
 * {T}: Tap target creature.
 * Whenever you cast a white spell, you may untap this creature.
 */
val BallynockTrapper = card("Ballynock Trapper") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kithkin Soldier"
    power = 2
    toughness = 2
    oracleText = "{T}: Tap target creature.\nWhenever you cast a white spell, you may untap this creature."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature)
        effect = Effects.Tap(creature)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.WHITE))
        optional = true
        effect = Effects.Untap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "2"
        artist = "Randy Gallegos"
        flavorText = "No matter how large or small, fierce or fleeting, the kithkin have a trap for it."
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b10d37b-2cbc-4061-b25a-ad8ff3944ad3.jpg"
    }
}
