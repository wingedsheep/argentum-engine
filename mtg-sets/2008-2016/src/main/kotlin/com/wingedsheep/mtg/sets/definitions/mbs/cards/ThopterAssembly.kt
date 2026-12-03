package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Thopter Assembly
 * {6}
 * Artifact Creature — Thopter
 * 5/5
 *
 * Flying
 * At the beginning of your upkeep, if you control no Thopters other than this creature, return this
 * creature to its owner's hand and create five 1/1 colorless Thopter artifact creature tokens with flying.
 *
 * Intervening-if: [Conditions.YouControl] a Thopter permanent, negated, with the source excluded —
 * checked when the trigger fires and again on resolution.
 */
val ThopterAssembly = card("Thopter Assembly") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Thopter"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "At the beginning of your upkeep, if you control no Thopters other than this creature, return " +
        "this creature to its owner's hand and create five 1/1 colorless Thopter artifact creature " +
        "tokens with flying."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.YouControl(
            GameObjectFilter.Permanent.withSubtype(Subtype("Thopter")),
            negate = true,
            excludeSelf = true,
        )
        effect = Effects.ReturnToHand(EffectTarget.Self) then Effects.CreateToken(
            power = 1,
            toughness = 1,
            creatureTypes = setOf("Thopter"),
            keywords = setOf(Keyword.FLYING),
            count = 5,
            artifactToken = true,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "140"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/644ab412-0603-447d-b8ef-dfd79f78e2a5.jpg?1783941362"
    }
}
