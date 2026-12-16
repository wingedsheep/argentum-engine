package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostGating
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

/**
 * Centaur Omenreader — Future Sight #143
 * {3}{G} · Snow Creature — Centaur Shaman · 3/3
 *
 * As long as this creature is tapped, creature spells you cast cost {2} less to cast.
 *
 * A battlefield-sourced [ModifySpellCost] over its controller's creature spells, gated by
 * [CostGating.OnlyIf] on [Conditions.SourceIsTapped] — the cost calculator evaluates the gate
 * with the Omenreader as the condition's source, so the discount exists only while it is tapped.
 */
val CentaurOmenreader = card("Centaur Omenreader") {
    manaCost = "{3}{G}"
    typeLine = "Snow Creature — Centaur Shaman"
    power = 3
    toughness = 3
    oracleText = "As long as this creature is tapped, creature spells you cast cost {2} less to cast."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Creature),
            modification = CostModification.ReduceGenericBy(CostReductionSource.Fixed(2)),
            gating = CostGating.OnlyIf(Conditions.SourceIsTapped),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "143"
        artist = "Justin Sweet"
        flavorText = "The wisdom of the omenreaders is legendary. Creatures travel for miles " +
            "through icy peril to seek their counsel."
        imageUri = "https://cards.scryfall.io/normal/front/5/8/5807814f-7b18-431a-8031-898ff70ad69f.jpg?1783943096"
    }
}
