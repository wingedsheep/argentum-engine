package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WordOfUndoing = card("Word of Undoing") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Return target creature and all white Auras you own attached to it to their owners' hands."

    spell {
        val creature = target(TargetFilter.Creature)
        val host = GameObjectFilter.Any.withStatePredicate(StatePredicate.IsEntity(creature))
        val auras = GameObjectFilter.Enchantment.withSubtype("Aura").withColor(Color.WHITE).ownedByYou().attachedTo(host)
        effect = Effects.ForEachInGroup(
            GroupFilter(host or auras),
            Effects.ReturnToHand(EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "108"
        artist = "Christopher Rush"
        flavorText = "\"It was in Urza's journals that I finally found the secret at the core of the summonings.\"\n—Journal, author unknown"
        imageUri = "https://cards.scryfall.io/normal/front/2/2/22b04476-5a5d-4843-a948-82db209c4218.jpg?1783947507"
    }
}
