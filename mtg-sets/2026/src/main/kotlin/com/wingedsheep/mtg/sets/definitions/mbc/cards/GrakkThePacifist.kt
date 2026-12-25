package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter

val GrakkThePacifist = card("Grakk the Pacifist") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Orc"
    power = 4
    toughness = 3
    oracleText = "Grakk can't attack or block.\n" +
        "Whenever you cast an Aura spell that targets a creature an opponent controls, draw a card. This " +
        "ability triggers only once each turn."

    staticAbility {
        ability = CantAttack()
    }

    staticAbility {
        ability = CantBlock()
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withSubtype("Aura").targetsMatching(GameObjectFilter.Creature.opponentControls()))
        oncePerTurn = true
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "2"
        artist = "Aaron Miller"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/992a9202-c094-4624-9f7c-fc395dc918ea.jpg?1796744265"
    }
}
