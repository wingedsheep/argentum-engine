package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.inCollection
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.references.SeatDirection

val GrenzosRebuttal = card("Grenzo's Rebuttal") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Create a 4/4 red Ogre creature token. Starting with you, each player chooses an artifact, a creature, and a land from among the permanents controlled by the player to their left. Destroy each permanent chosen this way."

    spell {
        effect = Effects.CreateToken(
            power = 4, toughness = 4,
            colors = setOf(Color.RED), creatureTypes = setOf("Ogre")
        ) then Effects.Pipeline {
            val victims = collectFrom(Player.EachStartingWithYou) {
                val left = Player.Neighbor(SeatDirection.LEFT)
                val artifact = chooseExactly(1, gather(GameObjectFilter.Artifact, player = left), prompt = "Choose an artifact")
                val creature = chooseExactly(1, gather(GameObjectFilter.Creature, player = left), prompt = "Choose a creature")
                val land = chooseExactly(1, gather(GameObjectFilter.Land, player = left), prompt = "Choose a land")
                gather(GameObjectFilter.Any.inCollection(artifact) or
                    GameObjectFilter.Any.inCollection(creature) or
                    GameObjectFilter.Any.inCollection(land))
            }
            destroy(victims)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b798ace-18e4-45fb-98ae-69528f7b5a2f.jpg?1783939375"
        ruling("2014-05-29", "The choices are made in turn order starting with you. However, all chosen permanents are destroyed simultaneously.")
        ruling("2014-05-29", "None of the chosen permanents are targeted. A player can choose a creature with protection from red, for example.")
        ruling("2014-05-29", "If a permanent has more than one of the listed types, it can be chosen for any of them. For example, if the player to your left controls an artifact creature, you could choose it as the creature, the artifact, or both.")
        ruling("2014-05-29", "The player on your right can choose the Ogre that Grenzo’s Rebuttal creates.")
    }
}
