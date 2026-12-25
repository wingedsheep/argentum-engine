package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HawkeyesShot = card("Hawkeye's Shot") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "This spell costs {2} less to cast if it targets a tapped creature.\n" +
        "Exile target creature."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.FixedIfAnyTargetMatches(2, GameObjectFilter.Creature.tapped())
            )
        )
    }

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Exile(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "839"
        artist = "Aaron J. Riley"
        flavorText = "\"Keep 'em coming! I've got a full quiver and nowhere else to be!\""
        imageUri = "https://cards.scryfall.io/normal/front/8/4/8436c49c-52f2-4305-9ce3-ca0305e19ef6.jpg?1783902996"
    }
}
