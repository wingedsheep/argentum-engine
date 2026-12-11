package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Cho-Manno, Revolutionary
 * {2}{W}{W}
 * Legendary Creature — Human Rebel
 * 2/2
 * Prevent all damage that would be dealt to Cho-Manno.
 */
val ChoMannoRevolutionary = card("Cho-Manno, Revolutionary") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Rebel"
    power = 2
    toughness = 2
    oracleText = "Prevent all damage that would be dealt to Cho-Manno."

    replacementEffect(
        PreventDamage(
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.Self)
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Greg Hildebrandt & Tim Hildebrandt"
        flavorText = "\"Mercadia's masks can no longer hide the truth. Our day has come at last.\"\n—Cho-Manno"
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3dc51393-de63-4ce3-ab02-c695e4448018.jpg?1783945983"
    }
}
