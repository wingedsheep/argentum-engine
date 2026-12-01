package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.conditions.IsYourTurn
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Personal Sanctuary
 * {2}{W}
 * Enchantment
 * During your turn, prevent all damage that would be dealt to you.
 */
val PersonalSanctuary = card("Personal Sanctuary") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "During your turn, prevent all damage that would be dealt to you."

    replacementEffect(
        PreventDamage(
            restrictions = listOf(IsYourTurn),
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.You)
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Howard Lyon"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/56f10d57-687d-4ee3-8226-bae525d56e9e.jpg?1783941099"
    }
}
