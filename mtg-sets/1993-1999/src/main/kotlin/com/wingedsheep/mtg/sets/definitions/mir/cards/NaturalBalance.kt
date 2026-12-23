package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player

val NaturalBalance = card("Natural Balance") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Each player who controls six or more lands chooses five lands they control and sacrifices the " +
        "rest. Each player who controls four or fewer lands may search their library for up to X basic " +
        "land cards and put them onto the battlefield, where X is five minus the number of lands they " +
        "control. Then each player who searched their library this way shuffles."

    spell {
        effect = Effects.Pipeline {
            eachPlayerKeepsAndSacrificesRest(5, GameObjectFilter.Land)
            forEachPlayer(Player.ActivePlayerFirst) {
                run(Effects.If(
                    condition = Conditions.Not(Conditions.YouControlAtLeast(5, GameObjectFilter.Land)),
                    then = Effects.May(
                        Patterns.Library.searchLibrary(
                            filter = GameObjectFilter.BasicLand,
                            count = DynamicAmounts.fixed(5) - DynamicAmounts.landsYouControl(),
                            destination = SearchDestination.BATTLEFIELD
                        )
                    )
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "231"
        artist = "John Malloy"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b0f7c47c-416e-4f73-89ec-024a29dfb5e9.jpg?1783947062"
        ruling("2004-10-04", "You are not required to find all the basic lands you are entitled to.")
    }
}
