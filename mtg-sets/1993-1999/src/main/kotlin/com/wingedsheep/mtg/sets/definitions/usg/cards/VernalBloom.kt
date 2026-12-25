package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.BonusManaRecipient
import com.wingedsheep.sdk.scripting.GameObjectFilter

val VernalBloom = card("Vernal Bloom") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a Forest is tapped for mana, its controller adds an additional {G}."

    staticAbility {
        ability = AdditionalManaOnSourceTap(
            sourceFilter = GameObjectFilter.Land.withSubtype("Forest"),
            color = Color.GREEN,
            recipient = BonusManaRecipient.PERMANENT_CONTROLLER
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "281"
        artist = "Bob Eggleton"
        flavorText = "Many cultures have legends of a lush, hidden paradise. The elves of Argoth had no need of such stories."
        imageUri = "https://cards.scryfall.io/normal/front/8/0/80a49c80-02ee-4d5a-83cb-53ac3e7870e7.jpg?1783946309"
        ruling("2004-10-04", "This is a triggered mana ability. It does not go on the stack.")
    }
}
