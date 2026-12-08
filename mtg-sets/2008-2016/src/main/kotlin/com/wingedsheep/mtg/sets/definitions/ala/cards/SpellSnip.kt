package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Spell Snip
 * {2}{U}
 * Instant
 * Counter target spell unless its controller pays {1}.
 * Cycling {2}
 */
val SpellSnip = card("Spell Snip") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell unless its controller pays {1}.\n" +
        "Cycling {2} ({2}, Discard this card: Draw a card.)"

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessPays("{1}")
    }

    keywordAbility(KeywordAbility.cycling("{2}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Michael Sutfin"
        flavorText = "\"Magic cast through a hand of flesh is just as weak as the flesh itself.\"\n—Lodus of the Ethersworn"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6870203-ece9-4fe0-912b-2dcf685f3eb0.jpg?1783942571"
        ruling(
            "2008-10-01",
            "Cycling is an activated ability. Effects that interact with activated abilities (such as Stifle or " +
                "Rings of Brighthearth) will interact with cycling. Effects that interact with spells (such as " +
                "Remove Soul or Faerie Tauntings) will not.",
        )
    }
}
