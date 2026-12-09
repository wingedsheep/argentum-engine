package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Cauldron Haze — Eventide #84 (canonical printing)
 * {1}{W/B} · Instant
 *
 * Choose any number of target creatures. Each of those creatures gains persist until end of turn.
 *
 * Zero or more targets (`unlimited = true`); each still-legal target gains persist until end of
 * turn. The persist granted this way is an until-end-of-turn grant on that object, so a creature it
 * returns is a new object without persist (2008-08-01 ruling).
 */
val CauldronHaze = card("Cauldron Haze") {
    manaCost = "{1}{W/B}"
    typeLine = "Instant"
    oracleText = "Choose any number of target creatures. Each of those creatures gains persist until end of turn. " +
        "(When it dies, if it had no -1/-1 counters on it, return it to the battlefield under its owner's " +
        "control with a -1/-1 counter on it.)"

    spell {
        target = TargetObject(filter = TargetFilter.Creature, unlimited = true)
        effect = Effects.ForEachTarget(
            Effects.GrantKeyword(Keyword.PERSIST, EffectTarget.ContextTarget(0)),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "84"
        artist = "Brandon Kitkouski"
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a8d0def7-42dd-46f4-8499-d79876783a39.jpg?1783942675"
        ruling("2008-08-01", "If a nontoken creature that gains persist this way is put into a graveyard, that card will be returned to the battlefield with a -1/-1 counter on it. However, because it's a new object with no relation to its previous existence, that permanent will not have persist.")
    }
}
