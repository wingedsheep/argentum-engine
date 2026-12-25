package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.recover
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Krovikan Rot
 * {2}{B}
 * Instant
 *
 * Destroy target creature with power 2 or less.
 * Recover {1}{B}{B}
 *
 * The creature it destroys dies before the Rot reaches the graveyard, so it never recovers itself.
 */
val KrovikanRot = card("Krovikan Rot") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Destroy target creature with power 2 or less.\n" +
        "Recover {1}{B}{B} (When a creature is put into your graveyard from the battlefield, you may pay " +
        "{1}{B}{B}. If you do, return this card from your graveyard to your hand. Otherwise, exile this card.)"

    spell {
        val creature = target(TargetFilter.Creature.powerAtMost(2))
        effect = Effects.Destroy(creature)
    }

    recover(ManaCost.parse("{1}{B}{B}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "63"
        artist = "Michael Sutfin"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/17597c66-0d9f-41af-9160-0d92be88f450.jpg?1783943348"
    }
}
