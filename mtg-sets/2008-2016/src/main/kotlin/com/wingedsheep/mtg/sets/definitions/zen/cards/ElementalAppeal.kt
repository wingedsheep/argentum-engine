package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked
import com.wingedsheep.sdk.scripting.effects.CREATED_TOKENS
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Elemental Appeal
 * {R}{R}{R}{R}
 * Sorcery
 * Kicker {5}
 * Create a 7/1 red Elemental creature token with trample and haste. Exile it at the beginning of
 * the next end step. If this spell was kicked, that creature gets +7/+0 until end of turn.
 *
 * "Exile it at the beginning of the next end step" is `exileAtStep = Step.END` on the token
 * creation. "That creature" is [EffectTarget.PipelineTarget] over [CREATED_TOKENS], the slot
 * [Effects.CreateToken] publishes, so the kicked +7/+0 lands only on the token this spell made.
 */
val ElementalAppeal = card("Elemental Appeal") {
    manaCost = "{R}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Kicker {5} (You may pay an additional {5} as you cast this spell.)\n" +
        "Create a 7/1 red Elemental creature token with trample and haste. Exile it at the beginning " +
        "of the next end step. If this spell was kicked, that creature gets +7/+0 until end of turn."

    keywordAbility(KeywordAbility.kicker("{5}"))

    spell {
        effect = Effects.CreateToken(
            power = 7,
            toughness = 1,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Elemental"),
            keywords = setOf(Keyword.TRAMPLE, Keyword.HASTE),
            exileAtStep = Step.END,
            imageUri = "https://cards.scryfall.io/normal/front/f/9/f9e12780-9c25-4cb0-b1ff-a36ca50b19d8.jpg?1783942177"
        ) then Effects.If(
            WasKicked,
            Effects.ModifyStats(7, 0, EffectTarget.PipelineTarget(CREATED_TOKENS, 0), Duration.EndOfTurn)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "123"
        artist = "Anthony Francisco"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a583f30-a3e0-4c4f-81b3-01452edaf22c.jpg?1783942145"
    }
}
