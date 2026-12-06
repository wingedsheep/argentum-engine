package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Sejiri Merfolk
 * {1}{U}
 * Creature — Merfolk Soldier
 * 2/1
 * As long as you control a Plains, this creature has first strike and lifelink.
 *
 * Two [ConditionalStaticAbility] keyword grants on self, each gated on an [Exists] Plains you control
 * (the Tek shape).
 */
val SejiriMerfolk = card("Sejiri Merfolk") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Soldier"
    power = 2
    toughness = 1
    oracleText = "As long as you control a Plains, this creature has first strike and lifelink. " +
        "(Damage dealt by a creature with lifelink also causes its controller to gain that much life.)"

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.FIRST_STRIKE, Filters.Self),
            condition = Exists(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Land.withSubtype("Plains")),
        )
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.LIFELINK, Filters.Self),
            condition = Exists(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Land.withSubtype("Plains")),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "36"
        artist = "Anthony Francisco"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6ae04d82-56f5-4c72-b1c1-40c7d9640b7c.jpg"
    }
}
