package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.recover
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Controvert
 * {2}{U}{U}
 * Instant
 *
 * Counter target spell.
 * Recover {2}{U}{U}
 */
val Controvert = card("Controvert") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell.\n" +
        "Recover {2}{U}{U} (When a creature is put into your graveyard from the battlefield, you may pay " +
        "{2}{U}{U}. If you do, return this card from your graveyard to your hand. Otherwise, exile this card.)"

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterSpell()
    }

    recover(ManaCost.parse("{2}{U}{U}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "30"
        artist = "Joel Thomas"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e670f6b-d16e-47fc-a5b7-7ca0d8763644.jpg?1783943362"
    }
}
