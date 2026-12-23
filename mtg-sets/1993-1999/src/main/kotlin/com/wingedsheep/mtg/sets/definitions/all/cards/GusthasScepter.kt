package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlChangeDirection
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode

val GusthasScepter = card("Gustha's Scepter") {
    manaCost = "{0}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Exile a card from your hand face down. You may look at it for as long as it remains exiled.\n" +
        "{T}: Return a card you own exiled with this artifact to your hand.\n" +
        "When you lose control of this artifact, put all cards exiled with this artifact into their " +
        "owner's graveyard."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND))
            val card = chooseExactly(1, from = hand, prompt = "Exile a card face down.")
            move(
                card, CardDestination.ToZone(Zone.EXILE), faceDown = FaceDownMode.HIDDEN,
                linkToSource = true, lookableInExile = true
            )
        }
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val cards = gather(CardSource.FromLinkedExile())
            val chosen = chooseExactly(
                1, from = cards, filter = GameObjectFilter.Any.ownedByYou(),
                prompt = "Return a card you own to your hand."
            )
            toHand(chosen)
        }
    }

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.leaves(), Triggers.self.controlChanges(ControlChangeDirection.LOST))
        effect = Effects.Pipeline { toGraveyard(gather(CardSource.FromLinkedExile())) }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "120"
        artist = "Sandra Everingham"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/797c84fa-3704-4fec-bd72-468d6415ae70.jpg?1783947163"
        ruling("2004-10-04", "The last ability will trigger when a different player gains control of Gustha’s Scepter, as well as when Gustha’s Scepter leaves the battlefield.")
    }
}
