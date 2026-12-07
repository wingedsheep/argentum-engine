package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.LookAtTopOfLibrary

/**
 * Sphinx of Jwar Isle
 * {4}{U}{U}
 * Creature — Sphinx
 * 5/5
 * Flying
 * Shroud (This creature can't be the target of spells or abilities.)
 * You may look at the top card of your library any time.
 */
val SphinxOfJwarIsle = card("Sphinx of Jwar Isle") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Sphinx"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "Shroud (This creature can't be the target of spells or abilities.)\n" +
        "You may look at the top card of your library any time."

    keywords(Keyword.FLYING, Keyword.SHROUD)

    staticAbility {
        ability = LookAtTopOfLibrary()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Justin Sweet"
        flavorText = "\"Even if the sphinxes do know the location of every relic, getting one to talk is harder " +
            "than just searching yourself.\"\n—Sachir, Akoum Expeditionary House"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0d13a9c-8757-46f4-be83-eb9917a5bbe3.jpg?1783942159"
        ruling(
            "2009-10-01",
            "Essentially, Sphinx of Jwar Isle lets you play with the top card of your library revealed only to " +
                "you. Knowing what that card is becomes part of the information you have access to, just like " +
                "you can look at the cards in your hand. You may look at the top card of your library whenever " +
                "you want, even if you don't have priority. This action doesn't use the stack.",
        )
        ruling(
            "2009-10-01",
            "If the top card of your library changes during the process of casting a spell or activating an " +
                "ability, you can't look at the new top card until the process of casting the spell or " +
                "activating the ability ends (all targets are chosen, all costs are paid, and so on).",
        )
    }
}
