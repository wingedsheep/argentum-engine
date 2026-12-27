package com.wingedsheep.mtg.sets.definitions.gs1.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val EarthOriginYak = card("Earth-Origin Yak") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Ox"
    power = 2
    toughness = 4
    oracleText = "When this creature enters, creatures you control get +1/+1 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Group.modifyStatsForAll(1, 1, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "9"
        artist = "Tan Yan Yao"
        flavorText = "Deep in the Northern Mountains, the yaks linger silently, channeling the powers of the earth."
        imageUri = "https://cards.scryfall.io/normal/front/a/b/abcde784-d0cd-4bac-b1bf-bd686ac2f73d.jpg?1783934634"
    }
}
