package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

val DiminishingReturns = card("Diminishing Returns") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Each player shuffles their hand and graveyard into their library. You exile the top ten cards of " +
        "your library. Then each player draws up to seven cards."

    spell {
        effect = Effects.ForEachPlayer(
            Player.ActivePlayerFirst,
            Effects.Pipeline {
                val cards = gather(CardSource.FromMultipleZones(listOf(Zone.HAND, Zone.GRAVEYARD), Player.You))
                move(cards, CardDestination.ToZone(Zone.LIBRARY, Player.You, ZonePlacement.Shuffled))
            }
        ) then Patterns.Library.exileTop(10) then
            Effects.ForEachPlayer(Player.ActivePlayerFirst, Effects.DrawUpTo(7))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Allen Williams"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a375ec24-4841-4792-ad58-f29cdf0d1bbb.jpg?1783947195"
        ruling("2016-06-08", "Each player chooses to draw any number of cards from zero to seven. First the player whose turn it is chooses how many cards to draw, then draws those cards, then each other player in turn order does the same.")
        ruling("2016-06-08", "Diminishing Returns won’t be put into your graveyard until after it’s finished resolving, which means it won’t be shuffled into your library as part of its own effect.")
        ruling("2016-06-08", "The exiled cards are exiled face up. You’ll see them before you choose how many cards to draw.")
    }
}
