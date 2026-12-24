package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient

val LosheelClockworkScholar = card("Losheel, Clockwork Scholar") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Elephant Artificer"
    power = 2
    toughness = 4
    oracleText = "Prevent all combat damage that would be dealt to attacking artifact creatures you control.\n" +
        "Whenever one or more artifact creatures you control enter, draw a card. This ability triggers " +
        "only once each turn."

    replacementEffect(
        PreventDamage(
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.Object(GameObjectFilter.ArtifactCreature.attacking().youControl()),
                damageType = DamageType.Combat,
            )
        )
    )

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.ArtifactCreature.youControl()).enter()
        oncePerTurn = true
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Daniel Zrom"
        imageUri = "https://cards.scryfall.io/normal/front/d/b/db1d67fe-bffe-45ad-af6a-cb131ddb1a12.jpg?1783927608"
    }
}
