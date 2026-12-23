package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.references.Player

val LibraryOfLatNam = card("Library of Lat-Nam") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "An opponent chooses one —\n" +
        "• You draw three cards at the beginning of the next turn's upkeep.\n" +
        "• You search your library for a card, put that card into your hand, then shuffle."

    spell {
        effect = Effects.Modal(
            modeChooser = Player.ChosenOpponent,
            modes = listOf(
                Mode(
                    effect = Effects.CreateDelayedTrigger(
                        step = Step.UPKEEP,
                        timing = DelayedTriggerTiming.NEXT_TURN,
                        effect = Effects.DrawCards(3),
                    ),
                    description = "The caster draws three cards at the beginning of the next turn's upkeep",
                ),
                Mode(
                    effect = Patterns.Library.searchLibrary(),
                    description = "The caster searches their library for a card, puts it into their hand, then shuffles",
                ),
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Alan Rabinowitz"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f5fa739-e8d4-4e1d-8b6b-c334d1e91bef.jpg?1783947194"
    }
}
