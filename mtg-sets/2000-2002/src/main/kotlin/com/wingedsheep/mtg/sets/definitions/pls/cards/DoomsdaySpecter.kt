package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DoomsdaySpecter = card("Doomsday Specter") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Creature — Specter"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "When this creature enters, return a blue or black creature you control to its owner's hand.\n" +
        "Whenever this creature deals combat damage to a player, look at that player's hand and choose a " +
        "card from it. The player discards that card."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val candidates = gather(
                filter = GameObjectFilter.Creature.withAnyColor(Color.BLUE, Color.BLACK),
                player = Player.You
            )
            val returned = chooseExactly(
                1, from = candidates,
                prompt = "Return a blue or black creature you control to its owner's hand",
                useTargetingUI = true
            )
            toHand(returned)
        }
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            run(Effects.LookAtHand(EffectTarget.PlayerRef(Player.TriggeringPlayer)))
            val hand = gather(Zone.HAND, Player.TriggeringPlayer)
            val chosen = chooseExactly(1, from = hand, prompt = "Choose a card to discard")
            discard(chosen, Player.TriggeringPlayer)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "103"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85206cc1-5484-40c6-b11d-b8d6fad4fc5c.jpg?1783945608"
        ruling("2004-10-04", "You choose the creature to return on resolution of the triggered ability. This is not targeted.")
    }
}
