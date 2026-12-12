package com.wingedsheep.mtg.sets.definitions.eoc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Planetary Annihilation — Edge of Eternities Commander #12 (canonical printing)
 * {3}{R}{R} · Sorcery
 *
 * Each player chooses six lands they control, then sacrifices the rest. Planetary Annihilation
 * deals 6 damage to each creature.
 */
val PlanetaryAnnihilation = card("Planetary Annihilation") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each player chooses six lands they control, then sacrifices the rest. " +
        "Planetary Annihilation deals 6 damage to each creature."

    spell {
        effect = Effects.Pipeline {
            eachPlayerKeepsAndSacrificesRest(6, GameObjectFilter.Land)
        } then Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature),
            Effects.DealDamage(6, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Cristi Balanescu"
        flavorText = "\"The better you understand how a planet is made, the better you understand how one is unmade.\"\n" +
            "—Ulix, Eumidian terrademolitionist"
        imageUri = "https://cards.scryfall.io/normal/front/8/6/8695796f-b6ed-46db-b1b8-07ed0cc5a5e5.jpg?1783906064"
    }
}
