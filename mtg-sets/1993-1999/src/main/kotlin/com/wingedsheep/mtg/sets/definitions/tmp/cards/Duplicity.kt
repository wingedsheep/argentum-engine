package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlChangeDirection
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode

val Duplicity = card("Duplicity") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, exile the top five cards of your library face down.\n" +
        "At the beginning of your upkeep, you may exile all cards from your hand face down. If you do, put " +
        "all other cards you own exiled with this enchantment into your hand.\n" +
        "At the beginning of your end step, discard a card.\n" +
        "When you lose control of this enchantment, put all cards exiled with this enchantment into their " +
        "owner's graveyard."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(5))
            exile(cards, faceDown = FaceDownMode.HIDDEN, linkToSource = true)
        }
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.Pipeline {
            val previous = gather(CardSource.FromLinkedExile())
            val mine = filter(previous, GameObjectFilter.Any.ownedByYou())
            val hand = gather(Zone.HAND)
            exile(hand, faceDown = FaceDownMode.HIDDEN, linkToSource = true)
            move(mine, CardDestination.ToZone(Zone.HAND), unlinkFromSource = true)
        })
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Patterns.Hand.discardCards(1)
    }

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.leaves(), Triggers.self.controlChanges(ControlChangeDirection.LOST))
        effect = Effects.Pipeline {
            val cards = gather(CardSource.FromLinkedExile())
            move(cards, CardDestination.ToZone(Zone.GRAVEYARD), unlinkFromSource = true)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Dan Frazier"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d529cb33-292d-40e3-8cfe-db5eeb0d711e.jpg?1783946657"
        ruling("2008-04-01", "For a time the last ability triggered when Duplicity left the battlefield. It has been restored to triggering when you lose control of Duplicity.")
        ruling("2008-04-01", "Taking control of another player’s Duplicity will trigger the ability that causes the cards they exiled to be put into their owner’s graveyard.")
        ruling("2004-10-04", "The cards are face down all the time. You can’t look at them. This applies even to cards from your hand that got swapped out. You have to remember what they were if you care.")
    }
}
