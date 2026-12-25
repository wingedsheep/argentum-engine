package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val CaptainAmericaUnbowed = card("Captain America, Unbowed") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Soldier Hero"
    power = 3
    toughness = 4
    oracleText = "Flash\n" +
        "When Captain America enters, Soldiers and Heroes you control gain indestructible until end of turn."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Group.grantKeywordToAll(Keyword.INDESTRUCTIBLE, GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Hero") or
                GameObjectFilter.Permanent.youControl().withSubtype("Soldier")))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "505"
        artist = "Thanh Tuấn"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f482932-a157-4884-934c-20fca1da7a66.jpg?1783903109"
    }
}
