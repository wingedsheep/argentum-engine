package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val EscarpmentFortress = card("Escarpment Fortress") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Wall"
    power = 3
    toughness = 5
    oracleText = "Defender (This creature can't attack.)\n" +
        "Reach (This creature can block creatures with flying.)\n" +
        "Other creatures you control get +1/+0.\n" +
        "Whenever you attack with two or more creatures, draw a card."

    keywords(Keyword.DEFENDER, Keyword.REACH)

    staticAbility {
        ability = ModifyStats(1, 0, GroupFilter(GameObjectFilter.Creature.youControl(), excludeSelf = true))
    }

    triggeredAbility {
        trigger = Triggers.you.attacks(minAttackers = 2)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "278"
        artist = "Vaigintas Pakenis"
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c11c9e60-fc14-48fe-bca9-b74f82301835.jpg?1783910897"
    }
}
