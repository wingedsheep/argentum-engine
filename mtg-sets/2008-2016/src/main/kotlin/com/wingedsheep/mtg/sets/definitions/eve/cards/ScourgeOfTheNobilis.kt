package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Scourge of the Nobilis (EVE #146)
 * {2}{R/W}
 * Enchantment — Aura
 * Enchant creature
 * As long as enchanted creature is red, it gets +1/+1 and has "{R/W}: This creature gets +1/+0 until end of turn."
 * As long as enchanted creature is white, it gets +1/+1 and has lifelink.
 *
 * Each colour clause is a set of conditional statics on [Conditions.EnchantedPermanentMatches]
 * (read in projected state). The red clause's granted ability is a [GrantActivatedAbility]
 * (default filter: the enchanted creature) behind the same gate — the activated-ability
 * enumerator unwraps the condition and drops the grant while the creature isn't red.
 */
val ScourgeOfTheNobilis = card("Scourge of the Nobilis") {
    manaCost = "{2}{R/W}"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "As long as enchanted creature is red, it gets +1/+1 and has \"{R/W}: This creature gets +1/+0 until end of turn.\"\n" +
        "As long as enchanted creature is white, it gets +1/+1 and has lifelink. " +
        "(Damage dealt by the creature also causes its controller to gain that much life.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    val isRed = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.RED))
    val isWhite = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.WHITE))

    staticAbility {
        ability = ModifyStats(1, 1)
        condition = isRed
    }

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Mana("{R/W}")
                effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
            }
        )
        condition = isRed
    }

    staticAbility {
        ability = ModifyStats(1, 1)
        condition = isWhite
    }

    staticAbility {
        ability = GrantKeyword(Keyword.LIFELINK)
        condition = isWhite
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "146"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6adccc97-3774-4c57-aa78-dcb9fbbe9324.jpg?1783942662"

        ruling("2008-08-01", "If the enchanted creature is both of the listed colors, it will get both bonuses.")
    }
}
