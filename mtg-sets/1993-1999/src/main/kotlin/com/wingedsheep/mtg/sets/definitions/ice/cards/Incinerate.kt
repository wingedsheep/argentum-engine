package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Incinerate — Ice Age #194 (canonical printing)
 * {1}{R} · Instant
 *
 * Incinerate deals 3 damage to any target. A creature dealt damage this way can't be
 * regenerated this turn.
 *
 * "Dealt damage this way" is what the damage actually reached — `storeDamagedAs` — so a creature
 * whose damage was wholly prevented can still regenerate. The marker lands during resolution,
 * before state-based actions destroy the creature, so lethal damage from Incinerate itself is
 * not regenerated either.
 */
val Incinerate = card("Incinerate") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Incinerate deals 3 damage to any target. A creature dealt damage this way can't be regenerated this turn."

    spell {
        val t = target(Targets.Any)
        effect = Effects.Pipeline {
            val damaged = runStoringCollection {
                Effects.DealDamage(3, t, storeDamagedAs = it)
            }
            val creatures = filter(damaged, GameObjectFilter.Creature)
            run(Effects.ForEachInCollection(creatures, Effects.CantBeRegenerated(EffectTarget.IterationEntity)))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "194"
        artist = "Mark Poole"
        flavorText = "\"Yes, I think 'toast' is an appropriate description.\"\n—Jaya Ballard, Task Mage"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c3f00af-010d-4485-b8b7-47400d99c496.jpg?1783947487"
        ruling("2007-07-15", "Regeneration abilities that would affect that creature can still be activated; they just won't do anything. The creature can't be regenerated for any reason, even if an effect other than Incinerate would deal lethal damage to it or otherwise destroy it.")
    }
}
