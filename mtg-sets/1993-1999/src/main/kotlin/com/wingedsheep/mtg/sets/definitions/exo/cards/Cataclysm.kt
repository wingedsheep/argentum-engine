package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Cataclysm = card("Cataclysm") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Each player chooses from among the permanents they control an artifact, a creature, an " +
        "enchantment, and a land, then sacrifices the rest."

    spell {
        effect = Effects.Pipeline {
            val permanents = gather(GameObjectFilter.Permanent)
            val kept = chooseOnePerCategory(
                permanents,
                listOf(GameObjectFilter.Artifact, GameObjectFilter.Creature, GameObjectFilter.Enchantment, GameObjectFilter.Land)
            )
            sacrifice(exclude(permanents, kept))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Jim Nelson"
        flavorText = "The *Weatherlight* dragged the *Predator* behind it, the cradle hauling the casket."
        imageUri = "https://cards.scryfall.io/normal/front/0/2/024ae668-a1ae-4020-89c8-acbd8bd0a691.jpg?1783946532"
        ruling("2014-02-01", "Each permanent not chosen by a player will be sacrificed. If a permanent has none of the listed types (for example, a Planeswalker with no other types), it can’t be chosen.")
        ruling("2004-10-04", "If you control a permanent with more than one type, you can choose that same permanent for more than one of the choices if you want to. This makes it possible to select an artifact creature as both your artifact and creature, and then select a land and thereby keep only two cards.")
        ruling("2004-10-04", "If you control a permanent with more than one type, you can choose that permanent to be the representative of either type. This makes it possible to have more than one creature (or other permanent type) on the battlefield. For example, if you select a creature for your creature and an artifact creature for your artifact, you get to keep both of these creatures.")
        ruling("2004-10-04", "The permanents to save are chosen on resolution. You do not choose them when casting the spell.")
        ruling("2004-10-04", "The current player makes their choices before the other player. After both players make choices, all the sacrifices are done simultaneously.")
    }
}
