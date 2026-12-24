package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient

val HyperionSupremeHero = card("Hyperion, Supreme Hero") {
    manaCost = "{4}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Eternal Hero"
    power = 7
    toughness = 7
    oracleText = "Flash\n" +
        "Flying\n" +
        "If a source would deal damage to you or a Hero you control, prevent all but 1 of that damage."

    keywords(Keyword.FLASH, Keyword.FLYING)

    replacementEffect(
        PreventDamage(
            allBut = 1,
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.AnyOf(listOf(
                    Recipient.You,
                    Recipient.Object(GameObjectFilter.Permanent.youControl().withSubtype("Hero"))
                ))
            )
        )
    )

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "599"
        artist = "Immanuela Crovius"
        flavorText = "\"Truth without compromise. Thought without error. All things for the betterment of the whole.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/6/1604acc8-0d54-42bb-ac4b-399987a6b554.jpg?1783903083"
    }
}
