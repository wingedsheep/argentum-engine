package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.effects.ZonePlacement

val DonTBlink = card("Don't Blink") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Until end of turn, if one or more creatures would enter from exile or after being cast from " +
        "exile, their owners shuffle them into their libraries instead.\n" +
        "Cycling {2} ({2}, Discard this card: Draw a card.)"

    spell {
        effect = Effects.GrantReplacementEffect(
            RedirectZoneChange(
                newDestination = Zone.LIBRARY,
                placement = ZonePlacement.Shuffled,
                appliesTo = EventPattern.ZoneChangeEvent(
                    filter = GameObjectFilter.Creature, from = Zone.EXILE, to = Zone.BATTLEFIELD
                )
            )
        ) then Effects.GrantReplacementEffect(
            RedirectZoneChange(
                newDestination = Zone.LIBRARY,
                placement = ZonePlacement.Shuffled,
                appliesTo = EventPattern.ZoneChangeEvent(
                    filter = GameObjectFilter.Creature.cast(Zone.EXILE), from = Zone.STACK, to = Zone.BATTLEFIELD
                )
            )
        )
    }

    keywordAbility(KeywordAbility.cycling("{2}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "40"
        artist = "Anato Finnstark"
        flavorText = "\"Blink and you're dead.\"\n—The Tenth Doctor"
        imageUri = "https://cards.scryfall.io/normal/front/e/f/ef31cf95-6e1d-4786-ae92-e1eebdb1da13.jpg?1783914672"
    }
}
