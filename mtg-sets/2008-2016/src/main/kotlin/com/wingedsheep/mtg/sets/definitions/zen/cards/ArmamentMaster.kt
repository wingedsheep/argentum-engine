package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Armament Master — Zendikar #1
 * {W}{W} · Creature — Kor Soldier · 2/2
 *
 * Other Kor creatures you control get +2/+2 for each Equipment attached to this creature.
 *
 * A Kor lord ([GroupFilter] with `excludeSelf`) whose bonus is the Loxodon Punisher count,
 * `equipmentAttachedToSelf() * 2`, recomputed continuously as Equipment moves on and off.
 */
val ArmamentMaster = card("Armament Master") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Soldier"
    power = 2
    toughness = 2
    oracleText = "Other Kor creatures you control get +2/+2 for each Equipment attached to this creature."

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype("Kor").youControl(), excludeSelf = true),
            powerBonus = DynamicAmounts.equipmentAttachedToSelf() * 2,
            toughnessBonus = DynamicAmounts.equipmentAttachedToSelf() * 2
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1"
        artist = "Steven Belledin"
        flavorText = "\"We prepare for the known with daggers, rations, rope, and pitons. But we also prepare " +
            "for the unknown with billycat tails, pikku roots, hedron chips . . .\""
        imageUri = "https://cards.scryfall.io/normal/front/9/7/975f7752-e981-4046-ae9b-90b20db6b23a.jpg?1783942176"
    }
}
