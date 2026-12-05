package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Haze Frog
 * {3}{G}{G}
 * Creature — Frog
 * 2/1
 *
 * Flash (You may cast this spell any time you could cast an instant.)
 * When this creature enters, prevent all combat damage that other creatures would deal this turn.
 *
 * A source-side shield whose filter is read when the damage would be dealt, so creatures that
 * enter later are covered too; "other" is judged against the shield's source, the Frog itself.
 */
val HazeFrog = card("Haze Frog") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Frog"
    oracleText = "Flash (You may cast this spell any time you could cast an instant.)\nWhen this creature enters, prevent all combat damage that other creatures would deal this turn."
    power = 2
    toughness = 1

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PreventCombatDamageFrom(GameObjectFilter.Creature.notSourceItself())
        description = "When this creature enters, prevent all combat damage that other creatures would deal this turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "187"
        artist = "Jesper Ejsing"
        flavorText = "Its breath leaves its prey too drowsy to struggle."
        imageUri = "https://cards.scryfall.io/normal/front/7/2/72d8e000-5b4c-4340-ab85-7522107ab589.jpg?1783941965"
        ruling(
            "2010-06-15",
            "Combat damage dealt by Haze Frog itself during the turn it enters isn't prevented. Combat damage that would be dealt by all other creatures is prevented, including creatures that weren't on the battlefield at the time the ability resolved.",
        )
        ruling(
            "2010-06-15",
            "If two Haze Frogs enter during the same turn, each one's ability will prevent the other one's combat damage.",
        )
    }
}
