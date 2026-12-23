package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CinderCloud = card("Cinder Cloud") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Destroy target creature. If a white creature dies this way, Cinder Cloud deals damage to that " +
        "creature's controller equal to the creature's power."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val power = storeNumber(DynamicAmounts.powerOf(creature))
            val chosen = gather(CardSource.ChosenTargets)
            val white = filter(chosen, GameObjectFilter.Creature.withColor(Color.WHITE))
            val controllers = captureControllers(white)
            val destroyed = moveTracked(chosen, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy)
            val died = filter(destroyed, GameObjectFilter.Any.currentlyIn(Zone.GRAVEYARD))
            forEachCaptured(died, original = white, controllers = controllers) {
                run(Effects.DealDamage(power.amount, EffectTarget.Controller))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "165"
        artist = "Jock"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f044c470-50ce-4a6c-b8ab-665357c3c11e.jpg?1783947081"
    }
}
