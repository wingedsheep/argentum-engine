package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyDamageAmount
import com.wingedsheep.sdk.scripting.events.Recipient

val ThorAsgardsAvenger = card("Thor, Asgard's Avenger") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — God Warrior Hero"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "If another source you control would deal damage to an opponent or a permanent an opponent " +
        "controls, it deals that much damage plus 1 instead."

    keywords(Keyword.FLYING)

    replacementEffect(
        ModifyDamageAmount(
            modifier = 1,
            appliesTo = EventPattern.DamageEvent(
                source = GameObjectFilter.Any.youControl().notSourceItself(),
                recipient = Recipient.AnyOf(listOf(
                    Recipient.Opponent,
                    Recipient.Object(GameObjectFilter.Permanent.opponentControls())
                ))
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "756"
        artist = "Wayne Reynolds"
        flavorText = "\"Flee, villain! For mine is the power of the very lightning itself!\""
        imageUri = "https://cards.scryfall.io/normal/front/3/5/3513c041-7147-467d-845d-3d1c83fb3328.jpg?1783903026"
    }
}
