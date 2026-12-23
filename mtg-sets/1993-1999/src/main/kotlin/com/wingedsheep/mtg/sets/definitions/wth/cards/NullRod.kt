package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantActivateAbilities
import com.wingedsheep.sdk.scripting.references.Player

val NullRod = card("Null Rod") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Activated abilities of artifacts can't be activated."

    staticAbility {
        ability = PlayersCantActivateAbilities(affected = Player.Each, permanentFilter = GameObjectFilter.Artifact)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "154"
        artist = "Anson Maddocks"
        flavorText = "Gerrard: \"But it doesn't *do* anything!\"\nHanna: \"No—it *does* nothing.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bc45f2cb-c256-4a0f-879a-c7db5b1a0b94.jpg?1783946713"
        ruling("2016-06-08", "Activated abilities contain a colon. They’re generally written “[Cost]: [Effect].” Some keywords are activated abilities and will have colons in their reminder text.")
        ruling("2013-07-01", "This effect applies to all activated abilities of artifacts, including mana abilities.")
        ruling("2013-07-01", "This effect does not prevent triggered abilities from triggering and it doesn’t stop the effects of static abilities.")
        ruling("2008-04-01", "This covers only artifacts that are on the battlefield.")
    }
}
