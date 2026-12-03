package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Birthing Pod
 * {3}{G/P}
 * Artifact
 * ({G/P} can be paid with either {G} or 2 life.)
 * {1}{G/P}, {T}, Sacrifice a creature: Search your library for a creature card with mana value
 * equal to 1 plus the sacrificed creature's mana value, put that card onto the battlefield, then
 * shuffle. Activate only as a sorcery.
 *
 * The sacrificed creature's mana value is read from the cost-payment snapshot
 * ([EffectTarget.SacrificedAsCost], as in Prime Speaker Vannifar and Pyre of Heroes) and fed to
 * the exact-equality mana-value predicate.
 */
val BirthingPod = card("Birthing Pod") {
    manaCost = "{3}{G/P}"
    colorIdentity = "G"
    typeLine = "Artifact"
    oracleText = "({G/P} can be paid with either {G} or 2 life.)\n" +
        "{1}{G/P}, {T}, Sacrifice a creature: Search your library for a creature card with mana " +
        "value equal to 1 plus the sacrificed creature's mana value, put that card onto the " +
        "battlefield, then shuffle. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}{G/P}"),
            Costs.Tap,
            Costs.Sacrifice(GameObjectFilter.Creature)
        )
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Creature.manaValueEqualsDynamic(
                1 + DynamicAmounts.manaValueOf(EffectTarget.SacrificedAsCost(0))
            ),
            count = 1,
            destination = SearchDestination.BATTLEFIELD,
            shuffleAfter = true
        )
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "104"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b768efa2-e56b-4a7e-ace8-d673f10e0714.jpg?1783941303"
    }
}
