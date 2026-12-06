package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Terastodon
 * {6}{G}{G}
 * Creature — Elephant
 * 9/9
 *
 * When this creature enters, you may destroy up to three target noncreature permanents. For each
 * permanent put into a graveyard this way, its controller creates a 3/3 green Elephant creature token.
 *
 * Descent of the Dragons' pipeline behind the trigger's "you may" gate (`optional = true`):
 *   1. `gather(ChosenTargets)` — the targets still legal on resolution.
 *   2. `captureControllers` — snapshot each target's controller before it leaves the battlefield.
 *   3. `moveTracked(..., MoveType.Destroy)` then an in-graveyard `filter` — indestructible /
 *      regenerated targets drop out of the moved collection, and one a replacement effect sent
 *      somewhere other than the graveyard is filtered out, so neither gives an Elephant
 *      (2013-07-01 ruling). A destroyed token still sits in the graveyard here and counts.
 *   4. `forEachCaptured` — each player who lost permanents this way creates one Elephant per
 *      permanent of theirs put into a graveyard.
 */
val Terastodon = card("Terastodon") {
    manaCost = "{6}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elephant"
    oracleText = "When this creature enters, you may destroy up to three target noncreature permanents. " +
        "For each permanent put into a graveyard this way, its controller creates a 3/3 green Elephant creature token."
    power = 9
    toughness = 9

    triggeredAbility {
        trigger = Triggers.self.enters()
        optional = true
        targets(TargetFilter.NoncreaturePermanent, count = 3, minCount = 0)
        effect = Effects.Pipeline {
            val targets = gather(CardSource.ChosenTargets)
            val controllers = captureControllers(targets)
            val moved = moveTracked(targets, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy)
            val destroyed = filter(
                moved,
                GameObjectFilter.Any.withStatePredicate(StatePredicate.InZone(Zone.GRAVEYARD)),
            )
            forEachCaptured(destroyed, original = targets, controllers = controllers) { killCount ->
                run(
                    Effects.CreateToken(
                        count = killCount.amount,
                        power = 3,
                        toughness = 3,
                        colors = setOf(Color.GREEN),
                        creatureTypes = setOf("Elephant"),
                        controller = EffectTarget.Controller,
                        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c5a05d3-7824-4570-b32d-91fe2dced952.jpg?1783942070"
                    )
                )
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "115"
        artist = "Lars Grant-West"
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e66d2f62-8a4a-4e8d-93e1-5dc802684106.jpg?1783942042"
        ruling("2013-07-01", "If a targeted permanent has indestructible or regenerates, its controller won't get an Elephant token for it. Similarly, if the targeted permanent is destroyed but a replacement effect moves it to a different zone instead of its owner's graveyard, its controller won't get an Elephant token for it.")
        ruling("2010-03-01", "The targeted permanents may be controlled by different players.")
    }
}
