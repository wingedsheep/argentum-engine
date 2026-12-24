package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.BlockTax
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WarCadence = card("War Cadence") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "{X}{R}: This turn, creatures can't block unless their controller pays {X} for each blocking " +
        "creature they control."

    activatedAbility {
        cost = Costs.Mana("{X}{R}")
        effect = Effects.GrantStaticAbility(BlockTax(amountPerBlocker = DynamicAmounts.xValue()), EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "224"
        artist = "John Matson"
        flavorText = "The rhythm isn't a call to arms, but a signal that the goblins have made a new enemy."
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e030d2eb-70c5-4ff7-8f03-ad5495cf9c69.jpg?1783945932"
        ruling("2004-10-04", "The ability only applies to blocks declared after it resolves. It will not add costs to any blockers already announced.")
        ruling("2004-10-04", "You can choose X=0. This doesn’t have an effect most of the time, but it does mean that creatures can’t block unless the controller chooses to pay the cost (a cost of zero is not automatically paid). You can use this to make your creatures unable to block an attacker.")
    }
}
