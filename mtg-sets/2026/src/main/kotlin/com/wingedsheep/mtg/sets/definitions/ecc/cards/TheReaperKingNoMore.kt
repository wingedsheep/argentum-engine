package com.wingedsheep.mtg.sets.definitions.ecc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheReaperKingNoMore = card("The Reaper, King No More") {
    manaCost = "{2/B}{2/R}{2/G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Artifact Creature — Scarecrow"
    power = 3
    toughness = 3
    oracleText = "When The Reaper enters, put a -1/-1 counter on each of up to two target creatures.\n" +
        "Whenever a creature an opponent controls with a -1/-1 counter on it dies, you may put that card " +
        "onto the battlefield under your control. Do this only once each turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(TargetFilter.Creature, count = 2, minCount = 0)
        effect = Effects.ForEachTarget(Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.ContextTarget(0)))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.opponentControls().withCounter(CounterType.MINUS_ONE_MINUS_ONE)).dies()
        effectOncePerTurn = true
        effect = Effects.May(Effects.Move(
            EffectTarget.TriggeringEntity, Zone.BATTLEFIELD,
            controllerOverride = EffectTarget.Controller, fromZone = Zone.GRAVEYARD
        ))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Zack Stella"
        flavorText = "Harrowed but still harrowing."
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d2119f3f-27d2-4d43-a5ef-35c1b73d182a.jpg?1783904605"
    }
}
