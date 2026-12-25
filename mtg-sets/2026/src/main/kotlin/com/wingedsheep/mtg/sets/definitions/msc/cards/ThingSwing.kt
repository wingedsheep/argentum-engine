package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ThingSwing = card("Thing Swing") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "This spell costs {2} less to cast if it targets a Hero you control.\n" +
        "Target creature you control deals damage equal to twice its power to target creature an opponent " +
        "controls."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.FixedIfAnyTargetMatches(2, GameObjectFilter.Permanent.youControl().withSubtype("Hero"))
            )
        )
    }

    spell {
        val source = target(TargetFilter.CreatureYouControl)
        val victim = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.DealDamage(DynamicAmounts.powerOf(source) * 2, victim, damageSource = source)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "564"
        artist = "Alex Horley-Orlandelli"
        flavorText = "\"Nobody's catchin' me without a fight!\""
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6db37ee7-4669-4eac-8365-5b20c021691d.jpg?1783903095"
    }
}
