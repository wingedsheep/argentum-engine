package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RimescaleDragon = card("Rimescale Dragon") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Snow Creature — Dragon"
    oracleText = "Flying\n" +
        "{2}{S}: Tap target creature and put an ice counter on it. ({S} can be paid with one mana from a snow source.)\n" +
        "Creatures with ice counters on them don't untap during their controllers' untap steps."
    power = 5
    toughness = 5

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{2}{S}")
        val creature = target(TargetFilter.Creature)
        effect = Effects.Tap(creature) then Effects.AddCounters(CounterType.ICE, 1, creature)
    }

    staticAbility {
        ability = GrantKeyword(
            AbilityFlag.DOESNT_UNTAP.name,
            GroupFilter(GameObjectFilter.Creature.withCounter(CounterType.ICE))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "95"
        artist = "Jeff Easley"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/113d0342-0ba2-46b0-bda5-6a9fe4dcad3e.jpg?1783943335"
        ruling(
            "2006-07-15",
            "Rimescale Dragon’s last ability affects all permanents with ice counters on them, whether or not it " +
                "put the ice counters on them."
        )
    }
}
