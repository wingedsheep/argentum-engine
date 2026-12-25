package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VexingPuzzlebox = card("Vexing Puzzlebox") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever you roll one or more dice, put a number of charge counters on this artifact equal to the " +
        "result.\n" +
        "{T}: Add one mana of any color. Roll a d20.\n" +
        "{T}, Remove 100 charge counters from this artifact: Search your library for an artifact card, put " +
        "that card onto the battlefield, then shuffle."

    triggeredAbility {
        trigger = Triggers.you.rollsDice()
        effect = Effects.AddDynamicCounters(CounterType.CHARGE, DynamicAmounts.triggerDieResult(), EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana() then Effects.RollDice(sides = 20)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveCounterFromSelf(CounterType.CHARGE, 100))
        effect = Patterns.Library.searchLibrary(GameObjectFilter.Artifact, 1, SearchDestination.BATTLEFIELD, entersTapped = false)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "343"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c477fb1a-5aac-4722-80d8-7570a8b09e44.jpg?1783922662"
        ruling("2022-06-10", "Even though it includes rolling a die, Vexing Puzzlebox's second ability is a mana ability. It does not use the stack and cannot be responded to.")
        ruling("2022-06-10", "If an effect instructs you to roll more than one die and ignore one or more of them, the result is only what wasn't ignored.")
        ruling("2022-06-10", "If an effect instructs you to roll one or more dice and add some number to that roll, the result is the total after adding that number.")
        ruling("2022-06-10", "In a game of Planechase, the result of rolling the planar die is not a number and does not cause Vexing Puzzlebox's first ability to put charge counters on it.")
    }
}
