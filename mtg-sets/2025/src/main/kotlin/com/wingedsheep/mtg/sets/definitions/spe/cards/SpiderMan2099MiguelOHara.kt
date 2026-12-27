package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpiderMan2099MiguelOHara = card("Spider-Man 2099, Miguel O'Hara") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Spider Human Hero"
    power = 4
    toughness = 4
    oracleText = "When Spider-Man 2099 enters, return up to one target creature to its owner's hand.\n" +
        "Whenever one or more creatures you control deal combat damage to a player, draw a card."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature, optional = true)
        effect = Effects.ReturnToHand(t)
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature).dealCombatDamageToAPlayer()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "8"
        artist = "Thanh Tuấn"
        flavorText = "\"Lyla, did it work? Are we in the Heroic Age?\""
        imageUri = "https://cards.scryfall.io/normal/front/e/c/eca05fe2-f203-4e7c-ae90-41f1f2ae94cb.jpg?1783905373"
    }
}
