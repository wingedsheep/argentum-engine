package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser

/**
 * Agonizing Memories
 * {2}{B}{B}
 * Sorcery
 * Look at target player's hand and choose two cards from it. Put them on top of that
 * player's library in any order.
 *
 * "Look at" (not "reveal"): the hand is shown only to the caster during the choice, as with
 * Seer's Vision. The caster chooses the order of the two cards on top of the library.
 */
val AgonizingMemories = card("Agonizing Memories") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Look at target player's hand and choose two cards from it. " +
        "Put them on top of that player's library in any order."

    spell {
        val targetPlayer = target(Targets.Player)
        effect = Effects.Pipeline {
            val targetHand = gather(CardSource.FromZone(Zone.HAND, targetPlayer.asPlayer))
            val chosen = chooseExactly(
                2,
                from = targetHand,
                chooser = Chooser.Controller,
                prompt = "Choose two cards to put on top of that player's library",
                selectedLabel = "Put on top",
                alwaysPrompt = true,
                showAllCards = true
            )
            toLibraryTop(chosen, targetPlayer.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "60"
        artist = "Mike Dringenberg"
        flavorText = "\"An innocent man died because of my anger. That knowledge will haunt me for all eternity.\"\n—Karn, silver golem"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be277367-a58e-429e-af1b-58163becf861.jpg?1783946737"
    }
}
