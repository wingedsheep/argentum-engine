package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ClockworkFox = card("Clockwork Fox") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Fox"
    power = 3
    toughness = 2
    oracleText = "When this creature leaves the battlefield, you draw two cards and each opponent draws a card."

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.DrawCards(2) then Effects.DrawCards(1, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "308"
        artist = "Daniel Ljunggren"
        flavorText = "\"It might just be my greatest invention yet: A lovable pet that *decreases* the need for chores!\"\n—Jan Jansen"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8fbb37d7-7053-4b1f-b899-91695f88f7e0.jpg?1783922678"
    }
}
