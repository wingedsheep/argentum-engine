package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Shah of Naar Isle
 * {3}{R}
 * Creature — Efreet
 * 6/6
 * Trample
 * Echo {0}
 * When this creature's echo cost is paid, each opponent may draw up to three cards.
 */
val ShahOfNaarIsle = card("Shah of Naar Isle") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Efreet"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "Echo {0} (At the beginning of your upkeep, if this came under your control since the beginning of " +
        "your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "When this creature's echo cost is paid, each opponent may draw up to three cards."

    keywords(Keyword.TRAMPLE)
    echo(ManaCost.parse("{0}"))

    triggeredAbility {
        trigger = Triggers.self.keywordCostPaid(Keyword.ECHO)
        effect = Effects.ForEachPlayer(Player.EachOpponent, Effects.DrawUpTo(3))
        description = "When this creature's echo cost is paid, each opponent may draw up to three cards."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "119"
        artist = "Jon Foster"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/cee5e9e3-e3ae-4e1b-a8fb-48c523631105.jpg?1783943101"
        ruling("2007-05-01", "When the echo ability resolves, you may pay {0} or choose not pay. The first option means Shah of Naar Isle stays on the battlefield and its last ability triggers. The second option means Shah of Naar Isle is sacrificed.")
        ruling("2007-05-01", "If you have multiple opponents, each one in turn order chooses whether or not to draw cards, and if so, how many to draw (from zero to three).")
    }
}
