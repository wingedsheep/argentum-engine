package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SkulkingFugitive = card("Skulking Fugitive") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror Mercenary"
    power = 3
    toughness = 4
    oracleText = "When this creature becomes the target of a spell or ability, sacrifice it."

    triggeredAbility {
        trigger = Triggers.self.becomesTarget()
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "161"
        artist = "Scott M. Fischer"
        flavorText = "In the Cateran guild, being caught is a capital offense."
        imageUri = "https://cards.scryfall.io/normal/front/1/7/175ed19c-9635-45ee-bb2c-32b96270a246.jpg?1783945946"
    }
}
