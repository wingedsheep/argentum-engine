package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OddsEnds = card("Odds // Ends") {
    colorIdentity = "WUR"

    layout = CardLayout.SPLIT

    face("Odds") {
        manaCost = "{U}{R}"
        typeLine = "Instant"
        oracleText = "Flip a coin. If it comes up heads, counter target instant or sorcery spell. If it comes up " +
            "tails, copy that spell and you may choose new targets for the copy."

        spell {
            val spell = target(TargetFilter.InstantOrSorcerySpellOnStack)
            effect = Effects.FlipCoinHeadsOrTails(
                headsEffect = Effects.CounterSpell(),
                tailsEffect = Effects.CopyTargetSpell(spell)
            )
        }
    }

    face("Ends") {
        manaCost = "{3}{R}{W}"
        typeLine = "Instant"
        oracleText = "Target player sacrifices two attacking creatures of their choice."

        spell {
            val player = target(Targets.Player)
            effect = Effects.Sacrifice(GameObjectFilter.Creature.attacking(), 2, player)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "153"
        artist = "Michael Sutfin"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4bb07091-86d6-4735-82b6-6e71e26710f4.jpg?1783943385"
        ruling("2006-05-01", "The Odds coin flip has no winner or loser, and no player calls \"heads\" or \"tails.\"")
    }
}
