package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Temple Bell
 * {3}
 * Artifact
 * {T}: Each player draws a card.
 */
val TempleBell = card("Temple Bell") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Each player draws a card."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.DrawCards(1, EffectTarget.PlayerRef(Player.Each))
        description = "Each player draws a card"
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "217"
        artist = "Mark Tedin"
        flavorText = "Enlightenment is not gained by striking the bell or hearing its toll. It's found in the silence that follows."
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c99cde3-8ba5-44bf-bbaa-1a12c6cac925.jpg?1783941788"
    }
}
