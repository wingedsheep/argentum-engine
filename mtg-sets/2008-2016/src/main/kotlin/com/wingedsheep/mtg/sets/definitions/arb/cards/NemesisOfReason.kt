package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Nemesis of Reason
 * {3}{U}{B}
 * Creature — Leviathan Horror
 * 3/7
 * Whenever this creature attacks, defending player mills ten cards.
 */
val NemesisOfReason = card("Nemesis of Reason") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Creature — Leviathan Horror"
    power = 3
    toughness = 7
    oracleText = "Whenever this creature attacks, defending player mills ten cards."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Library.mill(10, EffectTarget.PlayerRef(Player.DefendingPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Mark Tedin"
        flavorText = "Words describing it fail. Pages relating it shrivel. Tales recounting it end."
        imageUri = "https://cards.scryfall.io/normal/front/1/0/105176cc-26b0-42a8-8913-5540f54656f7.jpg"
    }
}
