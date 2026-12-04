package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Kemba, Kha Regent — Scars of Mirrodin #12
 * {1}{W}{W} · Legendary Creature — Cat Cleric 2/4
 *
 * At the beginning of your upkeep, create a 2/2 white Cat creature token for each Equipment
 * attached to Kemba.
 *
 * The count is read as the ability resolves; if Kemba has left the battlefield by then, the
 * Equipment-attachment count falls back to its last-known attachments (ruling).
 */
val KembaKhaRegent = card("Kemba, Kha Regent") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Cat Cleric"
    power = 2
    toughness = 4
    oracleText = "At the beginning of your upkeep, create a 2/2 white Cat creature token for each " +
        "Equipment attached to Kemba."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.CreateToken(
            count = DynamicAmounts.equipmentAttachedToSelf(),
            power = 2,
            toughness = 2,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Cat")
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Todd Lockwood"
        flavorText = "\"I am not Raksha. I never will be. But I refuse to be the kha who watched her " +
            "pride be torn asunder.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/9/1964ca48-3260-4e2d-9014-984c1efc9a43.jpg?1783941744"
        ruling(
            "2020-08-07",
            "The number of Equipment attached to Kemba is determined as the ability resolves. If Kemba " +
                "is no longer on the battlefield at that time, its last existence on the battlefield is " +
                "checked to determine the number of Equipment attached to it."
        )
    }
}
