package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser

/**
 * Thrull Surgeon
 * {1}{B}
 * Creature — Thrull
 * 1/1
 *
 * {1}{B}, Sacrifice this creature: Look at target player's hand and choose a card from it.
 * That player discards that card. Activate only as a sorcery.
 *
 * Seer's Vision's look-choose-discard pipeline behind a mana + sacrifice-self cost.
 */
val ThrullSurgeon = card("Thrull Surgeon") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Thrull"
    power = 1
    toughness = 1
    oracleText = "{1}{B}, Sacrifice this creature: Look at target player's hand and choose a card from it. " +
        "That player discards that card. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.SacrificeSelf)
        timing = TimingRule.SorcerySpeed
        val targetPlayer = target(Targets.Player)
        effect = Effects.Pipeline {
            // Look at target player's hand.
            val targetHand = gather(CardSource.FromZone(Zone.HAND, targetPlayer.asPlayer))
            // You choose a card from it.
            val toDiscard = chooseExactly(
                1,
                from = targetHand,
                chooser = Chooser.Controller,
                prompt = "Choose a card for that player to discard",
                alwaysPrompt = true,
                showAllCards = true
            )
            // That player discards that card.
            discard(toDiscard, targetPlayer.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "76"
        artist = "rk post"
        flavorText = "\"Just take a little off the top.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6e89bf1-42c9-4829-a565-78cac632810b.jpg?1783946514"
    }
}
