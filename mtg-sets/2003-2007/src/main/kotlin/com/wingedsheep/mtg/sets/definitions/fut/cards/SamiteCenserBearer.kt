package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Samite Censer-Bearer
 * {W}
 * Creature — Human Rebel Cleric
 * 1/1
 *
 * {W}, Sacrifice this creature: Prevent the next 1 damage that would be dealt to each creature you
 * control this turn.
 *
 * One shield per creature, fixed at resolution (the 2007-05-01 ruling): `ForEachInGroup` over the
 * creatures you control gives each its own 1-point `PreventNextDamage`, rather than a group-scoped
 * prevention that would re-evaluate the group whenever damage is dealt and share one pool. A creature
 * that arrives after the ability resolves gets no shield. Same shape as Wojek Apothecary.
 */
val SamiteCenserBearer = card("Samite Censer-Bearer") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Rebel Cleric"
    oracleText = "{W}, Sacrifice this creature: Prevent the next 1 damage that would be dealt to each " +
        "creature you control this turn."
    power = 1
    toughness = 1

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.SacrificeSelf)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl()),
            Effects.PreventNextDamage(1, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "15"
        artist = "William Simpson"
        flavorText = "Samite alchemists extracted aromatic traces of healing minerals from the residue " +
            "of the receding salt dunes."
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7de6aeea-0144-4148-b7a6-47b703f64af9.jpg?1783943127"
        ruling(
            "2007-05-01",
            "This ability sets up a separate 1-point damage prevention shield on each creature you " +
                "control at the time the ability resolves."
        )
    }
}
