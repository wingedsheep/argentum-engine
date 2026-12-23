package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Retribution = card("Retribution") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Choose two target creatures controlled by the same opponent. That player chooses and sacrifices " +
        "one of those creatures. Put a -1/-1 counter on the other."

    spell {
        targets(TargetFilter.CreatureOpponentControls, count = 2, sameController = true)
        effect = Effects.Pipeline {
            val creatures = gather(CardSource.ChosenTargets)
            val (sacrificed, other) = chooseExactlySplit(
                1,
                from = creatures,
                chooser = Chooser.ControllerOfSelection,
                useTargetingUI = true,
                prompt = "Choose a creature to sacrifice. The other gets a -1/-1 counter."
            )
            sacrifice(sacrificed)
            run(Effects.AddCountersToCollection(other, CounterType.MINUS_ONE_MINUS_ONE))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "79"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b3adf9a6-7137-4995-9a83-2d410cb3cd20.jpg?1783947282"
        ruling("2008-08-01", "The player chooses which one to sacrifice as Retribution resolves. If only one of the targets is still legal at that time, then the player must choose that one to sacrifice.")
    }
}
