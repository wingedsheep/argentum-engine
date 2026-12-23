package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IllusionsOfGrandeur = card("Illusions of Grandeur") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {2} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "When this enchantment enters, you gain 20 life.\n" +
        "When this enchantment leaves the battlefield, you lose 20 life."

    cumulativeUpkeep(ManaCost.parse("{2}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GainLife(20)
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.LoseLife(20, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Quinton Hoover"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/17eeeef2-2ced-42b8-a5e0-1095c9e13b02.jpg?1783947513"
        ruling("2004-10-04", "If a player takes control of this card away from you, you do not lose 20 life because the loss of 20 life is a separate ability. That player is now subject to the loss.")
    }
}
