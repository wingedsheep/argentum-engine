package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DelusionsOfMediocrity = card("Delusions of Mediocrity") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, you gain 10 life.\n" +
        "When this enchantment leaves the battlefield, you lose 10 life."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GainLife(10)
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.LoseLife(10, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Jeff Laubenstein"
        flavorText = "When nothing but second best will do."
        imageUri = "https://cards.scryfall.io/normal/front/8/9/899088b3-4cdf-47c0-8c52-3c9f55c086c4.jpg?1783946247"
    }
}
