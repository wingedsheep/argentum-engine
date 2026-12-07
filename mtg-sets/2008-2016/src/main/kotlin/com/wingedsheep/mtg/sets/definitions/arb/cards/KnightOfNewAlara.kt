package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

/**
 * Knight of New Alara
 * {2}{G}{W}
 * Creature — Human Knight
 * 2/2
 * Each other multicolored creature you control gets +1/+1 for each of its colors.
 *
 * `GrantDynamicStats` evaluates its amount once per affected creature, bound as
 * [EffectTarget.AffectedEntity], so each creature counts its *own* colors — read from projected
 * state, so a layer-5 color change (Mycosynth Lattice) is honored.
 */
val KnightOfNewAlara = card("Knight of New Alara") {
    manaCost = "{2}{G}{W}"
    colorIdentity = "GW"
    typeLine = "Creature — Human Knight"
    power = 2
    toughness = 2
    oracleText = "Each other multicolored creature you control gets +1/+1 for each of its colors."

    staticAbility {
        val colors = DynamicAmounts.propertyOf(EffectTarget.AffectedEntity, EntityNumericProperty.ColorCount)
        ability = GrantDynamicStats(
            filter = GroupFilter((GameObjectFilter.Creature and GameObjectFilter.Multicolored).youControl()).other(),
            powerBonus = colors,
            toughnessBonus = colors,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "70"
        artist = "Chris Rahn"
        flavorText = "\"I embrace all of Alara, Grixis as much as Bant. Let my former home call me traitor. " +
            "I do this not for accolades, but because it is right.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d3fc235-d0d7-41f8-b35a-6e08761f7fa4.jpg?1783942427"
        ruling(
            "2009-05-01",
            "For example, a white creature gets no bonus. A white and blue creature gets +2/+2. A white, blue, " +
                "and black creature gets +3/+3, and so on."
        )
    }
}
