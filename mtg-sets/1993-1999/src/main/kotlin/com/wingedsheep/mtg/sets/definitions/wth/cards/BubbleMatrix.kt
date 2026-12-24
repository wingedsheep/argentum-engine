package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient

val BubbleMatrix = card("Bubble Matrix") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Prevent all damage that would be dealt to creatures."

    replacementEffect(
        PreventDamage(
            amount = null,
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.AnyCreature)
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "146"
        artist = "Brom"
        flavorText = "\"This device was commisioned by a king who desired peace. Unfortunately, the royal artificer was also the king's jester.\"\n—Hanna, *Weatherlight* navigator"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0ca9c239-84ff-4527-aa23-bdb11856744c.jpg?1783946716"
    }
}
