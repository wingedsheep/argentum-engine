package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource

val IndustrialAdvancement = card("Industrial Advancement") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your end step, you may sacrifice a creature. If you do, look at the top X " +
        "cards of your library, where X is that creature's mana value. You may put a creature card from " +
        "among them onto the battlefield. Put the rest on the bottom of your library in a random order."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.Pipeline {
            val pool = gather(GameObjectFilter.Creature.youControl())
            val offered = chooseUpTo(1, pool, prompt = "You may sacrifice a creature", useTargetingUI = true)
            ifNotEmpty(offered) {
                val value = storeNumber(DynamicAmounts.manaValueOf(offered))
                sacrifice(offered)
                val cards = gather(CardSource.TopOfLibrary(value.amount))
                val (chosen, rest) = chooseUpToSplit(
                    1, cards, filter = GameObjectFilter.Creature, prompt = "Choose a creature to put onto the battlefield"
                )
                move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
                toLibraryBottom(rest, order = CardOrder.Random)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81f1416c-48bd-4168-aacd-a9b0a3afb8bc.jpg?1783923360"
    }
}
