package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity

/**
 * Grixis Slavedriver
 * {5}{B}
 * Creature — Zombie Giant
 * 4/4
 * When this creature leaves the battlefield, create a 2/2 black Zombie creature token.
 * Unearth {3}{B}
 *
 * The leaves trigger also fires when unearth exiles it at end of turn.
 */
val GrixisSlavedriver = card("Grixis Slavedriver") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Giant"
    power = 4
    toughness = 4
    oracleText = "When this creature leaves the battlefield, create a 2/2 black Zombie creature token.\n" +
        "Unearth {3}{B} ({3}{B}: Return this card from your graveyard to the battlefield. It gains " +
        "haste. Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.CreateToken(
            power = 2,
            toughness = 2,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Zombie"),
            imageUri = "https://cards.scryfall.io/normal/front/1/5/15f1f43a-cbdb-4d1b-a254-dadcb2469784.jpg?1783937418"
        )
    }

    unearth("{3}{B}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "46"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85e4851f-35aa-47c3-94b2-cdc166f9036f.jpg?1783942484"
    }
}
