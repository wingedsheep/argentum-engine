package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val EchoingRuin = card("Echoing Ruin") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Destroy target artifact and all other artifacts with the same name as that artifact."

    spell {
        val t = target(TargetFilter.Artifact)
        // A nameless target is affected itself but shares no name.
        val affected = GameObjectFilter.Artifact.sharingNameWith(t) or
            GameObjectFilter.Artifact.withStatePredicate(StatePredicate.IsEntity(t))
        effect = Effects.DestroyAll(affected)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "59"
        artist = "Greg Staples"
        flavorText = "A single misstep unleashes an avalanche of ruin."
        imageUri = "https://cards.scryfall.io/normal/front/0/1/01f842c8-cd6c-4f4d-9aa8-417a92b37867.jpg?1783944440"
    }
}
