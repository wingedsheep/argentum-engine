package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.forMirrodin
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val KembasBanner = card("Kemba's Banner") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Artifact — Equipment"
    oracleText = "For Mirrodin! (When this Equipment enters, create a 2/2 red Rebel creature token, then attach " +
        "this to it.)\n" +
        "Equipped creature gets +1/+1 for each creature you control.\n" +
        "Equip {2}{W}"

    forMirrodin()

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.attachedCreature(),
            powerBonus = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count(),
            toughnessBonus = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count()
        )
    }

    equipAbility("{2}{W}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Wisnu Tan"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e50c148-9f30-4131-8ec1-85e9ba8cafbb.jpg?1783918163"
        ruling("2023-02-04", "If the Rebel is destroyed, the Equipment stays on the battlefield. Similarly, you may pay its equip cost to move it from the Rebel token to another creature you control.")
        ruling("2023-02-04", "If the ability causes two Rebel tokens to be created (due to an effect such as that of Mondrak, Glory Dominus), the Equipment becomes attached to only one of them.")
        ruling("2023-02-04", "The Rebel enters the battlefield as a 2/2 creature, then the Equipment becomes attached to it. Abilities that trigger when a creature enters the battlefield see that a 2/2 creature entered the battlefield.")
    }
}
