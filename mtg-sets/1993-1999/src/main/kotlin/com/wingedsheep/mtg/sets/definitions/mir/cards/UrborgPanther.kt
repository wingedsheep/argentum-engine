package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val UrborgPanther = card("Urborg Panther") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Nightstalker Cat"
    power = 2
    toughness = 2
    oracleText = "{B}, Sacrifice this creature: Destroy target creature blocking it.\n" +
        "Sacrifice a creature named Feral Shadow, a creature named Breathstealer, and this creature: " +
        "Search your library for a card named Spirit of the Night, put that card onto the battlefield, " +
        "then shuffle."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.SacrificeSelf)
        val t = target(TargetFilter(GameObjectFilter.Creature.blockingSource()))
        effect = Effects.Destroy(t)
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Sacrifice(GameObjectFilter.Creature.named("Feral Shadow")),
            Costs.Sacrifice(GameObjectFilter.Creature.named("Breathstealer")),
            Costs.SacrificeSelf
        )
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.named("Spirit of the Night"),
            destination = SearchDestination.BATTLEFIELD
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "150"
        artist = "Cliff Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/e/d/edc9ff0f-adec-4d39-b281-98c5862f506b.jpg?1783947088"
    }
}
