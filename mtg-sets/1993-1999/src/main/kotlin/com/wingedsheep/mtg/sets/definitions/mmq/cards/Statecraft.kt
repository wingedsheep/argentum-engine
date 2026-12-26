package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient

val Statecraft = card("Statecraft") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Prevent all combat damage that would be dealt to and dealt by creatures you control."

    replacementEffect(
        PreventDamage(
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.CreatureYouControl,
                damageType = DamageType.Combat
            )
        )
    )

    replacementEffect(
        PreventDamage(
            appliesTo = EventPattern.DamageEvent(
                source = GameObjectFilter.Creature.youControl(),
                damageType = DamageType.Combat
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "106"
        artist = "Mike Ploog"
        flavorText = "\"Inside these walls, peace; outside, sharks. You choose.\"\n—Saprazzan vizier"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/76dcd19e-8daf-4d53-946b-c07d5eca3cc9.jpg?1783945960"
    }
}
