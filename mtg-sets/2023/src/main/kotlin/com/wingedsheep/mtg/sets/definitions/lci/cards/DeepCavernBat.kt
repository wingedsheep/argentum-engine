package com.wingedsheep.mtg.sets.definitions.lci.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser

/**
 * Deep-Cavern Bat
 * {1}{B}
 * Creature — Bat
 * 1/1
 *
 * Flying, lifelink
 * When this creature enters, look at target opponent's hand. You may exile a
 * nonland card from it until this creature leaves the battlefield.
 *
 * The exile is a duration ([Effects.MoveUntilSourceLeaves]): the card goes back to its owner's hand
 * the moment the bat leaves, without using the stack.
 *
 * The exile half is gated on the bat still being on the battlefield. "…until this creature leaves
 * the battlefield" is a duration, so a bat that is already gone when the trigger resolves has no
 * duration left to exile for: you still look at the hand, but you exile nothing (the 2023-11-10
 * ruling below). The gate keeps the "you may exile" prompt from being offered for a bat that can no
 * longer hold anything.
 */
val DeepCavernBat = card("Deep-Cavern Bat") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Bat"
    power = 1
    toughness = 1
    oracleText = "Flying, lifelink\n" +
        "When this creature enters, look at target opponent's hand. You may exile a " +
        "nonland card from it until this creature leaves the battlefield."

    keywords(Keyword.FLYING, Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val opponent = target(Targets.Opponent)
        effect = Effects.LookAtHand(opponent) then
            Effects.If(
                condition = Conditions.SourceInZone(Zone.BATTLEFIELD),
                then = Effects.Pipeline {
                    val opponentHand = gather(CardSource.FromZone(Zone.HAND, opponent.asPlayer))
                    val exiledCard = chooseUpTo(
                        1,
                        from = opponentHand,
                        chooser = Chooser.Controller,
                        filter = GameObjectFilter.Nonland,
                        prompt = "You may exile a nonland card from target opponent's hand",
                        showAllCards = true,
                        alwaysPrompt = true
                    )
                    run(Effects.MoveUntilSourceLeaves(exiledCard.asTarget, Zone.EXILE))
                }
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "102"
        artist = "Campbell White"
        flavorText = "The first shriek locates the prey. The second immobilizes it."
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69c68c95-b788-43b1-9f22-1b22c5a00b25.jpg?1699044121"
        ruling("2023-11-10", "If Deep-Cavern Bat leaves the battlefield before its last ability resolves, you'll still look at the target opponent's hand, but you won't exile any cards from it.")
    }
}
