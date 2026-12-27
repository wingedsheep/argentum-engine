package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TorchDrake = card("Torch Drake") {
    manaCost = "{3}{U}"
    colorIdentity = "UR"
    typeLine = "Creature — Drake"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "{1}{R}: This creature gets +1/+0 until end of turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{1}{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "38"
        artist = "Daren Bader"
        flavorText = "\"Drakes? Bah! Things that breathe don't interest me. It breathes *fire*, you say? Well, that's a different story!\"\n—Zataz, Izzet clockwork artificer"
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0beff896-df7a-42b3-aaca-0b9ca1b8cf0c.jpg"
    }
}
