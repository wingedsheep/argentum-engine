package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Battletide Alchemist
 * {3}{W}{W}
 * Creature — Kithkin Cleric
 * 3/4
 * If a source would deal damage to a player, you may prevent X of that damage, where X is the
 * number of Clerics you control.
 */
val BattletideAlchemist = card("Battletide Alchemist") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kithkin Cleric"
    oracleText = "If a source would deal damage to a player, you may prevent X of that damage, where X is the number of Clerics you control."
    power = 3
    toughness = 4

    replacementEffect(
        PreventDamage(
            amount = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Cleric")).count(),
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.AnyPlayer),
            optional = true
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "2"
        artist = "Steve Prescott"
        flavorText = "\"I do not heal. Healing means that the pain has already been felt. To stop suffering, one must prevent the world's wounds altogether.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a5357e0-ff69-4bb9-9a02-b0372e0ea5e5.jpg?1783942808"
    }
}
