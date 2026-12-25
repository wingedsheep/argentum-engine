package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VenserVisionaryTraveler = card("Venser, Visionary Traveler") {
    manaCost = "{3}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Planeswalker — Venser"
    oracleText = "Each nontoken creature you control that wasn't cast from your hand enters with two additional " +
        "+1/+1 counters on it.\n" +
        "+1: Exile up to one other target permanent you control. At the beginning of the next end step, " +
        "return that card to the battlefield under its owner's control.\n" +
        "−2: For each opponent, return up to one target nonland permanent that player controls to its " +
        "owner's hand.\n" +
        "Venser, Visionary Traveler can be your commander."

    startingLoyalty = 4

    replacementEffect(
        EntersWithCounters(
            count = 2,
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Creature.nontoken().youControl(),
                to = Zone.BATTLEFIELD
            ),
            condition = Conditions.Not(Conditions.WasCastFromZone(Zone.HAND))
        )
    )

    loyaltyAbility(1) {
        val t = target(TargetFilter(GameObjectFilter.Permanent.youControl(), excludeSelf = true), optional = true)
        effect = Patterns.Exile.exileUntilEndStep(t)
    }

    loyaltyAbility(-2) {
        targets(TargetFilter(GameObjectFilter.NonlandPermanent.opponentControls()), optional = true,
            dynamicMaxCount = DynamicAmounts.playerCount(Player.EachOpponent), differentControllers = true)
        effect = Effects.ForEachTarget(Effects.ReturnToHand(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Cristi Balanescu"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24c9aafe-95d0-47c1-996e-21befbcaa578.jpg?1792741818"
    }
}
