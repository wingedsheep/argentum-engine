package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells

val ShadowTheHedgehog = card("Shadow the Hedgehog") {
    manaCost = "{B}{B}{R}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Hedgehog Mercenary"
    power = 4
    toughness = 2
    oracleText = "Haste\n" +
        "Whenever Shadow the Hedgehog or another creature you control with flash or haste dies, draw a card.\n" +
        "Chaos Control — Each spell you cast has split second if mana from an artifact was spent to cast it. (As long as it's on the stack, players can't cast spells or activate abilities that aren't mana abilities.)"

    keywords(Keyword.HASTE)

    triggeredAbility {
        val fast = GameObjectFilter.Any.withKeyword(Keyword.FLASH) or GameObjectFilter.Any.withKeyword(Keyword.HASTE)
        trigger = Triggers.or(Triggers.self.dies(), Triggers.another(GameObjectFilter.Creature.youControl() and fast).dies())
        effect = Effects.DrawCards(1)
        description = "Whenever Shadow the Hedgehog or another creature you control with flash or haste dies, draw a card."
    }

    staticAbility {
        ability = GrantKeywordToOwnSpells(
            Keyword.SPLIT_SECOND, GameObjectFilter.Any, paidWithManaFrom = CardType.ARTIFACT
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2086"
        artist = "Tracy Yardley"
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6c184959-a1e5-40d7-8faa-99310c4156ef.jpg?1783906091"
    }
}
