package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

/**
 * Spellwild Ouphe — Future Sight #151
 * {1}{G} · Creature — Ouphe · 1/3
 *
 * Spells that target this creature cost {2} less to cast.
 *
 * Accursed Witch's discount for every caster: a source-relative
 * [CostReductionSource.FixedIfAnyTargetMatches] over [SpellCostTarget.AnyCaster].
 */
val SpellwildOuphe = card("Spellwild Ouphe") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ouphe"
    power = 1
    toughness = 3
    oracleText = "Spells that target this creature cost {2} less to cast."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.AnyCaster(GameObjectFilter.Any),
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.FixedIfAnyTargetMatches(2, GameObjectFilter.Any.sourceItself())
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "151"
        artist = "Scott Altmann"
        flavorText = "\"You'd think that their big glowing eyes would be almost hypnotic to look at. In fact, it's the other way around—they are entranced by nearly everything they see.\"\n—Balecki, Spellwild druid"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/231eb017-2945-4915-8032-c09894e88d49.jpg?1783943094"
    }
}
