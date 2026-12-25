package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BadgeyMaliciousGlitch = card("Badgey, Malicious Glitch") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Artifact Creature — Illusion Horror"
    power = 4
    toughness = 3
    oracleText = "Whenever Badgey becomes tapped, each opponent loses 1 life and you gain 1 life."

    triggeredAbility {
        trigger = Triggers.self.becomesTapped()
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "152"
        artist = "Carlos C Diaz"
        flavorText = "\"Can I teach you a lesson?\""
        imageUri = "https://cards.scryfall.io/normal/front/2/9/294e0651-99b4-4792-8ee8-107e7484117d.jpg?1786005602"
    }
}
