package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AstralConfrontation = card("Astral Confrontation") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "This spell costs {1} less to cast for each opponent you're attacking.\n" +
        "Exile target creature."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(DynamicAmounts.opponentsAttackedThisCombat()))
        )
    }

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Exile(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "6"
        artist = "Ben Hill"
        flavorText = "\"After voyaging all the way through the Astral Sea with my life hanging by a silver thread, fighting the mind flayer was the easy part.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/e/eefe66d8-1b35-49f1-9bc0-74c5861e5abf.jpg?1783922821"
    }
}
