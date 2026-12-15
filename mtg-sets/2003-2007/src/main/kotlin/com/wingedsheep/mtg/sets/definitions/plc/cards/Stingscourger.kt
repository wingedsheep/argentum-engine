package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Stingscourger
 * {1}{R}
 * Creature — Goblin Warrior
 * 2/2
 * Echo {3}{R}
 * When this creature enters, return target creature an opponent controls to its owner's hand.
 */
val Stingscourger = card("Stingscourger") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 2
    toughness = 2
    oracleText = "Echo {3}{R} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "When this creature enters, return target creature an opponent controls to its owner's hand."

    echo(ManaCost.parse("{3}{R}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.ReturnToHand(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "107"
        artist = "Wayne Reynolds"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b10d6b3-2cd9-4628-a079-6ac803b6f3c3.jpg?1783943146"
    }
}
