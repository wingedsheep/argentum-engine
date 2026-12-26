package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PsychicTheft = card("Psychic Theft") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Target player reveals their hand. You choose an instant or sorcery card from it and exile that " +
        "card. You may cast that card for as long as it remains exiled. At the beginning of the next end " +
        "step, if you haven't cast the card, return it to its owner's hand."

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            run(Effects.RevealHand(t))
            val hand = gather(Zone.HAND, t.asPlayer)
            val chosen = chooseExactly(
                1, from = hand, filter = GameObjectFilter.InstantOrSorcery,
                chooser = Chooser.Controller, showAllCards = true, alwaysPrompt = true,
                prompt = "Choose an instant or sorcery card to exile"
            )
            val exiled = moveTracked(chosen, CardDestination.ToZone(Zone.EXILE))
            run(Effects.GrantMayPlayFromExile(
                from = exiled, expiry = MayPlayExpiry.Permanent, nonLandOnly = true
            ))
            run(Effects.ForEachInCollection(exiled, Effects.CreateDelayedTrigger(
                step = Step.END,
                effect = Effects.Move(EffectTarget.IterationEntity, Zone.HAND, fromZone = Zone.EXILE)
            )))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Don Hazeltine"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6f86c92-c19e-4f2c-96d3-d3b05623cb00.jpg?1783945791"
        ruling("2014-02-01", "If you target yourself with this spell, you must reveal your entire hand to the other players just as any other player would.")
        ruling("2004-10-04", "The card is revealed to all players while it is exiled.")
        ruling("2004-10-04", "You can cast the instant or sorcery during the End step after you put the “at the beginning of the end step” trigger on the stack, as long as you do so before that trigger resolves.")
        ruling("2004-10-04", "The card may only be cast once. Once it is announced and put on the stack, the card is no longer exiled and the effect of Psychic Theft ends.")
    }
}
