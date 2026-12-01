package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AttackTax

/**
 * Norn's Annex
 * {3}{W/P}{W/P}
 * Artifact
 *
 * ({W/P} can be paid with either {W} or 2 life.)
 * Creatures can't attack you or planeswalkers you control unless their controller pays {W/P} for
 * each of those creatures.
 *
 * The tax names a Phyrexian symbol, so it lives in [AttackTax.manaPerAttacker]; each attacker's
 * {W/P} may be paid with {W} or 2 life at the attack-tax prompt.
 */
val NornsAnnex = card("Norn's Annex") {
    manaCost = "{3}{W/P}{W/P}"
    colorIdentity = "W"
    typeLine = "Artifact"
    oracleText = "({W/P} can be paid with either {W} or 2 life.)\nCreatures can't attack you or planeswalkers you control unless their controller pays {W/P} for each of those creatures."

    staticAbility {
        ability = AttackTax(
            manaPerAttacker = ManaCost.parse("{W/P}"),
            coversPlaneswalkers = true,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "James Paick"
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a64073f2-99f5-4dc7-9403-e7cb94ce0e60.jpg?1783941325"
    }
}
