package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient

val SphereOfLaw = card("Sphere of Law") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "If a red source would deal damage to you, prevent 2 of that damage."

    replacementEffect(
        PreventDamage(
            amount = DynamicAmounts.fixed(2),
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.You,
                source = GameObjectFilter.Any.withColor(Color.RED)
            )
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "50"
        artist = "Christopher Moeller"
        flavorText = "Law smothers anarchy."
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3451ddf-efec-474b-884c-64288e5552d2.jpg?1783945271"
    }
}
