package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Kathari Bomber
 * {1}{B}{R}
 * Creature — Bird Shaman
 * 2/2
 * Flying
 * When this creature deals combat damage to a player, create two 1/1 red Goblin creature tokens
 * and sacrifice this creature.
 * Unearth {3}{B}{R}
 */
val KathariBomber = card("Kathari Bomber") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Bird Shaman"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "When this creature deals combat damage to a player, create two 1/1 red Goblin creature tokens " +
        "and sacrifice this creature.\n" +
        "Unearth {3}{B}{R} ({3}{B}{R}: Return this card from your graveyard to the battlefield. It gains " +
        "haste. Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.CreateToken(
            count = 2,
            power = 1,
            toughness = 1,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Goblin"),
            imageUri = "https://cards.scryfall.io/normal/front/e/d/ed418a8b-f158-492d-a323-6265b3175292.jpg?1562640121"
        ) then SacrificeSelfEffect
    }

    unearth("{3}{B}{R}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "41"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6c0d4f83-6319-4d40-9fee-6a44b05c8e9e.jpg?1783942433"
    }
}
