package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val NorthPoleResearchBase = card("North Pole Research Base") {
    colorIdentity = ""
    typeLine = "Plane — Earth"
    oracleText = "At the beginning of your upkeep, target opponent draws a card and creates a Treasure token.\nWhenever chaos ensues, create a 2/2 white Alien creature token. When you do, tap target nontoken creature an opponent controls. Put a stun counter on it. (If a permanent with a stun counter would become untapped, remove one from it instead.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val opponent = target(Targets.Opponent)
        effect = Effects.DrawCards(1, opponent) then Effects.CreateTreasure(controller = opponent)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.ReflexiveTrigger(
            action = Effects.CreateToken(2, 2, setOf(Color.WHITE), setOf("Alien")),
            optional = false,
        ) {
            val creature = target(TargetFilter(GameObjectFilter.Creature.nontoken().opponentControls()))
            effect = Effects.Tap(creature) then Effects.AddCounters(CounterType.STUN, 1, creature)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "593"
        artist = "Jeremy Paillotin"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/6489955c-1571-41dd-9419-5c071a8b3e30.jpg?1783914452"
    }
}
