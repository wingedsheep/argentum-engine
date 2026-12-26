package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThresherBeast = card("Thresher Beast") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 4
    toughness = 4
    oracleText = "Whenever this creature becomes blocked, defending player sacrifices a land of their choice."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Effects.Sacrifice(
            GameObjectFilter.Land,
            target = EffectTarget.PlayerRef(Player.DefendingPlayer)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "128"
        artist = "Jeff Easley"
        flavorText = "It destroys everything in its path, including the path itself."
        imageUri = "https://cards.scryfall.io/normal/front/5/7/57996732-c9e4-4271-9d5f-2a8c77f8d177.jpg?1783945769"
    }
}
