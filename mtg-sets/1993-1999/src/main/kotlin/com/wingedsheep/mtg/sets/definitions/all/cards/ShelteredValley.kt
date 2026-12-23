package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.EntersOnlyIfPaid
import com.wingedsheep.sdk.scripting.TimingRule

val ShelteredValley = card("Sheltered Valley") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "If this land would enter, instead sacrifice each other permanent named Sheltered Valley you " +
        "control, then put this land onto the battlefield.\n" +
        "At the beginning of your upkeep, if you control three or fewer lands, you gain 1 life.\n" +
        "{T}: Add {C}."

    replacementEffect(EntersOnlyIfPaid.sacrificingAll(GameObjectFilter.Permanent.named("Sheltered Valley")))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.Not(Conditions.YouControlAtLeast(4, GameObjectFilter.Land))
        effect = Effects.GainLife(1)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "142"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/049d7a08-1605-4ce2-b8c5-634ce2a261e0.jpg?1783947157"
    }
}
