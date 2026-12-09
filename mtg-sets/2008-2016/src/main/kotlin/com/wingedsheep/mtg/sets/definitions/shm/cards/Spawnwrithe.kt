package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Spawnwrithe
 * {2}{G}
 * Creature — Elemental
 * 2 / 2
 *
 * Trample
 * Whenever this creature deals combat damage to a player, create a token that's a copy of this
 * creature.
 *
 * - [Effects.CreateTokenCopyOfSelf] copies the source's copiable values, so each token is itself a
 *   Spawnwrithe carrying the same trigger.
 */
val Spawnwrithe = card("Spawnwrithe") {
    manaCost = "{2}{G}"
    typeLine = "Creature — Elemental"
    power = 2
    toughness = 2
    oracleText = "Trample\nWhenever this creature deals combat damage to a player, create a token that's a copy of this creature."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.CreateTokenCopyOfSelf()
        description = "Whenever this creature deals combat damage to a player, create a token that's a copy of this creature."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "129"
        artist = "Daarken"
        flavorText = "Its victims feel only an itchy, wriggling feeling just under their skin. By then, it's far too late."
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dc8724b3-c956-476b-9885-95542eee5742.jpg"
    }
}
