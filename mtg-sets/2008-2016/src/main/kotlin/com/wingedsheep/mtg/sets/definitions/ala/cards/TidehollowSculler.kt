package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser

/**
 * Tidehollow Sculler — Shards of Alara #202 (canonical printing)
 * {W}{B} · Artifact Creature — Zombie · 2/2
 *
 * When this creature enters, target opponent reveals their hand and you choose a nonland card
 * from it. Exile that card.
 * When this creature leaves the battlefield, return the exiled card to its owner's hand.
 *
 * Two separate triggers, not an "exile until" duration (unlike Brain Maggot): the enter trigger
 * exiles the chosen card linked to the Sculler, and the leaves trigger returns whatever is linked.
 * If the Sculler leaves before the enter trigger resolves, the leaves trigger resolves first with
 * nothing linked, then the enter trigger exiles the card indefinitely (2021-03-19 ruling). A
 * Sculler that later re-enters is a new object whose link pile is cleared on entry.
 */
val TidehollowSculler = card("Tidehollow Sculler") {
    manaCost = "{W}{B}"
    colorIdentity = "WB"
    typeLine = "Artifact Creature — Zombie"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, target opponent reveals their hand and you choose a nonland " +
        "card from it. Exile that card.\n" +
        "When this creature leaves the battlefield, return the exiled card to its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            run(Effects.RevealHand(opponent))
            val opponentHand = gather(CardSource.FromZone(Zone.HAND, opponent.asPlayer))
            val chosen = chooseExactly(
                1,
                from = opponentHand,
                chooser = Chooser.Controller,
                filter = GameObjectFilter.Nonland,
                prompt = "Choose a nonland card to exile",
                selectedLabel = "Exile",
                alwaysPrompt = true,
                showAllCards = true,
            )
            exile(chosen, opponent.asPlayer, linkToSource = true)
        }
        description = "When this creature enters, target opponent reveals their hand and you choose a nonland " +
            "card from it. Exile that card."
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ReturnLinkedExileToHand()
        description = "When this creature leaves the battlefield, return the exiled card to its owner's hand."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "202"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1abecc77-07f2-43e4-8585-0a8199cdcf01.jpg?1792506121"
        ruling(
            "2021-03-19",
            "If Tidehollow Sculler leaves the battlefield before its first ability has resolved, its second " +
                "ability triggers. This ability does nothing when it resolves. Then its first ability resolves " +
                "and exiles the chosen card indefinitely."
        )
    }
}
