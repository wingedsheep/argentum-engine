package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Corpse Connoisseur
 * {4}{B}
 * Creature — Zombie Wizard
 * 3/3
 * When this creature enters, you may search your library for a creature card, put that card into your
 * graveyard, then shuffle.
 * Unearth {3}{B}
 *
 * The ETB is one [Patterns.Library].`searchLibrary` call with `destination = GRAVEYARD` (the shape
 * `ody/cards/Entomb.kt` uses); `optional = true` lowers the "you may" into a may-gate, so declining
 * skips the search and the shuffle alike. Unearthing it re-enters the battlefield and fires the
 * search again.
 */
val CorpseConnoisseur = card("Corpse Connoisseur") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Wizard"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, you may search your library for a creature card, put that card " +
        "into your graveyard, then shuffle.\n" +
        "Unearth {3}{B} ({3}{B}: Return this card from your graveyard to the battlefield. It gains haste. " +
        "Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        optional = true
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Creature,
            destination = SearchDestination.GRAVEYARD
        )
    }

    unearth("{3}{B}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "68"
        artist = "Mark Hyzer"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/feecfe75-ca1e-4e89-af2f-0e4ed2df1ead.jpg?1783942568"
    }
}
