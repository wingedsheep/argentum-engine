package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Meglonoth — Conflux #118
 * {3}{R}{G}{W} · Creature — Beast · 6 / 6
 *
 * Vigilance, trample
 * Whenever this creature blocks a creature, this creature deals damage to that creature's
 * controller equal to this creature's power.
 */
val Meglonoth = card("Meglonoth") {
    manaCost = "{3}{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Creature — Beast"
    power = 6
    toughness = 6
    oracleText = "Vigilance, trample\nWhenever this creature blocks a creature, this creature deals damage to that creature's controller equal to this creature's power."

    keywords(Keyword.VIGILANCE, Keyword.TRAMPLE)

    triggeredAbility {
        // One trigger per blocked creature, with that attacker as the triggering entity.
        trigger = Triggers.self.blocks(attackerFilter = GameObjectFilter.Creature)
        effect = Effects.DealDamage(DynamicAmounts.sourcePower(), EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "118"
        artist = "Steve Prescott"
        flavorText = "When the shards merged, Mayael found herself the general of Naya's mightiest army."
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b69e32b7-87d6-44a8-a544-5dabcd64c9f3.jpg?1783942466"
    }
}
