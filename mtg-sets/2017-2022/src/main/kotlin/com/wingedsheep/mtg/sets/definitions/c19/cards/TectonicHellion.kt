package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val TectonicHellion = card("Tectonic Hellion") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Hellion"
    power = 8
    toughness = 5
    oracleText = "Haste\n" +
        "Whenever this creature attacks, each player who controls the most lands sacrifices two lands of " +
        "their choice."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val leaders = filter(Player.ActivePlayerFirst, Conditions.PlayerControlsMostPermanents(Player.You, GameObjectFilter.Land))
            val chosen = collectFrom(leaders.asPlayers) {
                val lands = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Land))
                chooseExactly(2, lands, prompt = "Choose two lands to sacrifice", useTargetingUI = true)
            }
            sacrifice(chosen)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Piotr Dura"
        flavorText = "Hellions measure their meals in mountains."
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b86be51-1b0b-49d0-917c-508f12c85c17.jpg?1783932804"
        ruling("2019-08-23", "The player or players who will sacrifice lands is determined only as Tectonic Hellion’s triggered ability begins to resolve.")
        ruling("2019-08-23", "If more than one player will sacrifice lands as Tectonic Hellion’s triggered ability resolves, first the player whose turn it is chooses two lands they control (if they control the most lands), then each other player in turn order does the same if they control the most lands, knowing the choices made before them. Then all the chosen lands are sacrificed at the same time.")
        ruling("2019-08-23", "If more than one player controls the most lands, each of those players sacrifices two lands. If everyone controls the same number of lands, everyone sacrifices two lands.")
    }
}
