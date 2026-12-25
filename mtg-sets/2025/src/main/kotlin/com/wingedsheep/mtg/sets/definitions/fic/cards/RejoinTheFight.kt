package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val RejoinTheFight = card("Rejoin the Fight") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Mill three cards. Then starting with the next opponent in turn order, each opponent chooses a " +
        "creature card in your graveyard that hasn't been chosen. Return each card chosen this way to the " +
        "battlefield under your control."

    spell {
        effect = Effects.Pipeline {
            mill(3)
            val cards = gather(Zone.GRAVEYARD, Player.You, GameObjectFilter.Creature)
            val chosen = forEachPlayerAccumulating(Player.EachOpponent) { alreadyChosen ->
                chooseExactly(1, exclude(cards, alreadyChosen), prompt = "Choose a creature to return")
            }
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "YASUNARI HIRASAKA"
        flavorText = "\"I have to fight... to protect the people I love, and to make the world a safe place for new lives!\""
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3140950-1ce2-41b8-91f9-da53bfbee963.jpg?1783906358"
    }
}
