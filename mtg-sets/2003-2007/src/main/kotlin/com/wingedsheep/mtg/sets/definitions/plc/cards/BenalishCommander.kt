package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Benalish Commander
 * {3}{W}
 * Creature — Human Soldier
 * * / *
 * Benalish Commander's power and toughness are each equal to the number of Soldiers you control.
 * Suspend X—{X}{W}{W}. X can't be 0.
 * Whenever a time counter is removed from this card while it's exiled, create a 1/1 white Soldier
 * creature token.
 */
val BenalishCommander = card("Benalish Commander") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    oracleText = "Benalish Commander's power and toughness are each equal to the number of Soldiers you control.\n" +
        "Suspend X—{X}{W}{W}. X can't be 0.\n" +
        "Whenever a time counter is removed from this card while it's exiled, create a 1/1 white Soldier creature token."

    dynamicStats(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Soldier")).count())
    keywordAbility(KeywordAbility.suspendX("{X}{W}{W}"))

    triggeredAbility {
        trigger = Triggers.self.losesCounters(CounterType.TIME, perCounter = true)
        triggerZone = Zone.EXILE
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Soldier"),
            imageUri = "https://cards.scryfall.io/normal/front/d/6/d6090f44-034f-4069-a328-5c81ab774cea.jpg?1783927698",
        )
        description = "Whenever a time counter is removed from this card while it's exiled, create a " +
            "1/1 white Soldier creature token."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "2"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44814da0-3bc8-423d-9b22-3fea123048fa.jpg?1783943171"
        ruling("2021-03-19", "As long as Benalish Commander is on the battlefield, its first ability will count itself.")
        ruling("2021-03-19", "The ability that defines Benalish Commander's power and toughness applies in all zones, not just the battlefield.")
        ruling("2024-02-02", "If this is suspended, then when the last time counter is removed from it, both its triggered ability and the \"you may cast this spell\" part of the suspend ability will trigger. They can be put on the stack in either order.")
    }
}
