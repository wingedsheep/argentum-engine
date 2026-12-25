package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VillainousSyndication = card("Villainous Syndication") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Plan"
    oracleText = "Tap an untapped Villain you control: Mill a card. Put a plan counter on this enchantment. " +
        "Activate only as a sorcery. (To mill a card, put the top card of your library into your graveyard.)\n" +
        "When the fourth plan counter is put on this enchantment, sacrifice it. When you do, return target " +
        "creature card from your graveyard to the battlefield."

    activatedAbility {
        cost = Costs.TapPermanents(1, GameObjectFilter.Permanent.withSubtype("Villain"))
        effect = Patterns.Library.mill(1) then Effects.AddCounters(CounterType.PLAN, 1, EffectTarget.Self)
        timing = TimingRule.SorcerySpeed
    }

    triggeredAbility {
        trigger = Triggers.self.getsCounters(CounterType.PLAN, nth = 4)
        effect = Effects.ReflexiveTrigger(
            action = Effects.SacrificeTarget(EffectTarget.Self),
            optional = false,
        ) {
            val card = target(TargetFilter.CreatureInYourGraveyard)
            effect = Effects.PutOntoBattlefieldFromGraveyard(card)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "672"
        artist = "Wisnu Tan"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6fd33b2-a784-49c8-a0f5-7246f3afcef6.jpg?1783903056"
    }
}
