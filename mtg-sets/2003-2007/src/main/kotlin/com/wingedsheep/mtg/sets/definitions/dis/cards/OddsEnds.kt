package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OddsEnds = card("Odds // Ends") {
    colorIdentity = "RUW"
    layout = CardLayout.SPLIT

    face("Odds") {
        manaCost = "{U}{R}"
        typeLine = "Instant"
        oracleText = "Flip a coin. If it comes up heads, counter target instant or sorcery spell. If it comes up tails, copy that spell and you may choose new targets for the copy."

        spell {
            val t = target(TargetFilter.InstantOrSorcerySpellOnStack)
            effect = Effects.FlipCoinHeadsOrTails(
                headsEffect = Effects.CounterSpell(),
                tailsEffect = Effects.CopyTargetSpell(t)
            )
        }
    }

    face("Ends") {
        manaCost = "{3}{R}{W}"
        typeLine = "Instant"
        oracleText = "Target player sacrifices two attacking creatures of their choice."

        spell {
            val t = target(Targets.Player)
            effect = Effects.Sacrifice(GameObjectFilter.Creature.attacking(), count = 2, target = t)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "153"
        artist = "Michael Sutfin"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4bb07091-86d6-4735-82b6-6e71e26710f4.jpg?1783943385"
        ruling("2006-05-01", "The Odds coin flip has no winner or loser, and no player calls \"heads\" or \"tails.\"")
        ruling("2022-12-08", "Each split card is a single card. For example, if you discard a split card, you've discarded one card, not two. If an effect counts the number of sorcery cards in your graveyard, Assault // Battery counts once, not twice.")
        ruling("2022-12-08", "Each split card has two names. If an effect instructs you to choose a card name, you may choose one of those names, but not both.")
        ruling("2022-12-08", "To cast a split card, choose one of its halves to cast. There's no way to cast both halves of this split card.")
        ruling("2022-12-08", "If you copy a spell that's half of a split card, the copy copies that same half. For example, if you copy Assault, the copy is also Assault, not Battery.")
        ruling("2022-12-08", "A split card's characteristics are a combination of its two halves while it is not on the stack. For example, Assault // Battery has a mana value of 5 while it is in your library. If an effect allows you to search your library for a card with mana value 4 or less, you can't find Assault // Battery.")
        ruling("2022-12-08", "Split cards have two card faces on a single card. The characteristics of the half you didn't cast are ignored while the spell is on the stack.")
        ruling("2022-12-08", "If an effect allows you to cast a spell with certain characteristics, consider only the characteristics of the half you're casting. For example, if an effect allows you to cast a sorcery spell with mana value 2 or less from among cards in your graveyard, you could cast Assault this way, but not Battery.")
    }
}
