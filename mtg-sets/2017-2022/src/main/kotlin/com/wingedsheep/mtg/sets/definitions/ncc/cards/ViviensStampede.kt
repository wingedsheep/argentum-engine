package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerStepScope
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ViviensStampede = card("Vivien's Stampede") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Each creature you control gains vigilance, trample, and melee until end of turn. (Whenever a " +
        "creature with melee attacks, it gets +1/+1 until end of turn for each opponent you attacked this " +
        "combat.)\n" +
        "At the beginning of the next main phase this turn, draw a card for each player who was dealt " +
        "combat damage this turn."

    val melee = TriggeredAbility.create(
        trigger = Triggers.self.attacks(),
        effect = Effects.ModifyStats(
            DynamicAmounts.opponentsAttackedThisCombat(), DynamicAmounts.opponentsAttackedThisCombat(), EffectTarget.Self
        )
    )

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesYouControl,
            Effects.GrantKeyword(Keyword.VIGILANCE, EffectTarget.IterationEntity) then
                Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.IterationEntity) then
                Effects.GrantTriggeredAbility(melee, EffectTarget.IterationEntity)
        ) then Effects.CreateDelayedTrigger(
            effect = Effects.DrawCards(DynamicAmounts.playersDealtCombatDamageThisTurn()),
            step = Step.POSTCOMBAT_MAIN,
            stepScope = DelayedTriggerStepScope.ANY_MAIN_PHASE,
            fireOnce = true,
            timing = DelayedTriggerTiming.THIS_TURN_ONLY
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "Olena Richards"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de108ae1-7201-4849-9f68-92edff66649c.jpg?1783923352"
    }
}
