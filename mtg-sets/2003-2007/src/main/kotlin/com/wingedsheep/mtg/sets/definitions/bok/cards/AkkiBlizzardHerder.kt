package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AkkiBlizzardHerder = card("Akki Blizzard-Herder") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Shaman"
    power = 1
    toughness = 1
    oracleText = "When this creature dies, each player sacrifices a land of their choice."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Sacrifice(GameObjectFilter.Land, 1, EffectTarget.PlayerRef(Player.Each))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "91"
        artist = "Pete Venters"
        flavorText = "\"It remains unclear whether the akki shamans could in fact create storms or simply predicted them.\"\n—*The History of Kamigawa*"
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7ce1ee90-67d1-4e83-ae1e-3bd71069aae4.jpg?1783944193"
    }
}
