package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Halimar Excavator
 * {1}{U}
 * Creature — Human Wizard Ally
 * 1/3
 * Whenever this creature or another Ally you control enters, target player mills X cards,
 * where X is the number of Allies you control.
 *
 * X is counted on resolution (Hagra Diabolist's shape), so every Ally on the battlefield then —
 * this creature included — adds to it.
 */
val HalimarExcavator = card("Halimar Excavator") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard Ally"
    power = 1
    toughness = 3
    oracleText = "Whenever this creature or another Ally you control enters, target player mills X cards, " +
        "where X is the number of Allies you control."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Ally").youControl()).enters()
        val player = target(Targets.Player)
        effect = Patterns.Library.mill(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Ally")).count(),
            player,
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "29"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d147dce7-b2dd-426a-9ff7-843d50bb8b01.jpg?1783942063"
    }
}
