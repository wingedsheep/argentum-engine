package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Gwyllion Hedge-Mage
 * {2}{W/B}
 * Creature — Hag Wizard
 * 2/2
 *
 * When this creature enters, if you control two or more Plains, you may create a 1/1 white Kithkin
 * Soldier creature token.
 * When this creature enters, if you control two or more Swamps, you may put a -1/-1 counter on
 * target creature.
 *
 * Hedge-Mage cycle shape — see [DuergarHedgeMage].
 */
val GwyllionHedgeMage = card("Gwyllion Hedge-Mage") {
    manaCost = "{2}{W/B}"
    typeLine = "Creature — Hag Wizard"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, if you control two or more Plains, you may create a 1/1 white Kithkin Soldier creature token.\n" +
        "When this creature enters, if you control two or more Swamps, you may put a -1/-1 counter on target creature."

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouControlAtLeast(2, GameObjectFilter.Land.withSubtype("Plains"))
        optional = true
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Kithkin", "Soldier"),
            imageUri = "https://cards.scryfall.io/normal/front/a/d/ad29eb21-7ee3-4a67-9601-a62ea0cbe4c0.jpg?1783942839",
        )
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouControlAtLeast(2, GameObjectFilter.Land.withSubtype("Swamp"))
        optional = true
        val creature = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "89"
        artist = "Todd Lockwood"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/914e6fda-808f-43fb-8024-8b8a8781a7ac.jpg?1783942675"
        ruling("2008-08-01", "Each of the triggered abilities has an \"intervening 'if' clause.\" That means (1) the ability won't trigger at all unless you control two or more lands of the appropriate land type when the Hedge-Mage enters, and (2) the ability will do nothing if you don't control two or more lands of the appropriate land type by the time it resolves.")
        ruling("2008-08-01", "Both abilities trigger at the same time. You can put them on the stack in any order.")
        ruling("2008-08-01", "Each of the triggered abilities look at your lands individually. This means that if you only control two dual-lands of the appropriate types, both of the abilities will trigger.")
        ruling("2008-08-01", "Both abilities are optional; you choose whether to use them when they resolve. If an ability has a target, you must choose a target even if you don't plan to use the ability.")
    }
}
