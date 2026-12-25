package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate

val KeeperOfSecrets = card("Keeper of Secrets") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Demon"
    power = 6
    toughness = 4
    oracleText = "First strike, haste\n" +
        "Symphony of Pain — Whenever you cast a spell from anywhere other than your hand, this creature " +
        "deals damage equal to that spell's mana value to target opponent."

    keywords(Keyword.FIRST_STRIKE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.CastFromZoneOtherThan(Zone.HAND)))
        val t = target(Targets.Opponent)
        effect = Effects.DealDamage(DynamicAmounts.triggeringSpellManaValue(), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "78"
        artist = "Miguel Sacristan"
        flavorText = "To look upon one is to surrender every last shred of self-will."
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4fe408aa-14d9-4afd-abfe-b5156c5341b7.jpg?1783920889"
    }
}
