package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Archive Trap (Zendikar #41)
 * {3}{U}{U}
 * Instant — Trap
 *
 * If an opponent searched their library this turn, you may pay {0} rather than pay this spell's mana cost.
 * Target opponent mills thirteen cards.
 *
 * The trap condition reads the per-turn library-search tracker over every opponent; the spell is
 * Mind Sculpt's shape.
 */
val ArchiveTrap = card("Archive Trap") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant — Trap"
    oracleText = "If an opponent searched their library this turn, you may pay {0} rather than pay this spell's mana cost.\n" +
        "Target opponent mills thirteen cards."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        condition = Conditions.SearchedTheirLibraryThisTurn(Player.EachOpponent)
    )

    spell {
        val opponent = target(Targets.Opponent)
        effect = Patterns.Library.mill(13, opponent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Jason Felix"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/67bb2ca9-32b8-442d-b6a0-d624a87f5af8.jpg?1783942166"
        ruling("2009-10-01", "The opponent you target doesn't have to be the opponent who searched their library.")
        ruling("2009-10-01", "Casting a Trap by paying its alternative cost doesn't change its mana cost or mana value. The only difference is the cost you actually pay.")
        ruling("2009-10-01", "Effects that increase or reduce the cost to cast a Trap will apply to whichever cost you chose to pay.")
        ruling("2009-10-01", "If a search effect is affected by Aven Mindcensor's ability (which causes a player to search the top four cards of their library instead), that still counts as searching that library.")
        ruling("2009-10-01", "You may ignore a Trap's alternative cost condition and simply cast it for its normal mana cost. This is true even if its alternative cost condition has been met.")
        ruling("2009-10-01", "Archive Trap checks only whether an opponent searched their library. It doesn't matter whether that player found a card during the search.")
        ruling("2009-10-01", "A spell or ability causes a player to search their library only if it specifically contains the word \"search\" in its text. For example, if a spell or ability lets a player look at the top four cards of their library and do something with one of those cards, that's not a search.")
        ruling("2009-10-01", "If the targeted opponent has fewer than thirteen cards in their library, that player puts their entire library into their graveyard.")
    }
}
