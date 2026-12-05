package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Baneful Omen — Rise of the Eldrazi #96
 * {4}{B}{B}{B} · Enchantment · Rare
 *
 * At the beginning of your end step, you may reveal the top card of your library. If you do,
 * each opponent loses life equal to that card's mana value.
 *
 * The "may" is answered blind, before the card is seen (as Counterbalance), so it wraps the whole
 * reveal. The top card is gathered without moving — it stays on top. With an empty library nothing
 * is revealed and the empty collection's mana value reads 0, so no life is lost, matching "if you do".
 */
val BanefulOmen = card("Baneful Omen") {
    manaCost = "{4}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your end step, you may reveal the top card of your library. " +
        "If you do, each opponent loses life equal to that card's mana value."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.May(
            Effects.Pipeline {
                val banefulOmenRevealed = gather(CardSource.TopOfLibrary(1, Player.You))
                reveal(banefulOmenRevealed)
                run(
                    Effects.LoseLife(
                        DynamicAmounts.manaValueOf(banefulOmenRevealed),
                        EffectTarget.PlayerRef(Player.EachOpponent),
                    )
                )
            },
            prompt = "Reveal the top card of your library?",
        )
        description = "At the beginning of your end step, you may reveal the top card of your library. " +
            "If you do, each opponent loses life equal to that card's mana value."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "96"
        artist = "Karl Kopinski"
        flavorText = "\"Ah, again it does not bode well for you.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2bff6e03-b6af-4f54-b365-9a6db2dbb595.jpg?1783941989"
    }
}
