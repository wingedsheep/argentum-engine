package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PurestrainGenestealer = card("Purestrain Genestealer") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Tyranid"
    power = 1
    toughness = 1
    oracleText = "This creature enters with two +1/+1 counters on it.\n" +
        "Vanguard Species — Whenever this creature attacks, you may remove a +1/+1 counter from it. If you " +
        "do, search your library for a basic land card, put it onto the battlefield tapped, then shuffle."

    replacementEffect(EntersWithCounters(counterType = CounterType.PLUS_ONE_PLUS_ONE, count = 2))

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.May(Effects.IfYouDo(
                Effects.RemoveCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self),
                Patterns.Library.searchLibrary(
                filter = GameObjectFilter.BasicLand,
                destination = SearchDestination.BATTLEFIELD,
                entersTapped = true
            ),
                successCriterion = SuccessCriterion.CountersRemoved
            ))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "97"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f15be08-085a-464a-aad5-e4305279e04a.jpg?1783920873"
    }
}
