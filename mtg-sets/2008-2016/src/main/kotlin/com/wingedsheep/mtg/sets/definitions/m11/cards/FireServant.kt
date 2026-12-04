package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DoubleDamage
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Fire Servant
 * {3}{R}{R}
 * Creature — Elemental
 * 4/3
 *
 * If a red instant or sorcery spell you control would deal damage, it deals double that damage instead.
 *
 * Gratuitous Violence's [DoubleDamage] replacement with Pyromancer's Gauntlet's "red instant or sorcery
 * spell you control" source filter, which matches the spell on the stack. Any recipient — creature,
 * player or planeswalker. Only damage the spell itself deals is doubled; a spell that makes another
 * object deal damage (Soul's Fire) names a different source and is unaffected.
 */
val FireServant = card("Fire Servant") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 4
    toughness = 3
    oracleText = "If a red instant or sorcery spell you control would deal damage, it deals double that " +
        "damage instead."

    replacementEffect(
        DoubleDamage(
            appliesTo = EventPattern.DamageEvent(
                source = GameObjectFilter.InstantOrSorcery.withColor(Color.RED).youControl(),
                recipient = Recipient.Any,
            )
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "137"
        artist = "Ryan Yee"
        flavorText = "\"Elemental fire shimmers with rose hues and, unlike terrestrial blazes, smolders " +
            "long after it's extinguished.\"\n—Jestus Dreya, *Of Elements and Eternity*"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3af0acc-258e-4979-bab7-7792006ec7bc.jpg?1783941806"
        ruling("2010-08-15", "Fire Servant's ability applies no matter who or what the damage would be dealt to: a creature, a player, or a planeswalker.")
        ruling("2010-08-15", "If a red instant or sorcery spell you control causes damage to be dealt, that spell will always identify the source of the damage. In most cases, the source is the spell itself. If the source of the damage is something else (for example, if the spell is Soul's Fire), it isn't affected by Fire Servant's ability.")
        ruling("2010-08-15", "If a red instant or sorcery spell you control divides damage among multiple recipients (such as Fireball does), the damage is divided before Fire Servant's effect doubles it.")
        ruling("2010-08-15", "If you control more than one Fire Servant, the effects are cumulative. Two such effects will cause damage from red instant or sorcery spells you control to be multiplied by four.")
    }
}
