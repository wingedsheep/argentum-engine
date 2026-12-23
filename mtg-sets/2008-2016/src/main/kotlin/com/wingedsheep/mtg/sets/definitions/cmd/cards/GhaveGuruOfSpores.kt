package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GhaveGuruOfSpores = card("Ghave, Guru of Spores") {
    manaCost = "{2}{W}{B}{G}"
    colorIdentity = "WBG"
    typeLine = "Legendary Creature — Fungus Shaman"
    power = 0
    toughness = 0
    oracleText = "Ghave enters with five +1/+1 counters on it.\n" +
        "{1}, Remove a +1/+1 counter from a creature you control: Create a 1/1 green Saproling creature " +
        "token.\n" +
        "{1}, Sacrifice a creature: Put a +1/+1 counter on target creature."

    replacementEffect(EntersWithCounters(count = 5, selfOnly = true))

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}"),
            Costs.RemovePlusOnePlusOneCounters(GameObjectFilter.Creature.youControl(), 1)
        )
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Saproling"),
            imageUri = "https://cards.scryfall.io/normal/front/6/9/698d48fa-d6c1-44b9-8aa2-bb03e0e53788.jpg?1783943085"
        )
        description = "{1}, Remove a +1/+1 counter from a creature you control: Create a 1/1 green Saproling creature token."
    }
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Sacrifice(GameObjectFilter.Creature))
        val creature = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature)
        description = "{1}, Sacrifice a creature: Put a +1/+1 counter on target creature."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "200"
        artist = "James Paick"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91194df8-4066-4235-a829-2b688ba4afcb.jpg?1783941179"
    }
}
