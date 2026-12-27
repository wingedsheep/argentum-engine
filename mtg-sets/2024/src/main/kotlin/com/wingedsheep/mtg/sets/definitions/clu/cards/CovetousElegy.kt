package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val CovetousElegy = card("Covetous Elegy") {
    manaCost = "{4}{W}{B}"
    colorIdentity = "BW"
    typeLine = "Sorcery"
    oracleText = "Each player chooses up to two creatures they control, then sacrifices the rest. Then you create a tapped Treasure token for each creature your opponents control."

    spell {
        effect = Effects.Pipeline {
            val sacrifices = collectFrom(Player.ActivePlayerFirst) {
                val creatures = gather(GameObjectFilter.Creature.youControl())
                val (_, rest) = chooseUpToSplit(2, creatures, prompt = "Choose up to two creatures to keep")
                rest
            }
            sacrifice(sacrifices)
            run(Effects.CreateTreasure(
                DynamicAmounts.battlefield(Player.EachOpponent, GameObjectFilter.Creature).count(), tapped = true
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Deruchenko Alexander"
        flavorText = "Wealthier than ever thanks to exorbitant interest on wartime loans, the Orzhov only grew hungrier for more."
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8f1f5e8-c1bf-405f-b8e3-655d5558e18d.jpg?1783912575"
        ruling("2024-02-02", "Players may choose fewer than two creatures even if they control two or more creatures.")
        ruling("2024-02-02", "Starting with the player whose turn it is, each player in turn order chooses up to two creatures they control, then all of the creatures not chosen by any player are sacrificed at the same time. Players get to know the choices made by players who chose before them.")
    }
}
