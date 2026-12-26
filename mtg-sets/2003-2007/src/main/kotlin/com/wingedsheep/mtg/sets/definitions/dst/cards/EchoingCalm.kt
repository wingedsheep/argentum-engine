package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val EchoingCalm = card("Echoing Calm") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Destroy target enchantment and all other enchantments with the same name as that enchantment."

    spell {
        val t = target(TargetFilter.Enchantment)
        effect = Effects.Pipeline {
            // The original target is included even if it has no name.
            val original = GameObjectFilter.Enchantment.withStatePredicate(StatePredicate.IsEntity(t))
            destroy(gather(GameObjectFilter.Enchantment.sharingNameWith(t) or original))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "2"
        artist = "Greg Staples"
        flavorText = "A single light unleashes a hail of cleansing."
        imageUri = "https://cards.scryfall.io/normal/front/0/6/060e278c-dc34-4a94-9b15-6e9ffb2a1aee.jpg?1783944455"
    }
}
