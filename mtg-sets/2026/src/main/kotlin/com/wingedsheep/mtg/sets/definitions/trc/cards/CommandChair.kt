package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player

val CommandChair = card("Command Chair") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "This artifact enters tapped.\n" +
        "{T}: Add three mana of any one color.\n" +
        "{T}: Add X mana of any one color, where X is the greatest mana value among commanders you control."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana(3)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.commander()).maxManaValue())
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "111"
        artist = "Jason Smith"
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e46c4bbc-d4b3-44ae-bf91-cad01a66f302.jpg?1792507982"
        ruling("2026-10-07", "Command Chair's last ability considers any commanders you control, not only your commander.")
        ruling("2026-10-07", "Command Chair's last ability is a mana ability. It doesn't use the stack and can't be responded to. Notably, opponents can't try to remove commanders you control to reduce the value of X.")
    }
}
