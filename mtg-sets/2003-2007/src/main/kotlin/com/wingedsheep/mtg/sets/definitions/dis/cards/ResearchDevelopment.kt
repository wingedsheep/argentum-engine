package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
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
                val outside = gather(Zone.SIDEBOARD)
                val chosen = chooseUpTo(4, outside, prompt = "Choose up to four cards to shuffle into your library")
                move(chosen, CardDestination.ToZone(Zone.LIBRARY))
                run(Effects.ShuffleLibrary())
            }
        }
    }

    face("Development") {
        manaCost = "{3}{U}{R}"
        typeLine = "Instant"
        oracleText = "Create a 3/1 red Elemental creature token unless any opponent has you draw a card. Repeat this process two more times."

        spell {
            effect = Effects.Repeat(
                DynamicAmounts.fixed(3),
                Effects.AnyPlayerMayChoose(
                    prompt = "Let the spell's controller draw a card instead of creating a 3/1 Elemental?",
                    consequence = Effects.DrawCards(1),
                    otherwise = Effects.CreateToken(3, 1, setOf(Color.RED), setOf("Elemental")),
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
        ruling("2006-05-01", "Development's effect is repeated three times no matter which option the opponent chooses. The opponent may choose a different option each time. You'll wind up with three Elemental tokens, two tokens and a card, one token and two cards, or three cards, whichever your opponent chooses.")
        ruling("2006-05-01", "In a multiplayer game, each opponent, in turn, has the option to let you draw a card. If no opponent does, you put a token onto the battlefield. Then the process repeats two more times. A different opponent may let you draw a card each time.")
        ruling("2009-10-01", "The exile zone is a part of the game, so you can't get exiled cards.")
        ruling("2009-10-01", "A card \"from outside the game\" may be a card from your collection or a card from your sideboard. In tournament play, you can't choose a card from your collection. The cards you choose don't all have to come from the same place.")
        ruling("2022-12-08", "A split card's characteristics are a combination of its two halves while it is not on the stack. For example, Assault // Battery has a mana value of 5 while it is in your library. If an effect allows you to search your library for a card with mana value 4 or less, you can't find Assault // Battery.")
        ruling("2022-12-08", "If an effect allows you to cast a spell with certain characteristics, consider only the characteristics of the half you're casting. For example, if an effect allows you to cast a sorcery spell with mana value 2 or less from among cards in your graveyard, you could cast Assault this way, but not Battery.")
        ruling("2022-12-08", "If you copy a spell that's half of a split card, the copy copies that same half. For example, if you copy Assault, the copy is also Assault, not Battery.")
        ruling("2022-12-08", "Split cards have two card faces on a single card. The characteristics of the half you didn't cast are ignored while the spell is on the stack.")
        ruling("2022-12-08", "Each split card has two names. If an effect instructs you to choose a card name, you may choose one of those names, but not both.")
        ruling("2022-12-08", "Each split card is a single card. For example, if you discard a split card, you've discarded one card, not two. If an effect counts the number of sorcery cards in your graveyard, Assault // Battery counts once, not twice.")
        ruling("2022-12-08", "To cast a split card, choose one of its halves to cast. There's no way to cast both halves of this split card.")
    }
}
