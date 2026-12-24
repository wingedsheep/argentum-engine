package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OrzhovGuildmage = card("Orzhov Guildmage") {
    manaCost = "{W/B}{W/B}"
    colorIdentity = "WB"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "{2}{W}: Target player gains 1 life.\n" +
        "{2}{B}: Each player loses 1 life."

    activatedAbility {
        cost = Costs.Mana("{2}{W}")
        val t = target(Targets.Player)
        effect = Effects.GainLife(1, t)
    }

    activatedAbility {
        cost = Costs.Mana("{2}{B}")
        effect = Effects.ForEachPlayer(Player.Each, Effects.LoseLife(1, EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "147"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e2ae5b4-2caf-4992-b2c2-64f00e9e567a.jpg?1783943464"
    }
}
