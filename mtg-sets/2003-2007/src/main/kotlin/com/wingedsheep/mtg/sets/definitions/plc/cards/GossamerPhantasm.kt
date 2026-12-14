package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Gossamer Phantasm — Planar Chaos #55
 * {1}{U} · Creature — Illusion · 2/1
 *
 * Flying
 * When this creature becomes the target of a spell or ability, sacrifice it.
 */
val GossamerPhantasm = card("Gossamer Phantasm") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 2
    toughness = 1
    oracleText = "Flying\nWhen this creature becomes the target of a spell or ability, sacrifice it."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.becomesTarget()
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "55"
        artist = "Jon Foster"
        flavorText = "\"Belief matters more than truth. Every moment, belief in imaginary things alters lives while truth sits unnoticed and waits.\"\n—Hakim, Loreweaver"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/307d53c7-ef63-464f-b5f0-90220ee2b575.jpg?1783943158"
        ruling(
            "2021-03-19",
            "Gossamer Phantasm's triggered ability resolves before the spell that caused it to trigger. " +
                "It resolves even if that spell is countered."
        )
        ruling(
            "2021-03-19",
            "If the spell that targets Gossamer Phantasm has no other targets, it won't resolve (because it no " +
                "longer has a legal target after Gossamer Phantasm has been sacrificed)."
        )
    }
}
