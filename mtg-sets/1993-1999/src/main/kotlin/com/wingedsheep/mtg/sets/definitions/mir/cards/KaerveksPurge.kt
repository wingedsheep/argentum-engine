package com.wingedsheep.mtg.sets.definitions.mir.cards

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

val KaerveksPurge = card("Kaervek's Purge") {
    manaCost = "{X}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Sorcery"
    oracleText = "Destroy target creature with mana value X. If that creature dies this way, Kaervek's Purge deals " +
        "damage equal to the creature's power to the creature's controller."

    spell {
        val creature = target(TargetFilter(GameObjectFilter.Creature.manaValueEqualsX()))
        effect = Effects.Pipeline {
            val victim = gather(CardSource.Entity(creature))
            val power = storeNumber(DynamicAmounts.powerOf(creature))
            val controllers = captureControllers(victim)
            val destroyed = moveTracked(victim, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy)
            val died = filter(destroyed, GameObjectFilter.Any.currentlyIn(Zone.GRAVEYARD))
            forEachCaptured(died, original = victim, controllers = controllers) {
                run(Effects.DealDamage(power.amount, EffectTarget.Controller))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "270"
        artist = "Richard Kane Ferguson"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a42ef95-92ec-40fe-ab30-a476f012a525.jpg?1783947052"
    }
}
