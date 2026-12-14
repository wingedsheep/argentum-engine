package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Pallid Mycoderm
 * {3}{W}
 * Creature — Fungus
 * 2/4
 * At the beginning of your upkeep, put a spore counter on this creature.
 * Remove three spore counters from this creature: Create a 1/1 green Saproling creature token.
 * Sacrifice a Saproling: Each creature you control that's a Fungus or a Saproling gets +1/+1 until
 * end of turn.
 *
 * The pump is one group with an either-subtype filter, so a creature that's both gets +1/+1 once.
 */
val PallidMycoderm = card("Pallid Mycoderm") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Fungus"
    power = 2
    toughness = 4
    oracleText = "At the beginning of your upkeep, put a spore counter on this creature.\n" +
        "Remove three spore counters from this creature: Create a 1/1 green Saproling creature token.\n" +
        "Sacrifice a Saproling: Each creature you control that's a Fungus or a Saproling gets +1/+1 until end of turn."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.SPORE, 1, EffectTarget.Self)
        description = "At the beginning of your upkeep, put a spore counter on this creature."
    }

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.SPORE, 3)
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Saproling")
        )
        description = "Remove three spore counters from this creature: Create a 1/1 green Saproling creature token."
    }

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Permanent.withSubtype(Subtype.SAPROLING))
        effect = Patterns.Group.modifyStatsForAll(
            power = 1,
            toughness = 1,
            filter = GroupFilter(
                GameObjectFilter.Creature
                    .withAnyOfSubtypes(listOf(Subtype.FUNGUS, Subtype.SAPROLING))
                    .youControl()
            )
        )
        description = "Sacrifice a Saproling: Each creature you control that's a Fungus or a Saproling " +
            "gets +1/+1 until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "10"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a11b639-a5a3-424d-80c6-42d7252472a1.jpg"
        ruling(
            "2021-03-19",
            "A creature that's both a Fungus and a Saproling gets just +1/+1 from Pallid Mycoderm's last ability."
        )
    }
}
