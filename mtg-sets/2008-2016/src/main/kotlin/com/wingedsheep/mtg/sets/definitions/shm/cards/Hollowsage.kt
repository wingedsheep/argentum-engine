package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Hollowsage
 * {3}{B}
 * Creature — Merfolk Wizard
 * 2/2
 *
 * Whenever this creature becomes untapped, you may have target player discard a card.
 *
 * Canonical printing: Shadowmoor, the card's only real printing.
 */
val Hollowsage = card("Hollowsage") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Merfolk Wizard"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature becomes untapped, you may have target player discard a card."

    triggeredAbility {
        trigger = Triggers.self.becomesUntapped()
        optional = true
        val player = target(Targets.Player)
        effect = Patterns.Hand.discardCards(1, player)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "69"
        artist = "Lucio Parrillo"
        flavorText = "Dreams of dark nights to come are said to stir in the minds of scheming hollowsages."
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6618713-0573-44f6-82d9-dfc16dfef052.jpg?1783942754"
        ruling(
            "2008-05-01",
            "If Hollowsage becomes untapped during your untap step, the ability will trigger. However, since no player gets priority during the untap step, it waits to be put on the stack until your upkeep starts. At that time, all your \"beginning of upkeep\" triggers will also trigger. You can put them and Hollowsage's trigger on the stack in any order."
        )
    }
}
