package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SetColors
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ThranLens = card("Thran Lens") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "All permanents are colorless."

    staticAbility {
        ability = SetColors(colors = emptySet(), filter = GroupFilter.AllPermanents)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "133"
        artist = "Allen Williams"
        flavorText = "\"Every device in the rig is evidence of Thran enlightenment. All mana was the same to them, whether from rock or water, growth or decay. Can you imagine such unity of vision?\"\n—Urza, journal"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/200c3666-5ba0-4f0a-adbe-a97af0aa28d1.jpg?1783946221"
        ruling("2004-10-04", "Does not make the permanents into artifacts. They are simply without color.")
        ruling("2004-10-04", "Does not prevent a spell or ability from adding color to permanents after this effect is applied.")
    }
}
