package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ShelteringPrayers = card("Sheltering Prayers") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Basic lands each player controls have shroud as long as that player controls three or fewer " +
        "lands. (They can't be the targets of spells or abilities.)"

    staticAbility {
        ability = GrantKeyword(
            Keyword.SHROUD,
            GroupFilter(GameObjectFilter.BasicLand.controllerMeets(
                Conditions.Not(Conditions.ControlLandsAtLeast(4))
            ))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Nelson DeCastro"
        flavorText = "\"It matters not if the gods hear my prayers. Jamuraa does.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a30803e6-7f0e-4832-b121-b18480c6465c.jpg?1783945795"
    }
}
