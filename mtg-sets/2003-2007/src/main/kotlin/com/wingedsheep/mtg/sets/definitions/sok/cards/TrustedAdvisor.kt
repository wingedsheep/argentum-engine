package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyMaximumHandSize
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val TrustedAdvisor = card("Trusted Advisor") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Advisor"
    power = 1
    toughness = 2
    oracleText = "Your maximum hand size is increased by two.\n" +
        "At the beginning of your upkeep, return a blue creature you control to its owner's hand."

    staticAbility {
        ability = ModifyMaximumHandSize(amount = DynamicAmounts.fixed(2))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val candidates = gather(
                CardSource.BattlefieldMatching(
                    filter = GameObjectFilter.Creature.withColor(Color.BLUE),
                    player = Player.You
                )
            )
            val returned = chooseExactly(
                1, from = candidates,
                prompt = "Return a blue creature you control to its owner's hand",
                useTargetingUI = true
            )
            toHand(returned)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "59"
        artist = "Jim Nelson"
        flavorText = "Some of Minamo's students claimed he was as old as the knowledge he dispensed."
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee63cba4-ab12-4adb-8463-d42edbf5794d.jpg?1783944159"
        ruling("2009-10-01", "If multiple effects modify your hand size, apply them in timestamp order. For example, if you put Null Profusion (an enchantment that says your maximum hand size is two) onto the battlefield and then put Trusted Advisor onto the battlefield, your maximum hand size will be four. However, if those permanents entered in the opposite order, your maximum hand size would be two.")
    }
}
