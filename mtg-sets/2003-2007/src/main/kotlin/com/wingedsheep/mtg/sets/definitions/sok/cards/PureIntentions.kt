package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ZoneChangeCause
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PureIntentions = card("Pure Intentions") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant — Arcane"
    oracleText = "Whenever a spell or ability an opponent controls causes you to discard cards this turn, return those cards from your graveyard to your hand.\n" +
        "When a spell or ability an opponent controls causes you to discard this card, return this card from your graveyard to your hand at the beginning of the next end step."

    spell {
        effect = Effects.CreateDelayedTrigger(
            trigger = Triggers.you.discards(batch = true, cause = ZoneChangeCause.DiscardedByOpponentEffect),
            effect = Effects.Pipeline {
                toHand(filter(triggerCaptured, GameObjectFilter.Any.currentlyIn(Zone.GRAVEYARD)))
            }
        )
    }

    triggeredAbility {
        trigger = Triggers.self.isDiscarded(cause = ZoneChangeCause.DiscardedByOpponentEffect)
        effect = Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = Effects.Move(EffectTarget.Self, Zone.HAND, fromZone = Zone.GRAVEYARD)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b231d818-df57-4e2d-9603-babe0c2c4568.jpg?1783944167"
        ruling("2005-06-01", "Discarding Pure Intentions to your own spell or ability doesn't trigger its abilities.")
        ruling("2005-06-01", "The first part of Pure Intentions is the effect of casting Pure Intentions. The second part is a triggered ability that triggers whenever an opponent's spell or ability causes a player to discard Pure Intentions.")
        ruling("2005-06-01", "Neither part cares who decides which card to discard — only the controller of the spell or ability matters.")
        ruling("2005-06-01", "If a spell or ability an opponent controls causes a player to discard multiple cards, such as Waking Nightmare or Three Tragedies, Pure Intentions doesn't return to hand until its triggered ability has resolved. A player can't discard the same Pure Intentions twice for the same discard effect.")
    }
}
