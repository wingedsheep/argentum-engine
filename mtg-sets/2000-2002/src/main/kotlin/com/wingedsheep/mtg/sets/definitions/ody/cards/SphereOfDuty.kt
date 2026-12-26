package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient

val SphereOfDuty = card("Sphere of Duty") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "If a green source would deal damage to you, prevent 2 of that damage."

    replacementEffect(
        PreventDamage(
            amount = DynamicAmounts.fixed(2),
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.You,
                source = GameObjectFilter.Any.withColor(Color.GREEN)
            )
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "48"
        artist = "Christopher Moeller"
        flavorText = "Duty subdues instinct."
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4bdcd0de-6466-488c-a882-bad80c86504d.jpg?1783945272"
    }
}
