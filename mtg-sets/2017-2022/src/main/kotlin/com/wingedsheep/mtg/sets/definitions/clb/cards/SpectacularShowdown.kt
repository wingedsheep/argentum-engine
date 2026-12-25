package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpectacularShowdown = card("Spectacular Showdown") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Put a double strike counter on target creature, then goad each creature that had a double strike " +
        "counter put on it this way. (Until your next turn, those creatures attack each combat if able and " +
        "attack a player other than you if able.)\n" +
        "Overload {4}{R}{R}{R} (You may cast this spell for its overload cost. If you do, change \"target\" " +
        "in its text to \"each.\")"

    keywordAbility(KeywordAbility.overload("{4}{R}{R}{R}"))

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.IfYouDo(
            action = Effects.AddCounters(CounterType.DOUBLE_STRIKE, 1, t),
            then = Effects.Goad(t),
            successCriterion = SuccessCriterion.CountersAdded
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "634"
        artist = "Michal Ivan"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0036977-7dc3-4147-9303-4060694c5db4.jpg?1783922526"
        ruling("2024-01-12", "Because a spell with overload doesn't target when its overload cost is paid, it may affect permanents with hexproof or with protection from the appropriate color.")
        ruling("2024-01-12", "If you are instructed to cast a spell with overload \"without paying its mana cost,\" you can't choose to pay its overload cost instead.")
        ruling("2024-01-12", "If you don't pay the overload cost of a spell with overload, that spell will have a single target. If you pay the overload cost, the spell won't have any targets.")
        ruling("2024-01-12", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as an overload cost), add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
    }
}
