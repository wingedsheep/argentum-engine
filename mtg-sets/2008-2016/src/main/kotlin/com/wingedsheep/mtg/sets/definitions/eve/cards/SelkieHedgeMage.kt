package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Selkie Hedge-Mage
 * {2}{G/U}
 * Creature — Merfolk Wizard
 * 2/2
 *
 * When this creature enters, if you control two or more Forests, you may gain 3 life.
 * When this creature enters, if you control two or more Islands, you may return target tapped
 * creature to its owner's hand.
 *
 * Hedge-Mage cycle shape — see [DuergarHedgeMage].
 */
val SelkieHedgeMage = card("Selkie Hedge-Mage") {
    manaCost = "{2}{G/U}"
    typeLine = "Creature — Merfolk Wizard"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, if you control two or more Forests, you may gain 3 life.\n" +
        "When this creature enters, if you control two or more Islands, you may return target tapped creature to its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouControlAtLeast(2, GameObjectFilter.Land.withSubtype("Forest"))
        optional = true
        effect = Effects.GainLife(3)
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouControlAtLeast(2, GameObjectFilter.Land.withSubtype("Island"))
        optional = true
        val creature = target(TargetFilter.TappedCreature)
        effect = Effects.ReturnToHand(creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "158"
        artist = "Larry MacDougall"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f66b0b4-44fc-444d-9181-0b717c9642fa.jpg?1783942659"
        ruling("2008-08-01", "Each of the triggered abilities has an \"intervening 'if' clause.\" That means (1) the ability won't trigger at all unless you control two or more lands of the appropriate land type when the Hedge-Mage enters, and (2) the ability will do nothing if you don't control two or more lands of the appropriate land type by the time it resolves.")
        ruling("2008-08-01", "Both abilities trigger at the same time. You can put them on the stack in any order.")
        ruling("2008-08-01", "Each of the triggered abilities look at your lands individually. This means that if you only control two dual-lands of the appropriate types, both of the abilities will trigger.")
        ruling("2008-08-01", "Both abilities are optional; you choose whether to use them when they resolve. If an ability has a target, you must choose a target even if you don't plan to use the ability.")
    }
}
