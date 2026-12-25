package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GrimHireling = card("Grim Hireling") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Tiefling Rogue"
    power = 3
    toughness = 2
    oracleText = "Whenever one or more creatures you control deal combat damage to a player, create two Treasure " +
        "tokens.\n" +
        "{B}, Sacrifice X Treasures: Target creature gets -X/-X until end of turn. Activate only as a " +
        "sorcery."

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature).dealCombatDamageToAPlayer()
        effect = Effects.CreateTreasure(2)
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{B}"),
            Costs.SacrificePermanents(GameObjectFilter.Artifact.withSubtype("Treasure"), minCount = 0)
        )
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-DynamicAmounts.xValue(), -DynamicAmounts.xValue(), t)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Tomas Duchek"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/08c6872d-4cb5-4a59-b1dd-38c107906660.jpg?1783926250"
    }
}
