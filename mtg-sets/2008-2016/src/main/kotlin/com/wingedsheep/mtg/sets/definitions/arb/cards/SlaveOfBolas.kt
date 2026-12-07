package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Slave of Bolas
 * {3}{U/R}{B}
 * Sorcery
 * Gain control of target creature. Untap that creature. It gains haste until end of turn.
 * Sacrifice it at the beginning of the next end step.
 *
 * Control change is permanent; the delayed end-step trigger carries the spell's target, so it
 * sacrifices exactly the stolen creature — and only if the caster still controls it then (the
 * same shape as `inv/cards/SpinalEmbrace.kt`).
 */
val SlaveOfBolas = card("Slave of Bolas") {
    manaCost = "{3}{U/R}{B}"
    colorIdentity = "UBR"
    typeLine = "Sorcery"
    oracleText = "Gain control of target creature. Untap that creature. It gains haste until end of turn. " +
        "Sacrifice it at the beginning of the next end step."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.GainControl(t, Duration.Permanent) then
            Effects.Untap(t) then
            Effects.GrantKeyword(Keyword.HASTE, t, Duration.EndOfTurn) then
            Effects.CreateDelayedTrigger(
                step = Step.END,
                effect = Effects.SacrificeTarget(t)
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "136"
        artist = "Steve Argyle"
        flavorText = "Nicol Bolas doesn't distinguish between servants and victims."
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6fc177ec-dcd5-409d-a278-d84c3e6d28fa.jpg?1783942410"
        ruling("2009-05-01", "If you don't control the targeted creature when the \"at end of turn\" ability resolves, it won't be sacrificed. If it's still on the battlefield but under another player's control, the ability won't try to have you sacrifice it again at the end of the turn after that.")
    }
}
