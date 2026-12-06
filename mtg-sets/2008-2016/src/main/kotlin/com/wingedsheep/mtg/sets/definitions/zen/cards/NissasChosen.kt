package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.effects.ZonePlacement

/**
 * Nissa's Chosen — Zendikar #171.
 * {G}{G} · Creature — Elf Warrior · 2/3
 *
 * If this creature would die, put it on the bottom of its owner's library instead.
 *
 * "Die" is battlefield → graveyard, so the self-replacement is scoped `from = BATTLEFIELD`; it never
 * touches the card while it is milled, discarded or countered.
 */
val NissasChosen = card("Nissa's Chosen") {
    manaCost = "{G}{G}"
    typeLine = "Creature — Elf Warrior"
    oracleText = "If this creature would die, put it on the bottom of its owner's library instead."
    power = 2
    toughness = 3

    replacementEffect(
        RedirectZoneChange(
            newDestination = Zone.LIBRARY,
            appliesTo = EventPattern.ZoneChangeEvent(from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD),
            selfOnly = true,
            placement = ZonePlacement.Bottom,
        )
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "171"
        artist = "Jaime Jones"
        flavorText = "\"Nissa will save the elves, but only the ones who have proved their worth.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a740584f-2ec2-46a9-9344-eac220759e85.jpg?1783942134"
    }
}
