package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Snowblind = card("Snowblind") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets -X/-Y. If that creature is attacking, X is the number of snow lands " +
        "defending player controls. Otherwise, X is the number of snow lands its controller controls. Y is " +
        "equal to X or to enchanted creature's toughness minus 1, whichever is smaller."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        val snowLands = GameObjectFilter.Land.snow()
        val controller = Player.ControllerOfAffectedEntity
        val x = DynamicAmounts.conditional(
            Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.attacking()),
            DynamicAmounts.battlefield(Player.DefendingPlayer, snowLands).count(),
            DynamicAmounts.battlefield(controller, snowLands).count()
        )
        val y = DynamicAmounts.nonNegative(
            DynamicAmounts.min(x, DynamicAmounts.toughnessOf(EffectTarget.AffectedEntity) - 1)
        )
        ability = GrantDynamicStats(GroupFilter.attachedCreature(), -x, -y)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "264"
        artist = "Douglas Shuler"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f62c376-487a-42bc-bd85-ab8b0480f7dc.jpg?1783947471"
    }
}
