package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MoveType

/**
 * Splitting Headache
 * {3}{B}
 * Sorcery
 * Choose one —
 * • Target player discards two cards.
 * • Target player reveals their hand. You choose a card from it. That player discards that card.
 *
 * Mode one is Mind Rot (the targeted player chooses); mode two is Nightmare Void (the caster chooses
 * from the revealed hand).
 */
val SplittingHeadache = card("Splitting Headache") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Target player discards two cards.\n" +
        "• Target player reveals their hand. You choose a card from it. That player discards that card."

    spell {
        modal(chooseCount = 1) {
            mode("Target player discards two cards") {
                val player = target(Targets.Player)
                effect = Patterns.Hand.discardCards(2, player)
            }
            mode("Target player reveals their hand; you choose a card for them to discard") {
                val player = target(Targets.Player)
                effect = Effects.Pipeline {
                    val hand = gather(CardSource.FromZone(Zone.HAND, player.asPlayer), revealed = true)
                    val discarded = chooseExactly(1, hand, prompt = "Choose a card for that player to discard")
                    move(discarded, CardDestination.ToZone(Zone.GRAVEYARD, player.asPlayer),
                        moveType = MoveType.Discard)
                }
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "79"
        artist = "Thomas Denmark"
        flavorText = "All faeries delve for dreams. But not all wait for their victims to fall asleep."
        imageUri = "https://cards.scryfall.io/normal/front/1/6/168d790f-9163-498c-b96d-fdeb2070bda0.jpg?1783942751"
    }
}
