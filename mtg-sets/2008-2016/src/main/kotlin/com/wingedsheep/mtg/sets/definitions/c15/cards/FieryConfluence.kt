package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FieryConfluence = card("Fiery Confluence") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Choose three. You may choose the same mode more than once.\n" +
        "• Fiery Confluence deals 1 damage to each creature.\n" +
        "• Fiery Confluence deals 2 damage to each opponent.\n" +
        "• Destroy target artifact."

    spell {
        modal(chooseCount = 3, allowRepeat = true) {
            mode("Fiery Confluence deals 1 damage to each creature") {
                effect = Patterns.Group.dealDamageToAll(1, GroupFilter.AllCreatures)
            }
            mode("Fiery Confluence deals 2 damage to each opponent") {
                effect = Effects.DealDamage(2, EffectTarget.PlayerRef(Player.EachOpponent))
            }
            mode("Destroy target artifact") {
                val artifact = target(TargetFilter.Artifact)
                effect = Effects.Destroy(artifact)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b61c9bc-16e8-417f-99e7-8bd83d4666c5.jpg?1783938111"
        ruling(
            "2015-11-04",
            "No matter which combination of modes you choose, you always follow the instructions of a " +
                "Confluence in the order they are written. If the same mode is chosen more than once, you " +
                "choose their relative order as you cast the spell."
        )
        ruling(
            "2015-11-04",
            "If the first or second modes are chosen multiple times, each of those modes represents a " +
                "separate damage-dealing event."
        )
    }
}
