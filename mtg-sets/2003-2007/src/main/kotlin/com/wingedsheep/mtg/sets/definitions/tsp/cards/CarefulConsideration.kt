package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Careful Consideration — Time Spiral #52
 * {2}{U}{U} · Instant · Uncommon
 *
 * Target player draws four cards, then discards three cards. If you cast this spell during your
 * main phase, instead that player draws four cards, then discards two cards.
 *
 * The addendum shape (Precognitive Perception): checked at resolution, [Conditions.YouCastIt]
 * excludes copies (never cast — the 2021 ruling), and [Conditions.IsYourMainPhase] reads the
 * cast-time phase, since a phase can only end with an empty stack. "Your" is the caster's, not
 * the target player's.
 */
val CarefulConsideration = card("Careful Consideration") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target player draws four cards, then discards three cards. If you cast this spell " +
        "during your main phase, instead that player draws four cards, then discards two cards."

    spell {
        val player = target(Targets.Player)
        effect = Effects.If(
            condition = Conditions.All(Conditions.YouCastIt(), Conditions.IsYourMainPhase),
            then = Effects.DrawCards(4, player) then Effects.Discard(2, player),
            otherwise = Effects.DrawCards(4, player) then Effects.Discard(3, player),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "52"
        artist = "Janine Johnston"
        flavorText = "\"Sages who take the time to verify their sources are rewarded for their diligence.\"\n" +
            "—Jhoira, to Teferi"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bcf71574-5b1e-4483-9a8e-c3212148ce9c.jpg?1783943246"
        ruling(
            "2021-03-19",
            "If a spell or ability copies Careful Consideration, the target player discards three cards " +
                "for the copy after drawing four cards. This is because the copy wasn't cast at all.",
        )
    }
}
