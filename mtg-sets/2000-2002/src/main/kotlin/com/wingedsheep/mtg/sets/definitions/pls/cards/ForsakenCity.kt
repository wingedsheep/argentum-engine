package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ForsakenCity = card("Forsaken City") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "This land doesn't untap during your untap step.\n" +
        "At the beginning of your upkeep, you may exile a card from your hand. If you do, untap this land.\n" +
        "{T}: Add one mana of any color."

    flags(AbilityFlag.DOESNT_UNTAP)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND)
            val chosen = chooseUpTo(1, hand, prompt = "Exile a card to untap this land, or choose none")
            ifNotEmpty(chosen) {
                exile(chosen)
                run(Effects.Untap(EffectTarget.Self))
            }
        }
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "139"
        artist = "Dana Knutson"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/676703fe-bd80-413c-8704-1da5d3248b7e.jpg?1783945598"
        ruling("2004-10-04", "You may choose to exile a card in your hand even if Forsaken City is already untapped.")
    }
}
