package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Nucklavee
 * {4}{U/R}{U/R}
 * Creature — Beast
 * 4/4
 * When this creature enters, you may return target red sorcery card from your graveyard to your hand.
 * When this creature enters, you may return target blue instant card from your graveyard to your hand.
 *
 * Two separate enters triggers, each with its own graveyard target, so a missing red sorcery
 * doesn't stop the blue instant coming back (and vice versa).
 */
val Nucklavee = card("Nucklavee") {
    manaCost = "{4}{U/R}{U/R}"
    colorIdentity = "UR"
    typeLine = "Creature — Beast"
    power = 4
    toughness = 4
    oracleText = "When this creature enters, you may return target red sorcery card from your graveyard to your hand.\n" +
        "When this creature enters, you may return target blue instant card from your graveyard to your hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        optional = true
        val sorcery = target(
            TargetFilter(GameObjectFilter.Sorcery.withColor(Color.RED).ownedByYou(), zone = Zone.GRAVEYARD)
        )
        effect = Effects.Move(sorcery, Zone.HAND)
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        optional = true
        val instant = target(
            TargetFilter(GameObjectFilter.Instant.withColor(Color.BLUE).ownedByYou(), zone = Zone.GRAVEYARD)
        )
        effect = Effects.Move(instant, Zone.HAND)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "110"
        artist = "Trevor Hairsine"
        flavorText = "It loathes all tastes but two: spells and flesh."
        imageUri = "https://cards.scryfall.io/normal/front/5/0/50f54b0a-b0e1-44f1-bb91-523cc9e1c298.jpg"
    }
}
