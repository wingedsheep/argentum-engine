package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FlameRift = card("Flame Rift") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Flame Rift deals 4 damage to each player."

    spell {
        effect = Effects.ForEachPlayer(Player.Each, Effects.DealDamage(4, EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "80"
        artist = "Ben Thompson"
        flavorText = "Crovax hungered for power, and the stronghold devoured the sky."
        imageUri = "https://cards.scryfall.io/normal/front/7/7/7717eeb9-c457-4a65-93a0-e91c7f6a1970.jpg?1783945821"
    }
}
