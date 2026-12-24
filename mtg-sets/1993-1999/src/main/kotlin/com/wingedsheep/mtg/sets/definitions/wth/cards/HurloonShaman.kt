package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HurloonShaman = card("Hurloon Shaman") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Minotaur Shaman"
    power = 2
    toughness = 3
    oracleText = "When this creature dies, each player sacrifices a land of their choice."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Sacrifice(GameObjectFilter.Land, 1, EffectTarget.PlayerRef(Player.Each))
        description = "When this creature dies, each player sacrifices a land of their choice."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "108"
        artist = "Scott M. Fischer"
        flavorText = "\"I believe it when they say they're connected to the land—looks like somebody plowed her face.\"\n—Tahngarth of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/70a359c9-1889-426d-acaf-074cfd9f274d.jpg?1783946725"
    }
}
