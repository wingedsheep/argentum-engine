package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RightOfVengeance = card("Right of Vengeance") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Until end of turn, whenever a creature deals combat damage to you, destroy that creature and " +
        "create a 2/1 red Klingon Warrior creature token with haste."

    spell {
        effect = Effects.CreateDelayedTrigger(
            trigger = Triggers.a(GameObjectFilter.Creature).dealsCombatDamage(Recipient.You),
            expiry = DelayedTriggerExpiry.EndOfTurn,
            effect = Effects.Destroy(EffectTarget.TriggeringEntity) then Effects.CreateToken(
                power = 2, toughness = 1, count = 1,
                creatureTypes = setOf("Klingon", "Warrior"),
                colors = setOf(Color.RED),
                keywords = setOf(Keyword.HASTE),
                imageUri = "https://cards.scryfall.io/normal/front/b/7/b7897f31-509e-4099-b9b4-c6214b80f29d.jpg?1793364577"
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Albert Cordero"
        flavorText = "\"Any Klingon who denies himself the Right of Vengeance is no Klingon at all.\"\n—Kor, *Dahar* Master"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/695c6c58-0301-4c79-a1a2-75b130ad7527.jpg?1793197505"
        ruling("2026-10-07", "The Klingon Warrior creature token is created even if the creature isn't destroyed (probably because it has indestructible).")
        ruling("2026-10-07", "The controller of Right of Vengeance's delayed triggered ability creates the Klingon Warrior creature token. This is usually a different player than the controller of the creature that dealt combat damage.")
    }
}
