package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Gremlin Mine
 * {1}
 * Artifact
 * {1}, {T}, Sacrifice this artifact: It deals 4 damage to target artifact creature.
 * {1}, {T}, Sacrifice this artifact: Remove up to four charge counters from target noncreature artifact.
 *
 * "Up to four charge counters" is one counter kind with a player-chosen count, so it is Bioshift's
 * shape: choose a number on resolution, capped at four and at the charge counters the target
 * actually carries, then remove that many charge counters.
 */
val GremlinMine = card("Gremlin Mine") {
    manaCost = "{1}"
    typeLine = "Artifact"
    oracleText = "{1}, {T}, Sacrifice this artifact: It deals 4 damage to target artifact creature.\n" +
        "{1}, {T}, Sacrifice this artifact: Remove up to four charge counters from target noncreature artifact."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.SacrificeSelf)
        val t = target(TargetFilter(GameObjectFilter.ArtifactCreature))
        effect = Effects.DealDamage(4, t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.SacrificeSelf)
        val t = target(TargetFilter(GameObjectFilter.Artifact.notCreature()))
        effect = Effects.ChooseNumberThen(
            maxValue = DynamicAmounts.min(
                DynamicAmounts.fixed(4),
                DynamicAmounts.countersOn(t, CounterType.CHARGE)
            ),
            prompt = "Remove how many charge counters?",
            then = Effects.RemoveCounters(CounterType.CHARGE, DynamicAmounts.xValue(), t)
        )
        description = "{1}, {T}, Sacrifice this artifact: Remove up to four charge counters from target noncreature artifact."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "136"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/c/c/ccde7ebb-90de-4174-a1c5-75fc9384deaa.jpg?1783941296"
    }
}
