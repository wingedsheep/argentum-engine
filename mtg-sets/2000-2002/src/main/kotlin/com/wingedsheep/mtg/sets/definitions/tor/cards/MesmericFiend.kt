package com.wingedsheep.mtg.sets.definitions.tor.cards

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
 * Mesmeric Fiend — Torment #69
 * {1}{B} · Creature — Nightmare Horror · 1/1
 *
 * When this creature enters, target opponent reveals their hand and you choose a nonland card from
 * it. Exile that card.
 * When this creature leaves the battlefield, return the exiled card to its owner's hand.
 *
 * Two separate linked triggers (CR 607.2a), not an "until" duration (CR 610.3): if Mesmeric Fiend
 * leaves before the first resolves, the second finds nothing and the chosen card stays exiled for
 * good. A hand with no nonland card is still revealed.
 */
val MesmericFiend = card("Mesmeric Fiend") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Nightmare Horror"
    power = 1
    toughness = 1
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
        rarity = Rarity.COMMON
        collectorNumber = "69"
        artist = "Dana Knutson"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6edd4ea-c587-4d93-a675-4cdec3e0b1ca.jpg?1783945155"
        ruling(
            "2018-03-16",
            "If Mesmeric Fiend leaves the battlefield before its first ability has resolved, its second " +
                "ability will trigger and do nothing. Then its first ability will resolve and exile a " +
                "nonland card from the target opponent's hand indefinitely."
        )
    }
}
