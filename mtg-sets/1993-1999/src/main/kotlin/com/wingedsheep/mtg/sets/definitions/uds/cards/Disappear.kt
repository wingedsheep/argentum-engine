package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Disappear = card("Disappear") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "{U}: Return enchanted creature and this Aura to their owners' hands."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    activatedAbility {
        cost = Costs.Mana("{U}")
        effect = Effects.Pipeline {
            // Names nothing once the creature has left, even if its card is back as a new object.
            val host = gather(CardSource.Entity(EffectTarget.EnchantedCreature))
            val both = gather(
                GameObjectFilter.Any.sourceItself() or
                    GameObjectFilter.Any.withStatePredicate(StatePredicate.IsEntity(host.asTarget))
            )
            toHand(both)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "30"
        artist = "Edward P. Beard, Jr."
        flavorText = "If at first you don't succeed, run away and hide."
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bdf280f4-74a1-4e6f-aec6-1852f04204e4.jpg?1783946080"
    }
}
