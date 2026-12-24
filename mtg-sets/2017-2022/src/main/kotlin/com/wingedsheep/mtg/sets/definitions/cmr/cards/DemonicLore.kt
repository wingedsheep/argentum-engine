package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DemonicLore = card("Demonic Lore") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, draw three cards.\n" +
        "At the beginning of your end step, you lose 2 life for each card in your hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(3)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.LoseLife(DynamicAmounts.cardsInYourHand() * 2, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "118"
        artist = "Mila Pesic"
        flavorText = "\"The greatest works of literature leave the reader forever altered.\"\n—Nevinyrral, Urborg tyrant"
        imageUri = "https://cards.scryfall.io/normal/front/4/7/47733f20-f7b2-4a01-b429-0ec49b230fd9.jpg?1783928841"
    }
}
