package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val InspiredFire = card("Inspired Fire") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "This spell costs {1} less to cast for each card you've drawn this turn.\n" +
        "Inspired Fire deals 4 damage to target creature."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(DynamicAmounts.cardsDrawnThisTurn(Player.You)))
        )
    }

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(4, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "690"
        artist = "Ivan Shavrin"
        flavorText = "\"You're about to learn something about The Human Torch . . . I'm just too hot to handle!\""
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cca79004-b73b-4d71-8692-5187f46cf7cf.jpg?1783903050"
    }
}
