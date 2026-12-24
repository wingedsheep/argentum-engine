package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostGating
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val AvatarOfWoe = card("Avatar of Woe") {
    manaCost = "{6}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Avatar"
    power = 6
    toughness = 5
    oracleText = "If there are ten or more creature cards total in all graveyards, this spell costs {6} less to cast.\n" +
        "Fear (This creature can't be blocked except by artifact creatures and/or black creatures.)\n" +
        "{T}: Destroy target creature. It can't be regenerated."

    keywords(Keyword.FEAR)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGeneric(6),
            gating = CostGating.OnlyIf(Conditions.CompareAmounts(
                DynamicAmounts.count(Player.Each, Zone.GRAVEYARD, GameObjectFilter.Creature), ComparisonOperator.GTE, 10
            ))
        )
    }

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature)
        effect = Effects.Destroy(t, noRegenerate = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0f695405-7238-48fb-9ea2-1b1613a0afda.jpg?1783945786"
        ruling("2004-10-04", "The mana value of this card is still 8, even if you only pay {B}{B} to cast it.")
    }
}
