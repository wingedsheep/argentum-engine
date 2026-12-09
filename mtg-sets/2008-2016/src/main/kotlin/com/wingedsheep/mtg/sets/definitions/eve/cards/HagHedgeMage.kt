package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Hag Hedge-Mage
 * {2}{B/G}
 * Creature — Hag Shaman
 * 2/2
 *
 * When this creature enters, if you control two or more Swamps, you may have target player discard
 * a card.
 * When this creature enters, if you control two or more Forests, you may put target card from your
 * graveyard on top of your library.
 *
 * Hedge-Mage cycle shape — see [DuergarHedgeMage].
 */
val HagHedgeMage = card("Hag Hedge-Mage") {
    manaCost = "{2}{B/G}"
    typeLine = "Creature — Hag Shaman"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, if you control two or more Swamps, you may have target player discard a card.\n" +
        "When this creature enters, if you control two or more Forests, you may put target card from your graveyard on top of your library."

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouControlAtLeast(2, GameObjectFilter.Land.withSubtype("Swamp"))
        optional = true
        val player = target(Targets.Player)
        effect = Effects.Discard(1, player)
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouControlAtLeast(2, GameObjectFilter.Land.withSubtype("Forest"))
        optional = true
        val card = target(TargetFilter(GameObjectFilter.Any.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.PutOnTopOfLibrary(card)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "123"
        artist = "Scott Altmann"
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d461d67-8554-4b55-8f01-909a54d23117.jpg?1783942668"
        ruling("2008-08-01", "Each of the triggered abilities has an \"intervening 'if' clause.\" That means (1) the ability won't trigger at all unless you control two or more lands of the appropriate land type when the Hedge-Mage enters, and (2) the ability will do nothing if you don't control two or more lands of the appropriate land type by the time it resolves.")
        ruling("2008-08-01", "Both abilities trigger at the same time. You can put them on the stack in any order.")
        ruling("2008-08-01", "Each of the triggered abilities look at your lands individually. This means that if you only control two dual-lands of the appropriate types, both of the abilities will trigger.")
        ruling("2008-08-01", "Both abilities are optional; you choose whether to use them when they resolve. If an ability has a target, you must choose a target even if you don't plan to use the ability.")
    }
}
