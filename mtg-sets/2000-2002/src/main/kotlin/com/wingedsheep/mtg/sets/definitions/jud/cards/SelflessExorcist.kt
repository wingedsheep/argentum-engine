package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SelflessExorcist = card("Selfless Exorcist") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 3
    toughness = 4
    oracleText = "{T}: Exile target creature card from a graveyard. That card deals damage equal to its power to this creature."

    activatedAbility {
        cost = Costs.Tap
        val card = target(TargetFilter.CreatureInGraveyard)
        effect = Effects.Pipeline {
            val exiled = moveTracked(gather(CardSource.Entity(card)), CardDestination.ToZone(Zone.EXILE))
            val source = exiled.asTarget
            run(Effects.DealDamage(DynamicAmounts.powerOf(source), EffectTarget.Self, damageSource = source))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9b1c300-aec3-4512-9902-309615e86c73.jpg"
        ruling("2013-04-15", "Abilities that define the card’s power work in exile, including those that determine a * value.")
    }
}
