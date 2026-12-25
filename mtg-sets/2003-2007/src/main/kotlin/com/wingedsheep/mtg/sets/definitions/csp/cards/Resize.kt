package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.recover
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Resize
 * {1}{G}
 * Instant
 *
 * Target creature gets +3/+3 until end of turn.
 * Recover {1}{G}
 */
val Resize = card("Resize") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature gets +3/+3 until end of turn.\n" +
        "Recover {1}{G} (When a creature is put into your graveyard from the battlefield, you may pay " +
        "{1}{G}. If you do, return this card from your graveyard to your hand. Otherwise, exile this card.)"

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(3, 3, creature)
    }

    recover(ManaCost.parse("{1}{G}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "117"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c5dded16-e516-430e-a528-c49a483f03b4.jpg?1783943327"
    }
}
