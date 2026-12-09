package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Hallowed Burial
 * {3}{W}{W}
 * Sorcery
 *
 * Put all creatures on the bottom of their owners' libraries.
 *
 * Terminus's shape without the miracle: one pass per owner, active player first, each putting
 * the creatures they own on the bottom of their library in an order they choose.
 */
val HallowedBurial = card("Hallowed Burial") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Put all creatures on the bottom of their owners' libraries."

    spell {
        effect = Effects.ForEachPlayer(
            Player.ActivePlayerFirst,
            Effects.Pipeline(
                descriptionOverride = "put all creatures on the bottom of their owners' libraries"
            ) {
                val owned = gather(CardSource.BattlefieldMatching(GameObjectFilter.Creature.ownedByYou()))
                toLibraryBottom(owned, order = CardOrder.OwnerChooses)
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Dave Kendall"
        flavorText = "\"I'd rather hear the screams of battle than the quiet that follows.\"\n—Talara, elvish safewright"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c42fad4b-caeb-4aa2-9586-cb26bdec56cd.jpg?1783942694"
        ruling("2008-08-01", "All creatures leave the battlefield simultaneously. They're not destroyed; they're just put on the bottom of their owners' libraries. This includes token creatures, though they'll cease to exist as soon as Hallowed Burial finishes resolving.")
        ruling("2008-08-01", "Each player chooses the relative order of the cards they are putting on the bottom of their library, regardless of who controlled them while they were on the battlefield. Players don't reveal this order to other players.")
    }
}
