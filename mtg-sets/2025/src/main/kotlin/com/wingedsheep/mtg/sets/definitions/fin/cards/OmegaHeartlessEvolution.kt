package com.wingedsheep.mtg.sets.definitions.fin.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution

/**
 * Omega, Heartless Evolution
 * {5}{G}{U}
 * Legendary Artifact Creature — Robot
 * 8/8
 *
 * Wave Cannon — When Omega enters, for each opponent, tap up to one target nonland permanent that
 * opponent controls. Put X stun counters on each of those permanents and you gain X life, where X
 * is the number of nonbasic lands you control.
 *
 * Modeling:
 *  - "Wave Cannon" is an ability word (flavor only). "For each opponent, … up to one target … that
 *    opponent controls" is one target declaration distributed over the opponents by projected
 *    controller ([OwnerDistribution.UP_TO_ONE] with `distributeByController`, Grasp of Fate's shape).
 *  - X = the number of nonbasic lands you control (`DynamicAmounts.count(You, BATTLEFIELD, NonbasicLand)`), read
 *    once at resolution. Each chosen permanent is tapped and gets X stun counters (`AddDynamicCounters`
 *    with `CounterType.STUN`, so it stays tapped through its controller's next untap).
 *    You gain X life once, however many permanents were chosen, so the life gain is its own step.
 *    With no target chosen the tap/counters steps simply no-op and you still gain X life.
 */
val OmegaHeartlessEvolution = card("Omega, Heartless Evolution") {
    manaCost = "{5}{G}{U}"
    colorIdentity = "GU"
    typeLine = "Legendary Artifact Creature — Robot"
    power = 8
    toughness = 8
    oracleText = "Wave Cannon — When Omega enters, for each opponent, tap up to one target nonland " +
        "permanent that opponent controls. Put X stun counters on each of those permanents and you " +
        "gain X life, where X is the number of nonbasic lands you control. (If a permanent with a " +
        "stun counter would become untapped, remove one from it instead.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(
            TargetFilter.NonlandPermanentOpponentControls,
            ownerDistribution = OwnerDistribution.UP_TO_ONE,
            distributeByController = true,
        )
        val nonbasicLands = DynamicAmounts.count(
            Player.You,
            Zone.BATTLEFIELD,
            GameObjectFilter.NonbasicLand
        )
        effect = Effects.ForEachTarget(
            Effects.Tap(EffectTarget.ContextTarget(0)),
            Effects.AddDynamicCounters(CounterType.STUN, nonbasicLands, EffectTarget.ContextTarget(0)),
        ) then
            Effects.GainLife(nonbasicLands)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "236"
        artist = "Josu Solano"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a8eb7e6-0c0b-42d0-aa90-2d3d29bc15aa.jpg?1782686412"
    }
}
