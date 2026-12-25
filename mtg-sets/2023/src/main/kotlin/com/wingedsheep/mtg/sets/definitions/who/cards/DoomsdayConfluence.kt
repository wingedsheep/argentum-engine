package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DoomsdayConfluence = card("Doomsday Confluence") {
    manaCost = "{X}{X}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Choose X. You may choose the same mode more than once.\n" +
        "• Each player sacrifices a nonartifact creature of their choice.\n" +
        "• Create a 3/3 black Dalek artifact creature token with menace.\n" +
        "• Each opponent discards a card."

    spell {
        modal(dynamicChooseCount = DynamicAmounts.xValue(), dynamicMinChooseCount = DynamicAmounts.xValue(), allowRepeat = true) {
            mode("Each player sacrifices a nonartifact creature") {
                effect = Effects.Sacrifice(GameObjectFilter.Creature.nonartifact(), 1, EffectTarget.PlayerRef(Player.Each))
            }
            mode("Create a Dalek") {
                effect = Effects.CreateToken(
                    power = 3, toughness = 3, count = 1,
                    creatureTypes = setOf("Dalek"),
                    colors = setOf(Color.BLACK),
                    keywords = setOf(Keyword.MENACE),
                    artifactToken = true,
                    imageUri = "https://cards.scryfall.io/normal/front/8/f/8fde90b3-cd39-4ac5-b326-9ecc3d7d0d04.jpg?1783914705"
                )
            }
            mode("Each opponent discards a card") {
                effect = Effects.Discard(1, EffectTarget.PlayerRef(Player.EachOpponent))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Dominik Mayer"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a4e86622-6f30-41b2-87d0-d345110e2387.jpg?1783914657"
        ruling("2023-10-13", "You choose the modes as you cast the spell. Once modes are chosen, they can't be changed.")
        ruling("2023-10-13", "No matter which combination of modes you choose, you always follow the instructions in the order they are written.")
        ruling("2023-10-13", "No player can cast spells or activate abilities in between the modes of a resolving spell.")
        ruling("2023-10-13", "If an effect copies Doomsday Confluence, the copy will have the same modes chosen the same number of times.")
    }
}
