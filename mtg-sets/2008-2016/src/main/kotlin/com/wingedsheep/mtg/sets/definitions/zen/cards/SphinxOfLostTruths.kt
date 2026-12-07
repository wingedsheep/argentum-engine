package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked

/**
 * Sphinx of Lost Truths
 * {3}{U}{U}
 * Creature — Sphinx
 * 3/5
 *
 * Kicker {1}{U}
 * Flying
 * When this creature enters, draw three cards. Then if it wasn't kicked, discard three cards.
 *
 * Unlike most kicker creatures the trigger always fires; the kicked check is a resolution-time
 * gate on the discard only (not an intervening "if"). [WasKicked] reads the cast choices captured
 * on the trigger, so a kicked Sphinx that leaves before the trigger resolves still counts as kicked.
 */
val SphinxOfLostTruths = card("Sphinx of Lost Truths") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Sphinx"
    power = 3
    toughness = 5
    oracleText = "Kicker {1}{U} (You may pay an additional {1}{U} as you cast this spell.)\n" +
        "Flying\n" +
        "When this creature enters, draw three cards. Then if it wasn't kicked, discard three cards."

    keywordAbility(KeywordAbility.kicker("{1}{U}"))
    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(3) then
            Effects.If(Conditions.Not(WasKicked), Effects.Discard(3))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "69"
        artist = "Shelly Wan"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d97b61b6-bf80-4326-a646-a1985e0b50d7.jpg?1783942160"
        ruling(
            "2009-10-01",
            "Sphinx of Lost Truths behaves differently than other cards with kicker. Its \"enters\" ability " +
                "always triggers, and it checks whether it wasn't kicked. When an unkicked Sphinx of Lost " +
                "Truths enters, you draw three cards, then discard three cards. When a kicked Sphinx of Lost " +
                "Truths enters, you draw three cards."
        )
    }
}
