package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Hunted Wumpus
 * {3}{G}
 * Creature — Beast
 * 6/6
 * When this creature enters, each other player may put a creature card from their hand onto the
 * battlefield.
 *
 * Each other player, in turn, picks up to one creature card from their own hand; inside
 * [Effects.ForEachPlayer] `Player.You` is the iterated player, so the card enters under their control.
 */
val HuntedWumpus = card("Hunted Wumpus") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 6
    toughness = 6
    oracleText = "When this creature enters, each other player may put a creature card from their hand onto the battlefield."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachPlayer(
            Player.EachOtherPlayer,
            Patterns.Hand.putFromHand(
                filter = GameObjectFilter.Creature,
                prompt = "You may put a creature card from your hand onto the battlefield"
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "253"
        artist = "Brian Snõddy"
        flavorText = "Just one can feed a dozen people for a month."
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b21c8b2d-ef0f-4839-acfc-20fd248c62cf.jpg?1783945924"
    }
}
