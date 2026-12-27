package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val AzraBladeseeker = card("Azra Bladeseeker") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Azra Warrior"
    power = 3
    toughness = 2
    oracleText = "When this creature enters, each player on your team may discard a card, then each player who discarded a card this way draws a card."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val team = filter(Player.ActivePlayerFirst, Conditions.Not(Conditions.PlayerIsOpponentOf(Player.You, Player.ControllerOfSource)))
            val discarded = collectFrom(team.asPlayers) {
                chooseUpTo(1, gather(Zone.HAND), prompt = "You may discard a card to draw a card")
            }
            discard(discarded)
            forEachPlayer(team.asPlayers) {
                run(Effects.If(whenMatches(discarded, GameObjectFilter.Any.ownedByYou()), Effects.DrawCards(1)))
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "55"
        artist = "Joe Slucher"
        flavorText = "\"Never get too attached to a weapon. You must allow a better one to find its way to you.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dc5ade73-12bc-46da-8dd4-3d4468858934.jpg?1783934859"
        ruling("2018-06-08", "The choice of whether to discard a card is made by each player on your team individually. You don’t need to all make the same choice.")
    }
}
