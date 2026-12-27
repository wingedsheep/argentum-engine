package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LifeChangeCause
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.IncrementAbilityResolutionCountEffect
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SahirVisitorInDarkness = card("Sahir, Visitor in Darkness") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Wizard"
    power = 3
    toughness = 3
    oracleText = "Eminence — At the beginning of your upkeep, Sahir deals 1 damage to you. This ability triggers " +
        "only if Sahir is in the command zone or on the battlefield.\n" +
        "Whenever a source you control deals exactly 1 damage to you and whenever a spell or ability you " +
        "control causes you to lose exactly 1 life, put a +1/+1 counter on Sahir. If this is the second " +
        "time this ability has resolved this turn, draw a card."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        triggerZones = setOf(Zone.COMMAND, Zone.BATTLEFIELD)
        effect = Effects.DealDamage(1, EffectTarget.Controller)
    }

    // Damage and direct life loss share a single resolution count on Sahir.
    val grow = IncrementAbilityResolutionCountEffect then
        Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then
        Effects.If(Conditions.SourceAbilityResolvedNTimes(2), Effects.DrawCards(1))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.youControl()).dealsDamage(Recipient.You)
        triggerRestriction = Conditions.CompareAmounts(DynamicAmounts.triggerDamageAmount(), ComparisonOperator.EQ, 1)
        effect = grow
    }

    triggeredAbility {
        trigger = Triggers.you.losesLife(exactly = 1, cause = LifeChangeCause.OwnSpellOrAbility)
        effect = grow
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Kai Carpenter"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87e0781e-7e69-4914-8387-b34190187401.jpg?1792739862"
    }
}
