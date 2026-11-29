package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

private val controlsGriffin = Conditions.YouControl(GameObjectFilter.Creature.withSubtype("Griffin"))

/**
 * Griffin Rider
 * {1}{W}
 * Creature — Human Knight
 * 1 / 1
 *
 * As long as you control a Griffin creature, this creature gets +3/+3 and has flying.
 */
val GriffinRider = card("Griffin Rider") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    oracleText = "As long as you control a Griffin creature, this creature gets +3/+3 and has flying."
    power = 1
    toughness = 1

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(powerBonus = 3, toughnessBonus = 3, filter = GroupFilter.source()),
            condition = controlsGriffin,
        )
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.FLYING.name, GroupFilter.source()),
            condition = controlsGriffin,
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "20"
        artist = "Steve Prescott"
        flavorText = "After fighting alongside the griffin riders, older knights of Thune learned to admire a mount that could rip an enemy to shreds in seconds."
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f1a5517-e442-4fbc-b8c3-fea28e5e44d2.jpg"
    }
}
