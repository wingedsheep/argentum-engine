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
 * Summit Apes
 * {3}{G}
 * Creature — Ape
 * 5/2
 * As long as you control a Mountain, this creature has menace.
 *
 * A [ConditionalStaticAbility] menace grant on self, gated on an [Exists] Mountain you control.
 */
val SummitApes = card("Summit Apes") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ape"
    power = 5
    toughness = 2
    oracleText = "As long as you control a Mountain, this creature has menace. " +
        "(It can't be blocked except by two or more creatures.)"

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.MENACE, Filters.Self),
            condition = Exists(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Land.withSubtype("Mountain")),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "114"
        artist = "Véronique Meignaud"
        flavorText = "\"If you climb Skyfang Peak, avoid the pass. Generations of apes made that trail, " +
            "and they don't tolerate trespassers.\"\n—Sachir, Akoum Expeditionary House"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/367e7821-44f1-4064-a9a3-d9852c7c235c.jpg"
    }
}
