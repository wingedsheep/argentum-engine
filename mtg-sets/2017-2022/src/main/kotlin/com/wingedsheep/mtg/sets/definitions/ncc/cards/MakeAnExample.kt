package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player

val MakeAnExample = card("Make an Example") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Each opponent separates the creatures they control into two piles. For each opponent, you choose " +
        "one of their piles. Each opponent sacrifices the creatures in their chosen pile. (Piles can be " +
        "empty.)"

    spell {
        effect = Effects.Pipeline {
            val selected = collectFrom(Player.EachOpponent) {
                val pool = gather(GameObjectFilter.Creature.youControl())
                val (first, second) = chooseAnyNumberSplit(
                    pool, prompt = "Separate your creatures into two piles",
                    selectedLabel = "Pile 1", remainderLabel = "Pile 2"
                )
                val (chosen, _) = choosePile(
                    first, second, chooser = Chooser.SourceController,
                    prompt = "Choose the pile to sacrifice"
                )
                chosen
            }
            sacrifice(selected)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Igor Grechanyi"
        flavorText = "As the Adversary's influence grew, the conflicts between families escalated."
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b4ed0e64-c7d8-49a2-9d00-21076484da0a.jpg?1783923366"
        ruling("2022-04-29", "“Their chosen pile” means the pile of their permanents that you chose; it doesn't mean that they get to choose a pile.")
    }
}
