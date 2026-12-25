package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient

val GoblinFurrier = card("Goblin Furrier") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 2
    toughness = 2
    oracleText = "Prevent all damage that this creature would deal to snow creatures."

    replacementEffect(
        PreventDamage(
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.Object(GameObjectFilter.Creature.snow()),
                source = GameObjectFilter.Any.sourceItself()
            )
        )
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "82"
        artist = "Warren Mahy"
        flavorText = "Clambering up and over the powdery slope, the goblin chanced upon a small furry thing. There they regarded each other: the goblin and his new pair of earmuffs."
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f8ec9c1-da73-44fb-9e30-5279a7ed4e7e.jpg?1783943342"
        ruling(
            "2006-07-15",
            "If a spell or ability is cast or activated that would have Goblin Furrier deal damage to a " +
                "snow creature, and Goblin Furrier leaves the battlefield before it resolves, the damage won’t " +
                "be prevented."
        )
    }
}
