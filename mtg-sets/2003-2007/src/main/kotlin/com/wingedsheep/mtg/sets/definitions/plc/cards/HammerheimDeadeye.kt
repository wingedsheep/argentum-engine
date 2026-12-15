package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Hammerheim Deadeye
 * {3}{R}
 * Creature — Giant Warrior
 * 3/3
 * Echo {5}{R}
 * When this creature enters, destroy target creature with flying.
 */
val HammerheimDeadeye = card("Hammerheim Deadeye") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Giant Warrior"
    power = 3
    toughness = 3
    oracleText = "Echo {5}{R} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "When this creature enters, destroy target creature with flying."

    echo(ManaCost.parse("{5}{R}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "101"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/791cb45a-66f0-4609-8da8-56112e31cef0.jpg?1783943147"
    }
}
