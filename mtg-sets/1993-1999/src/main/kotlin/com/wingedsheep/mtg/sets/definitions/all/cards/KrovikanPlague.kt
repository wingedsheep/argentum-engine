package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val KrovikanPlague = card("Krovikan Plague") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant non-Wall creature you control\n" +
        "When this Aura enters, draw a card at the beginning of the next turn's upkeep.\n" +
        "Tap enchanted creature: This Aura deals 1 damage to any target. Put a -0/-1 counter on enchanted " +
        "creature. Activate only if enchanted creature is untapped."

    auraTarget = TargetObject(filter = TargetFilter(GameObjectFilter.Creature.notSubtype(Subtype.WALL).youControl()))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    activatedAbility {
        cost = Costs.TapAttachedCreature
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t) then
            Effects.AddCounters(CounterType.MINUS_ZERO_MINUS_ONE, 1, EffectTarget.EnchantedPermanent)
        description = "Tap enchanted creature: This Aura deals 1 damage to any target. Put a -0/-1 counter on enchanted creature. Activate only if enchanted creature is untapped."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "54"
        artist = "Liz Danforth"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b258e192-20af-4a45-981f-05181f4cd997.jpg?1783947185"
        ruling("2004-10-04", "The Aura will be put into the graveyard if you lose control of the creature or if it somehow becomes a Wall.")
    }
}
