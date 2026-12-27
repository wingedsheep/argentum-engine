package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val InvokeTheFiremind = card("Invoke the Firemind") {
    manaCost = "{X}{U}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Draw X cards.\n" +
        "• Invoke the Firemind deals X damage to any target."

    spell {
        modal(chooseCount = 1) {
            mode("Draw X cards") {
                effect = Effects.DrawCards(DynamicAmounts.xValue())
            }
            mode("Invoke the Firemind deals X damage to any target") {
                val victim = target(Targets.Any)
                effect = Effects.DealDamage(DynamicAmounts.xValue(), victim)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "118"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "To those in tune with the Firemind, there is no difference between knowledge and flame."
        imageUri = "https://cards.scryfall.io/normal/front/5/8/58d8e41a-5990-4ceb-9d41-76632faa7883.jpg"
        ruling("2006-02-01", "As you cast Invoke the Firemind, first you choose the mode (draw cards or deal damage), then you choose the value of X. You then choose a target, but only if you chose the second mode.")
    }
}
