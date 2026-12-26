package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val CerebralVortex = card("Cerebral Vortex") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Instant"
    oracleText = "Target player draws two cards, then Cerebral Vortex deals damage to that player equal to the number of cards they've drawn this turn."

    spell {
        val player = target(Targets.Player)
        effect = Effects.DrawCards(2, player) then
            Effects.DealDamage(DynamicAmounts.cardsDrawnThisTurn(Player.TargetPlayer), player)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "107"
        artist = "Jeremy Jarvis"
        flavorText = "Izzet brains and Izzet boilers: contents under pressure."
        imageUri = "https://cards.scryfall.io/normal/front/7/7/779cdad3-9d90-4de1-8071-f772fb85142b.jpg"
    }
}
