package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Singe-Mind Ogre
 * {2}{B}{R}
 * Creature — Ogre Mutant
 * 3/2
 * When this creature enters, target player reveals a card at random from their hand, then loses
 * life equal to that card's mana value.
 *
 * Canonical printing: Alara Reborn, the card's first printing.
 *
 * The Friendly Fire random-reveal shape: gather the targeted player's hand, pick one card at
 * random, reveal it (it stays in hand), then that player loses life equal to the one-card pile's
 * mana value. An empty hand reveals nothing and the pile sums to 0, so no life is lost; a land
 * or an {X} card counts as 0 as well.
 */
val SingeMindOgre = card("Singe-Mind Ogre") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Ogre Mutant"
    power = 3
    toughness = 2
    oracleText = "When this creature enters, target player reveals a card at random from their hand, " +
        "then loses life equal to that card's mana value."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, player = player.asPlayer))
            val revealed = chooseRandom(1, from = hand)
            reveal(revealed)
            run(Effects.LoseLife(DynamicAmounts.manaValueSumOf(revealed), player))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "45"
        artist = "Daarken"
        flavorText = "Even the balmgivers of Bant couldn't heal the incurables, but sharing their torment helped."
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab1564d7-43fe-4072-91a6-622713848b7e.jpg"
    }
}
