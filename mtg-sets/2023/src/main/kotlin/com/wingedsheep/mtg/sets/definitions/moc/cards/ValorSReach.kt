package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ValorSReach = card("Valor's Reach") {
    colorIdentity = ""
    typeLine = "Plane — Kylem"
    oracleText = "Whenever your team attacks with exactly two creatures, those creatures gain double strike until end of turn.\nWhenever chaos ensues, untap up to two target creatures your team controls. If it's a main phase, there is an additional combat phase after this phase, followed by an additional main phase."

    triggeredAbility {
        trigger = Triggers.you.attacks()
        triggerRestriction = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.attacking()).count(),
            ComparisonOperator.EQ, 2
        )
        effect = Effects.ForEachInCollection(
            CollectionSlot.TriggerCaptured,
            Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, EffectTarget.IterationEntity)
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        targets(
            TargetFilter.Creature.withControllerPredicate(ControllerPredicate.Not(ControllerPredicate.ControlledByOpponent)),
            count = 2, optional = true
        )
        effect = Effects.UntapEachTarget() then Effects.If(
            Conditions.IsInPhase(Phase.PRECOMBAT_MAIN, Phase.POSTCOMBAT_MAIN, yoursOnly = false),
            Effects.AddCombatPhase then Effects.AddMainPhase
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "69"
        artist = "Kamila Szutenberg"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/450ed99e-7fb6-45d3-b043-27ff58fe8dbb.jpg?1783917263"
    }
}
