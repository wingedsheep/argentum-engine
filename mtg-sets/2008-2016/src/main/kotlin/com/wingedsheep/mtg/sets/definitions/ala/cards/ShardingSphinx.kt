package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.predicates.CardPredicate

/**
 * Sharding Sphinx
 * {4}{U}{U}
 * Artifact Creature — Sphinx
 * 4/4
 * Flying
 * Whenever an artifact creature you control deals combat damage to a player, you may create a 1/1
 * blue Thopter artifact creature token with flying.
 *
 * One trigger per artifact creature that connects (Sharding Sphinx itself included), each giving one
 * token no matter how much damage that creature dealt.
 */
val ShardingSphinx = card("Sharding Sphinx") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Sphinx"
    power = 4
    toughness = 4
    oracleText = "Flying\nWhenever an artifact creature you control deals combat damage to a player, " +
        "you may create a 1/1 blue Thopter artifact creature token with flying."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(
            GameObjectFilter(cardPredicates = listOf(CardPredicate.IsArtifact, CardPredicate.IsCreature)).youControl(),
        ).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.May(
            Effects.CreateToken(
                power = 1,
                toughness = 1,
                colors = setOf(Color.BLUE),
                creatureTypes = setOf("Thopter"),
                keywords = setOf(Keyword.FLYING),
                artifactToken = true,
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Michael Bruinsma"
        flavorText = "Whether mechanical or biological, life finds a way to propagate itself."
        imageUri = "https://cards.scryfall.io/normal/front/1/7/1722d394-ef72-4265-bc5b-eed7b91f5cb4.jpg?1783942571"
        ruling(
            "2008-10-01",
            "If combat damage is dealt to players by multiple artifact creatures you control (including, perhaps, " +
                "Sharding Sphinx itself), Sharding Sphinx's ability will trigger that many times. You'll get that " +
                "many Thopter tokens. You'll get just one token per creature, no matter how much combat damage " +
                "that creature dealt.",
        )
    }
}
