package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val HulkAlwaysAngry = card("Hulk, Always Angry") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Gamma Berserker Hero"
    power = 9
    toughness = 9
    oracleText = "Trample\n" +
        "When Hulk enters, destroy all artifacts.\n" +
        "Hulk attacks each combat if able."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DestroyAll(GameObjectFilter.Artifact)
    }

    staticAbility {
        ability = MustAttack(GroupFilter.source())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "502"
        artist = "Thanh Tuấn"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/eab5ca32-fe4c-41d2-9b80-9992ee482c01.jpg?1783903112"
    }
}
