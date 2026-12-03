package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Flesh Allergy
 * {2}{B}{B}
 * Sorcery
 * As an additional cost to cast this spell, sacrifice a creature.
 * Destroy target creature. Its controller loses life equal to the number of creatures that died
 * this turn.
 *
 * "Creatures that died this turn" counts every player's creatures — the sacrificed one and the
 * destroyed target included — so the count is `creaturesDiedThisTurn(Player.Each)`, read after
 * the destroy has happened.
 */
val FleshAllergy = card("Flesh Allergy") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, sacrifice a creature.\n" +
        "Destroy target creature. Its controller loses life equal to the number of creatures that died this turn."

    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Creature))

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Destroy(t) then
            Effects.LoseLife(DynamicAmounts.creaturesDiedThisTurn(Player.Each), EffectTarget.TargetController)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "62"
        artist = "Vance Kovacs"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c729525-b954-42dd-9877-f4360d99b961.jpg?1783941732"
    }
}
