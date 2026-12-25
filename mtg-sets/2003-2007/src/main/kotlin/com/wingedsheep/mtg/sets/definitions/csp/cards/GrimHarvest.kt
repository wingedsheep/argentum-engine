package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.recover
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Grim Harvest
 * {1}{B}
 * Instant
 *
 * Return target creature card from your graveyard to your hand.
 * Recover {2}{B}
 */
val GrimHarvest = card("Grim Harvest") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Return target creature card from your graveyard to your hand.\n" +
        "Recover {2}{B} (When a creature is put into your graveyard from the battlefield, you may pay " +
        "{2}{B}. If you do, return this card from your graveyard to your hand. Otherwise, exile this card.)"

    spell {
        val creatureCard = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.Move(creatureCard, Zone.HAND)
    }

    recover(ManaCost.parse("{2}{B}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "58"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bdb1972f-2ef7-4fe2-8c8e-ab07f48a3176.jpg?1783943350"
    }
}
