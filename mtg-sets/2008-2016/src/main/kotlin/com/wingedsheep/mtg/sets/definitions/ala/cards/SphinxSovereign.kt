package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sphinx Sovereign — Shards of Alara #196 (canonical printing)
 * {4}{W}{U}{U}{B} · Artifact Creature — Sphinx · 6/6
 *
 * Flying
 * At the beginning of your end step, you gain 3 life if this creature is untapped. Otherwise,
 * each opponent loses 3 life.
 *
 * The tapped check happens on resolution; if the Sphinx has left the battlefield by then, its
 * last-known tapped status is used (the `SourceIsUntapped` predicate falls back to it).
 */
val SphinxSovereign = card("Sphinx Sovereign") {
    manaCost = "{4}{W}{U}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Artifact Creature — Sphinx"
    power = 6
    toughness = 6
    oracleText = "Flying\nAt the beginning of your end step, you gain 3 life if this creature is untapped. " +
        "Otherwise, each opponent loses 3 life."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.If(
            Conditions.SourceIsUntapped,
            then = Effects.GainLife(3),
            otherwise = Effects.LoseLife(3, EffectTarget.PlayerRef(Player.EachOpponent))
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "196"
        artist = "Chippy"
        flavorText = "\"What rises without legs, whispers without a voice, bites without teeth, and dies without having life?\""
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0fc130e-57ed-40a7-a9ba-d689e7dc3698.jpg?1783942539"
    }
}
