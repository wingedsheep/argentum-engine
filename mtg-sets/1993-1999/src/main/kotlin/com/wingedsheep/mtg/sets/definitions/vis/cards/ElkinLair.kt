package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val ElkinLair = card("Elkin Lair") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "World Enchantment"
    oracleText = "At the beginning of each player's upkeep, that player exiles a card at random from their hand. " +
        "The player may play that card this turn. At the beginning of the next end step, if the player " +
        "hasn't played the card, they put it into their graveyard."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.TriggeringPlayer))
            val card = chooseRandom(1, from = hand)
            ifNotEmpty(card) {
                exile(card, owner = Player.TriggeringPlayer)
                run(Effects.GrantMayPlayFromExile(card, ownerControls = true))
                run(Effects.CreateDelayedTrigger(
                    step = Step.END,
                    carry = listOf(card),
                    effect = Effects.Pipeline {
                        val unplayed = filter(card, GameObjectFilter.Any.currentlyIn(Zone.EXILE))
                        toGraveyard(unplayed, player = Player.OwnerOf("it", card.asTarget))
                    }
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "78"
        artist = "Jerry Tiritilli"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bcb625ba-3718-4988-962c-bf2e11eb4c16.jpg?1783946989"
        ruling("2008-10-01", "This has the supertype world. When a world permanent enters, any world permanents that were already on the battlefield are put into their owners' graveyards. This is a state-based action called the \"world rule.\" The new world permanent stays on the battlefield. If two world permanents enter at the same time, they're both put into their owners' graveyards.")
        ruling("2006-02-01", "You can play the card this turn, not just during the resolution of the ability.")
    }
}
