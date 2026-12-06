package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Phantasmal Abomination — Rise of the Eldrazi #80
 * {1}{U}{U} · Creature — Illusion · 5/5
 *
 * Defender
 * When this creature becomes the target of a spell or ability, sacrifice it.
 */
val PhantasmalAbomination = card("Phantasmal Abomination") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 5
    toughness = 5
    oracleText = "Defender\nWhen this creature becomes the target of a spell or ability, sacrifice it."

    keywords(Keyword.DEFENDER)

    triggeredAbility {
        trigger = Triggers.self.becomesTarget()
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "80"
        artist = "Goran Josic"
        flavorText = "Create an illusion so strong that it becomes another's reality, and you can become the master of all."
        imageUri = "https://cards.scryfall.io/normal/front/4/0/40d9c83f-ddd2-4929-887f-9df6155c4b82.jpg?1783941993"
        ruling("2010-06-15", "If Phantasmal Abomination becomes the target of a spell or ability, Phantasmal Abomination’s ability triggers and goes on the stack on top of that spell or ability. Phantasmal Abomination’s ability will resolve (causing it to be sacrificed) first. Unless the spell or ability has another target, it will then be countered when it tries to resolve for having no legal targets.")
    }
}
