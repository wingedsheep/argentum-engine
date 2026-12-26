package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyDamageAmount
import com.wingedsheep.sdk.scripting.events.Recipient

val LashknifeBarrier = card("Lashknife Barrier") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, draw a card.\n" +
        "If a source would deal damage to a creature you control, it deals that much damage minus 1 to " +
        "that creature instead."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(1)
    }

    replacementEffect(
        ModifyDamageAmount(
            modifier = -1,
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.Object(GameObjectFilter.Creature.youControl())
            )
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "9"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/2485c10d-de02-4be9-8119-afb2296e3317.jpg?1783945629"
    }
}
