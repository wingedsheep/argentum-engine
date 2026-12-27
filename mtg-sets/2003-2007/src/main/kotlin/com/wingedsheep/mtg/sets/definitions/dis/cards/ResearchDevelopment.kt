package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

val ResearchDevelopment = card("Research // Development") {
    colorIdentity = "GRU"

    layout = CardLayout.SPLIT

    face("Research") {
        manaCost = "{G}{U}"
        typeLine = "Instant"
        oracleText = "Shuffle up to four cards you own from outside the game into your library."

        spell {
            effect = Effects.Pipeline {
                val chosen = chooseUpTo(
                    4,
                    from = gather(Zone.SIDEBOARD),
                    prompt = "Choose up to four cards from outside the game to shuffle into your library"
                )
                move(chosen, CardDestination.ToZone(Zone.LIBRARY, Player.You, ZonePlacement.Shuffled))
            }
        }
    }

    face("Development") {
        manaCost = "{3}{U}{R}"
        typeLine = "Instant"
        oracleText = "Create a 3/1 red Elemental creature token unless any opponent has you draw a card. " +
            "Repeat this process two more times."

        spell {
            effect = Effects.Repeat(
                DynamicAmounts.fixed(3),
                Effects.AnyPlayerMayChoose(
                    prompt = "Have your opponent draw a card? If no one does, they create a 3/1 red Elemental.",
                    consequence = Effects.DrawCards(1),
                    otherwise = Effects.CreateToken(
                        power = 3,
                        toughness = 1,
                        colors = setOf(Color.RED),
                        creatureTypes = setOf("Elemental"),
                        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d952cde-4b40-4a05-833e-029da3554c6d.jpg?1783931101"
                    ),
                    eligiblePlayers = Player.EachOpponent
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "155"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d48ee48-aaeb-4907-b9dc-32f22e95ae4c.jpg?1783943384"
        ruling("2009-10-01", "A card \"from outside the game\" may be a card from your collection or a card from your sideboard. In tournament play, you can't choose a card from your collection. The cards you choose don't all have to come from the same place.")
        ruling("2009-10-01", "The exile zone is a part of the game, so you can't get exiled cards.")
        ruling("2006-05-01", "Development's effect is repeated three times no matter which option the opponent chooses. The opponent may choose a different option each time. You'll wind up with three Elemental tokens, two tokens and a card, one token and two cards, or three cards, whichever your opponent chooses.")
        ruling("2006-05-01", "In a multiplayer game, each opponent, in turn, has the option to let you draw a card. If no opponent does, you put a token onto the battlefield. Then the process repeats two more times. A different opponent may let you draw a card each time.")
    }
}
