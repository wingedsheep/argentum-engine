package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TrenchGorger = card("Trench Gorger") {
    manaCost = "{6}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Leviathan"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "When this creature enters, you may search your library for any number of land cards, exile them, " +
        "then shuffle. If you do, this creature has base power and base toughness each equal to the number " +
        "of cards exiled this way."

    keywords(Keyword.TRAMPLE)
    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.May(
            Effects.Pipeline {
                // Searching but finding no lands gives 0/0. A prohibited search leaves the base stats alone.
                val searches = DynamicAmounts.librarySearchesThisTurn()
                val before = storeNumber(searches)
                val lands = gather(CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Land), search = true)
                val chosen = chooseAnyNumber(lands, prompt = "Search for any number of lands to exile")
                val exiled = moveTracked(chosen, CardDestination.ToZone(Zone.EXILE))
                run(Effects.ShuffleLibrary())
                run(Effects.EmitLibrarySearched())
                run(Effects.If(
                    Conditions.CompareAmounts(searches, ComparisonOperator.GT, before.amount),
                    Effects.SetBasePowerAndToughness(exiled.count, exiled.count, EffectTarget.Self, Duration.Permanent)
                ))
            },
            prompt = "Search your library for lands to exile and set base power and toughness?"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "Hideaki Takamura"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b631b71b-78f6-41bc-a26a-c761ee1671a1.jpg?1783941233"
        ruling("2011-09-22", "While Trench Gorger’s ability is on the stack, it’s on the battlefield as a 6/6.")
        ruling("2011-09-22", "If Trench Gorger leaves the battlefield before its triggered ability resolves, you may still search your library.")
        ruling("2011-09-22", "After the ability resolves, Trench Gorger’s power and toughness won’t change if one of the exiled cards leaves exile.")
        ruling("2011-09-22", "If you choose not to search, Trench Gorger will simply be 6/6.")
    }
}
