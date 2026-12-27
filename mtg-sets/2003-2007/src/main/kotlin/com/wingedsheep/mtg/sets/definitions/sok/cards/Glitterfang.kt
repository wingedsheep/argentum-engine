package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Glitterfang = card("Glitterfang") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "Haste\n" +
        "At the beginning of the end step, return this creature to its owner's hand."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "100"
        artist = "Ron Spencer"
        flavorText = "\"Through the veil's rip spilled hundreds of minor kami, rushing over the battlefield like embers from a kicked campfire. Then they were gone.\"\n—*Great Battles of Kamigawa*"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a1519521-7f53-4f13-a104-daf52e8c7234.jpg?1783944148"
    }
}
