package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanBlockAdditionalForCreatureGroup
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Kemba's Legion — Mirrodin Besieged #9
 * {5}{W}{W} · Creature — Cat Soldier · 4/6
 *
 * Vigilance
 * This creature can block an additional creature each combat for each Equipment attached to
 * this creature.
 *
 * The extra blocks are a [CanBlockAdditionalForCreatureGroup] whose `dynamicCount` is the
 * Equipment-attached count, re-read on every projection — so they track Equipment being
 * attached or falling off rather than freezing at cast time.
 */
val KembasLegion = card("Kemba's Legion") {
    manaCost = "{5}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Cat Soldier"
    power = 4
    toughness = 6
    oracleText = "Vigilance\nThis creature can block an additional creature each combat for each " +
        "Equipment attached to this creature."

    keywords(Keyword.VIGILANCE)

    staticAbility {
        ability = CanBlockAdditionalForCreatureGroup(
            filter = GroupFilter.source(),
            dynamicCount = DynamicAmounts.equipmentAttachedToSelf()
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "9"
        artist = "Anthony Francisco"
        flavorText = "The squabble over succession was quickly replaced by the struggle to survive."
        imageUri = "https://cards.scryfall.io/normal/front/3/0/30731756-81a8-480b-938f-48c1d0cb95d7.jpg?1783941392"
    }
}
