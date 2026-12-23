package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val DredgeTheMire = card("Dredge the Mire") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Each opponent chooses a creature card in their graveyard. Put those cards onto the battlefield " +
        "under your control."

    spell {
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.EachOpponent) {
                val creatures = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature)
                chooseExactly(1, creatures, prompt = "Choose a creature card to return under the caster's control")
            }
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Lie Setiawan"
        flavorText = "Fortunately, the reanimation spell just missed the long-dead colony of dung scorpions."
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f57b4b40-bd46-4859-89f0-fa0bd04cc6e9.jpg?1783931216"
        ruling("2020-04-17", "In a multiplayer game, if a player leaves the game, all cards that player owns leave as well. If you leave the game, any permanents you control from Dredge the Mire are exiled.")
        ruling("2020-04-17", "As Dredge the Mire resolves, first the next opponent in turn order (or, if it’s an opponent’s turn, the opponent whose turn it is) chooses a creature card in their graveyard, then each other opponent in turn order does the same knowing the choices made before them. Then all the chosen cards are returned at the same time.")
    }
}
