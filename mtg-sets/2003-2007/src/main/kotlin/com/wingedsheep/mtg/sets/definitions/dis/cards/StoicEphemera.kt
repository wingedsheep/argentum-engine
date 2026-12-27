package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val StoicEphemera = card("Stoic Ephemera") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 5
    toughness = 5
    oracleText = "Defender (This creature can't attack.)\n" +
        "Flying\n" +
        "When this creature blocks, sacrifice it at end of combat."

    keywords(Keyword.DEFENDER, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = SacrificeSelfEffect
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "19"
        artist = "Randy Gallegos"
        flavorText = "\"Life is fleeting, and so is death. Only the oath is eternal.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/6/066bff58-e7cd-4787-a2c1-1afd6ed1b4ff.jpg?1783943445"
    }
}
