package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val TemptingContract = card("Tempting Contract") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep, each opponent may create a Treasure token. For each opponent who " +
        "does, you create a Treasure token."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val takers = collectFrom(Player.EachOpponent) {
                runCollecting({ Effects.May(it, prompt = "Create a Treasure token?") }) {
                    storePlayer()
                }
            }
            run(Effects.ForEachPlayer(takers.asPlayers, Effects.CreateTreasure()))
            run(Effects.CreateTreasure(takers.count))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "78"
        artist = "Tomas Duchek"
        flavorText = "\"Don't think of it as debt. Think of it as an investment in yourself.\"\n—Diriga, demon bursar"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/94ac96b6-5e67-43fb-ba65-fbcccb82bf1c.jpg?1783927582"
        ruling("2021-04-16", "Each opponent in turn order decides whether or not to create a Treasure token. They will each know the decisions of players before them. Those Treasure tokens are all created at the same time. Then you create your Treasure tokens all at the same time.")
    }
}
