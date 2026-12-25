package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShriekwoodDevourer = card("Shriekwood Devourer") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk"
    power = 7
    toughness = 5
    oracleText = "Trample\n" +
        "Whenever you attack with one or more creatures, untap up to X lands, where X is the greatest " +
        "power among those creatures."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Effects.Pipeline {
            // "Those creatures" are the declared attackers, not whatever is attacking by now.
            val attackers = filter(CollectionSlot.TriggerCaptured, GameObjectFilter.Any.currentlyIn(Zone.BATTLEFIELD))
            val strongest = filter(attackers, CollectionFilter.GreatestPower)
            val greatest = DynamicAmounts.powerOf(strongest.asTarget(0))
            val chosen = chooseUpTo(
                DynamicAmounts.nonNegative(greatest), gather(GameObjectFilter.Land),
                prompt = "Choose lands to untap", useTargetingUI = true
            )
            run(Effects.ForEachInCollection(chosen, Effects.Untap(EffectTarget.IterationEntity)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "David Astruga"
        flavorText = "With every soul it consumes, its roots stretch farther and reach for more victims."
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd73c214-f6b6-49e9-b6e8-af6b1f1fb0f0.jpg?1783909653"
        ruling("2024-09-20", "Creatures that enter attacking were never declared as attackers, so Shriekwood Devourer's last ability won't take them into account.")
        ruling("2024-09-20", "The value of X is calculated only once, as Shriekwood Devourer's last ability resolves. This means that the value of X may be different than you had hoped when attackers were declared if attacking creatures have left the battlefield or their power has changed.")
    }
}
