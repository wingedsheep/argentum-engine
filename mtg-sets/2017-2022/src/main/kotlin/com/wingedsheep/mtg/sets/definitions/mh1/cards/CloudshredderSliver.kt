package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val CloudshredderSliver = card("Cloudshredder Sliver") {
    manaCost = "{R}{W}"
    colorIdentity = "WR"
    typeLine = "Creature — Sliver"
    power = 1
    toughness = 1
    oracleText = "Sliver creatures you control have flying and haste."

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter(GameObjectFilter.Creature.withSubtype("Sliver").youControl()))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter(GameObjectFilter.Creature.withSubtype("Sliver").youControl()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "195"
        artist = "Filip Burburan"
        flavorText = "Forked tails rustled. Talons clicked. A lone sliver streaked overhead like jagged lightning, and the hive thundered."
        imageUri = "https://cards.scryfall.io/normal/front/2/7/27933191-dad6-43d5-b02e-a94ad8033f2f.jpg?1783933086"
        ruling("2019-06-14", "If Cloudshredder Sliver leaves the battlefield during combat, any attacking Slivers that came under your control this turn will continue to attack, even though they will no longer have haste.")
    }
}
