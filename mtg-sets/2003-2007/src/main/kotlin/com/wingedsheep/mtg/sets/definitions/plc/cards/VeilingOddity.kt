package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Veiling Oddity
 * {3}{U}
 * Creature — Illusion
 * 2/3
 * Suspend 4—{1}{U}
 * When the last time counter is removed from this card while it's exiled, creatures can't be blocked
 * this turn.
 *
 * The evasion is the live-group `CantBeBlockedGroup`, so creatures that enter later this turn (the
 * Oddity itself, cast with haste) are covered too, as the ruling says.
 */
val VeilingOddity = card("Veiling Oddity") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 2
    toughness = 3
    oracleText = "Suspend 4—{1}{U} (Rather than cast this card from your hand, you may pay {1}{U} and exile it with four time counters on it. At the beginning of your upkeep, remove a time counter. When the last is removed, you may cast it without paying its mana cost. It has haste.)\n" +
        "When the last time counter is removed from this card while it's exiled, creatures can't be blocked this turn."

    keywordAbility(KeywordAbility.suspend("{1}{U}", 4))

    triggeredAbility {
        trigger = Triggers.self.losesCounters(CounterType.TIME, lastRemoved = true)
        triggerZone = Zone.EXILE
        effect = Effects.CantBeBlockedGroup(GroupFilter.AllCreatures)
        description = "When the last time counter is removed from this card while it's exiled, " +
            "creatures can't be blocked this turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "51"
        artist = "Dave DeVries"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d7fd5f3-e5af-4591-9db8-5d85dfe0170f.jpg?1783943159"
        ruling("2021-03-19", "Because it doesn't modify the characteristics of any objects, Veiling Oddity's last ability applies to creatures that weren't on the battlefield as the ability resolved.")
        ruling("2024-02-02", "If this is suspended, then when the last time counter is removed from it, both its triggered ability and the \"you may cast this spell\" part of the suspend ability will trigger. They can be put on the stack in either order.")
    }
}
