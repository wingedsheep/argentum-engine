package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Might of Old Krosa — Time Spiral #204
 * {G} · Instant · Uncommon
 *
 * Target creature gets +2/+2 until end of turn. If you cast this spell during your main phase, that
 * creature gets +4/+4 until end of turn instead.
 *
 * Same shape as [HauntingHymn]: [Conditions.YouCastIt] excludes copies (never cast), and
 * [Conditions.IsYourMainPhase] at resolution reads the cast-time phase, since a phase can only end
 * with an empty stack.
 */
val MightOfOldKrosa = card("Might of Old Krosa") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature gets +2/+2 until end of turn. If you cast this spell during your main phase, " +
        "that creature gets +4/+4 until end of turn instead."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.If(
            condition = Conditions.All(Conditions.YouCastIt(), Conditions.IsYourMainPhase),
            then = Effects.ModifyStats(4, 4, creature),
            otherwise = Effects.ModifyStats(2, 2, creature),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "204"
        artist = "Una Fricker"
        flavorText = "Sometimes even humble forest creatures were gifted with mighty emanations from the past."
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b7b2c47-2123-45c1-993c-e7a2c9438855.jpg?1783943210"
        ruling(
            "2021-03-19",
            "If an effect copies Might of Old Krosa while it's on the stack, the copy will give the creature " +
                "only +2/+2, even if the original spell was cast during your main phase. This is because the " +
                "copy is created on the stack and wasn't cast at all."
        )
    }
}
