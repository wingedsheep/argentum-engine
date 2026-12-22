package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JujuBubble = card("Juju Bubble") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "When you play a card, sacrifice this artifact.\n" +
        "{2}: You gain 1 life."

    cumulativeUpkeep(ManaCost.parse("{1}"))

    triggeredAbility {
        trigger = Triggers.you.casts()
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.playsLand()
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.GainLife(1)
        description = "{2}: You gain 1 life."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "147"
        artist = "Donato Giancola"
        flavorText = "\"If my heart had a lid, I would lift it and show you my joy.\"\n—From Suq'Ata wedding ceremony"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a5fa8208-7d65-4f8f-b07e-f5c3a66e1143.jpg?1783946974"
        ruling("2004-10-04", "It does not matter if the card is played from your hand or from somewhere else.")
    }
}
