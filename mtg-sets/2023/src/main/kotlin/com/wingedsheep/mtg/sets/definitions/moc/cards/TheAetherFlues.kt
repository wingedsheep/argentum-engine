package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder

val TheAetherFlues = card("The Aether Flues") {
    colorIdentity = ""
    typeLine = "Plane — Iquatana"
    oracleText = "When you planeswalk to The Aether Flues and at the beginning of your upkeep, you may sacrifice a creature. If you do, reveal cards from the top of your library until you reveal a creature card, put that card onto the battlefield, then shuffle all other cards revealed this way into your library.\nWhenever chaos ensues, you may put a creature card from your hand onto the battlefield."

    triggeredAbility {
        trigger = VariantTriggers.planeswalkTo()
        effect = Effects.MayPay(
            cost = Effects.SacrificeOwn(GameObjectFilter.Creature),
            then = Effects.Pipeline {
                val (creature, revealed) = gatherUntilMatch(GameObjectFilter.Creature)
                reveal(revealed)
                move(creature, CardDestination.ToZone(Zone.BATTLEFIELD))
                val rest = filter(revealed, GameObjectFilter.Noncreature)
                toLibraryBottom(rest, order = CardOrder.Preserve)
                run(Effects.ShuffleLibrary())
            }
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.MayPay(
            cost = Effects.SacrificeOwn(GameObjectFilter.Creature),
            then = Effects.Pipeline {
                val (creature, revealed) = gatherUntilMatch(GameObjectFilter.Creature)
                reveal(revealed)
                move(creature, CardDestination.ToZone(Zone.BATTLEFIELD))
                val rest = filter(revealed, GameObjectFilter.Noncreature)
                toLibraryBottom(rest, order = CardOrder.Preserve)
                run(Effects.ShuffleLibrary())
            }
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.May(Patterns.Hand.putFromHand(GameObjectFilter.Creature))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "139"
        artist = "Jason A. Engle"
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a22dfe5f-82cc-4d99-b454-82157ffd6a59.jpg?1783917227"
        ruling("2009-10-01", "A face-up plane card that's turned face down becomes a new object with no relation to its previous existence. In particular, it loses all counters it may have had.")
        ruling("2009-10-01", "If you use the first ability of The Aether Flues but there are no creatures in your library, you'll reveal your entire library then shuffle it.")
        ruling("2009-10-01", "If an ability of a plane refers to \"you,\" it's referring to whoever the plane's controller is at the time, not to the player that started the game with that plane card in their deck. Many abilities of plane cards affect all players, while many others affect only the planar controller, so read each ability carefully.")
        ruling("2009-10-01", "The first ability of The Aether Flues doesn't target a creature. You don't choose a creature to sacrifice until the ability resolves. Once you choose a creature to sacrifice, it's too late for players to respond.")
        ruling("2009-10-01", "The controller of a face-up plane card is the player designated as the \"planar controller.\" Normally, the planar controller is whoever the active player is. However, if the current planar controller would leave the game, instead the next player in turn order that wouldn't leave the game becomes the planar controller, then the old planar controller leaves the game. The new planar controller retains that designation until they leave the game or a different player becomes the active player, whichever comes first.")
        ruling("2009-10-01", "A plane card is treated as if its text box included \"When you roll {PW}, put this card on the bottom of its owner's planar deck face down, then move the top card of your planar deck off that planar deck and turn it face up.\" This is called the \"planeswalking ability.\"")
    }
}
