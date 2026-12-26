package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BlazingSalvo = card("Blazing Salvo") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Blazing Salvo deals 3 damage to target creature unless that creature's controller has Blazing " +
        "Salvo deal 5 damage to them."

    spell {
        val t = target(TargetFilter.Creature)
        val controller = EffectTarget.TargetController
        effect = Effects.May(
            Effects.DealDamage(5, controller),
            otherwise = Effects.DealDamage(3, t),
            decisionMaker = controller,
            prompt = "Take 5 damage instead of having Blazing Salvo deal 3 damage to the creature?"
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "178"
        artist = "rk post"
        flavorText = "Barbarians equate courage with the ability to endure pain."
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7d192ef-a174-4df5-b67f-22918c32cf71.jpg?1783945233"
    }
}
