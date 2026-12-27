package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

val APremonitionOfYourDemise = card("A Premonition of Your Demise") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, reveal the top two cards of your library and put them into your hand. When you reveal one or more nonland cards this way, this scheme deals damage equal to their total mana value to any target."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = Effects.Pipeline {
            val revealed = gather(CardSource.TopOfLibrary(2), revealed = true)
            val spells = filter(revealed, GameObjectFilter.Nonland)
            val amount = storeNumber(DynamicAmounts.manaValueSumOf(spells))
            toHand(revealed)
            ifNotEmpty(spells) {
                run(Effects.ReflexiveTrigger(action = Effects.Nothing, optional = false) {
                    effect = Effects.DealDamage(amount.amount, target(Targets.Any))
                })
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "353"
        artist = "Jessica Fong"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ced0976e-b855-4491-ae16-7280be818ab9.jpg?1783909530"
        ruling("2024-09-20", "If the mana cost of a card revealed this way includes {X}, X is 0 for the purpose of determining its mana value.")
        ruling("2024-09-20", "You don't choose a target for A Premonition of Your Demise at the time its ability triggers. Rather, a second \"reflexive\" ability triggers when you reveal one or more nonland cards this way. You choose a target for that ability as it goes on the stack. Each player may respond to this triggered ability as normal.")
    }
}
