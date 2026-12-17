package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantReplacementEffect
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Pulmonic Sliver
 * {3}{W}{W}
 * Creature — Sliver
 * 3/3
 * All Sliver creatures have flying.
 * All Slivers have "If this permanent would be put into a graveyard, you may put it on top of its
 * owner's library instead."
 */
val PulmonicSliver = card("Pulmonic Sliver") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Sliver"
    power = 3
    toughness = 3
    oracleText = "All Sliver creatures have flying.\n" +
        "All Slivers have \"If this permanent would be put into a graveyard, you may put it on top of its owner's library instead.\""

    staticAbility {
        ability = GrantKeyword(
            Keyword.FLYING,
            GroupFilter(GameObjectFilter.Creature.withSubtype("Sliver"))
        )
    }

    staticAbility {
        ability = GrantReplacementEffect(
            RedirectZoneChange(
                newDestination = Zone.LIBRARY,
                appliesTo = EventPattern.ZoneChangeEvent(from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD),
                selfOnly = true,
                optional = true
            ),
            GroupFilter(GameObjectFilter.Permanent.withSubtype("Sliver"))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Jeff Easley"
        flavorText = "Like a great bellows it hisses, and its kin, both living and dead, are lifted to safety."
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31c19d42-aaaf-417c-a303-74262f82e365.jpg"
    }
}
