package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.references.Player

val SwordsmansSteel = card("Swordsman's Steel") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "When this Equipment enters, draw a card for each Equipment you control.\n" +
        "Equipped creature gets +2/+2 for each Equipment you control.\n" +
        "Equip {3}"

    val equipment = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.youControl().withSubtype("Equipment")).count()

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(equipment)
    }

    staticAbility {
        ability = GrantDynamicStats(
            filter = Filters.EquippedCreature, powerBonus = equipment * 2, toughnessBonus = equipment * 2
        )
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "752"
        artist = "Daneen Wilkerson"
        flavorText = "\"How perfectly it sings as it slices! Encore!\""
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae4ab04b-a3bd-40ea-9a71-df221cde4496.jpg?1783903028"
    }
}
