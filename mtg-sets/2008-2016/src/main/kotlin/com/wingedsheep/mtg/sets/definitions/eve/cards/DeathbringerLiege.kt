package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Deathbringer Liege
 * {2}{W/B}{W/B}{W/B}
 * Creature — Horror
 * 3/4
 * Other white creatures you control get +1/+1.
 * Other black creatures you control get +1/+1.
 * Whenever you cast a white spell, you may tap target creature.
 * Whenever you cast a black spell, you may destroy target creature if it's tapped.
 *
 * The black trigger targets any creature; whether it's tapped is checked on resolution
 * ([Conditions.TargetIsTapped]), and only then is the "may" offered — an untapped target does nothing.
 */
val DeathbringerLiege = card("Deathbringer Liege") {
    manaCost = "{2}{W/B}{W/B}{W/B}"
    colorIdentity = "WB"
    typeLine = "Creature — Horror"
    power = 3
    toughness = 4
    oracleText = "Other white creatures you control get +1/+1.\n" +
        "Other black creatures you control get +1/+1.\n" +
        "Whenever you cast a white spell, you may tap target creature.\n" +
        "Whenever you cast a black spell, you may destroy target creature if it's tapped."

    // Other white creatures you control get +1/+1.
    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(
                GameObjectFilter.Creature.withColor(Color.WHITE).youControl(),
                excludeSelf = true
            )
        )
    }

    // Other black creatures you control get +1/+1.
    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(
                GameObjectFilter.Creature.withColor(Color.BLACK).youControl(),
                excludeSelf = true
            )
        )
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.WHITE))
        optional = true
        val creature = target(TargetFilter.Creature)
        effect = Effects.Tap(creature)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.BLACK))
        val creature = target(TargetFilter.Creature)
        effect = Effects.If(
            condition = Conditions.TargetIsTapped(0),
            then = Effects.May(Effects.Destroy(creature)),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "85"
        artist = "Drew Tucker"
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6c8157e1-72ae-47ea-84ce-fb0b154215aa.jpg?1783942676"
        ruling("2010-06-15", "The last ability can target any creature, not just a tapped creature (it doesn't say \"target tapped creature\"). When the ability resolves, check whether the creature is tapped or not. If it's tapped, you may destroy it. If it's not tapped, the ability does nothing.")
        ruling("2008-08-01", "The abilities are separate and cumulative. If another creature you control is both of the listed colors, it will get a total of +2/+2.")
        ruling("2008-08-01", "If you cast a spell that's both white and black, the last two abilities will both trigger. You may use them together to destroy any creature. To do so, put the \"destroy\" ability on the stack first, then put the \"tap\" ability on the stack, with each one targeting the same creature. When the abilities resolve, they'll tap the creature, then destroy it.")
    }
}
