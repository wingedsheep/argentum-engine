package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MagistratesVeto = card("Magistrate's Veto") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "White creatures and blue creatures can't block."

    staticAbility {
        ability = CantBlock(
            GroupFilter(GameObjectFilter.Creature.withColor(Color.WHITE) or GameObjectFilter.Creature.withColor(Color.BLUE))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "204"
        artist = "Brian Snõddy"
        flavorText = "The magistrate had been the goblins' puppet for so long that he made the right decisions with little prompting."
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f83d39e-bf49-4968-829e-c0e9abf2fb86.jpg?1783945936"
    }
}
