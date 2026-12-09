package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.UntapLimitPerStep

/**
 * Stoic Angel
 * {1}{G}{W}{U}
 * Creature — Angel
 * 3/4
 * Flying, vigilance
 * Players can't untap more than one creature during their untap steps.
 *
 * The untap cap is Damping Field's [UntapLimitPerStep] with a creature filter. Its default
 * `players = Player.Each` caps every player's untap step, the Angel's controller included —
 * vigilance keeps the Angel itself from needing one of those untaps.
 */
val StoicAngel = card("Stoic Angel") {
    manaCost = "{1}{G}{W}{U}"
    colorIdentity = "GWU"
    typeLine = "Creature — Angel"
    power = 3
    toughness = 4
    oracleText = "Flying, vigilance\n" +
        "Players can't untap more than one creature during their untap steps."

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    staticAbility {
        ability = UntapLimitPerStep(GameObjectFilter.Creature, 1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "199"
        artist = "Volkan Baǵa"
        flavorText = "Even the most battle-hardened soldiers pause in her presence for a moment of introspection."
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62d559e0-ae4e-4e21-bd3b-726fffb87d2b.jpg?1783942538"
    }
}
