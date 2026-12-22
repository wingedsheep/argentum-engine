package com.wingedsheep.mtg.sets.definitions.mrd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Rust Elemental — Mirrodin #234
 * {4} · Artifact Creature — Elemental · 4/4
 *
 * Flying
 * At the beginning of your upkeep, sacrifice another artifact. If you can't, tap this creature
 * and you lose 4 life.
 *
 * A four-mana 4/4 flier that eats your board. The "if you can't" clause is the whole card, so it
 * is gated on the outcome of the sacrifice: nothing sacrificed — no other artifact, or only ones
 * that can't be sacrificed — taps it and drains 4.
 *
 * `excludeSource` is load-bearing — Rust Elemental is itself an artifact, so without it it would
 * happily sacrifice itself every upkeep.
 *
 * The sacrifice is mandatory when it's possible (no "may"), and the penalty branch taps rather than
 * requiring the creature to be untapped: if Rust Elemental is already tapped, the tap does nothing
 * and you still lose 4 life.
 */
val RustElemental = card("Rust Elemental") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Elemental"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "At the beginning of your upkeep, sacrifice another artifact. If you can't, tap this " +
        "creature and you lose 4 life."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.IfYouDo(
            action = Effects.SacrificeOwn(GameObjectFilter.Artifact, excludeSource = true),
            then = Effects.Nothing,
            otherwise = Effects.Tap(EffectTarget.Self) then
                Effects.LoseLife(4, EffectTarget.PlayerRef(Player.You)),
            successCriterion = SuccessCriterion.PermanentsSacrificed,
        )
        description = "At the beginning of your upkeep, sacrifice another artifact. If you can't, tap this " +
            "creature and you lose 4 life."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "234"
        artist = "Arnie Swekel"
        imageUri = "https://cards.scryfall.io/normal/front/9/6/967a08cd-72b3-4b3f-9f23-15697704acb3.jpg?1783944506"
    }
}
