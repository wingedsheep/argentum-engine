package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Jodah's Avenger
 * {5}{U}
 * Creature — Shapeshifter
 * 4/4
 *
 * {0}: Until end of turn, this creature gets -1/-1 and gains your choice of double strike,
 * protection from red, vigilance, or shadow.
 *
 * "Your choice of" isn't a modal "choose one", so the ability is picked as it resolves
 * ([Effects.ChooseAction]), not on activation. Every option carries the same -1/-1.
 */
val JodahsAvenger = card("Jodah's Avenger") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter"
    power = 4
    toughness = 4
    oracleText = "{0}: Until end of turn, this creature gets -1/-1 and gains your choice of double strike, " +
        "protection from red, vigilance, or shadow. (A creature with shadow can block or be blocked by only " +
        "creatures with shadow.)"

    activatedAbility {
        cost = Costs.Free
        effect = Effects.ChooseAction(listOf(
            EffectChoice(
                label = "This creature gets -1/-1 and gains double strike until end of turn",
                effect = Effects.ModifyStats(-1, -1, EffectTarget.Self) then
                    Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, EffectTarget.Self),
            ),
            EffectChoice(
                label = "This creature gets -1/-1 and gains protection from red until end of turn",
                effect = Effects.ModifyStats(-1, -1, EffectTarget.Self) then
                    Effects.GrantProtectionFromColor(Color.RED, EffectTarget.Self),
            ),
            EffectChoice(
                label = "This creature gets -1/-1 and gains vigilance until end of turn",
                effect = Effects.ModifyStats(-1, -1, EffectTarget.Self) then
                    Effects.GrantKeyword(Keyword.VIGILANCE, EffectTarget.Self),
            ),
            EffectChoice(
                label = "This creature gets -1/-1 and gains shadow until end of turn",
                effect = Effects.ModifyStats(-1, -1, EffectTarget.Self) then
                    Effects.GrantKeyword(Keyword.SHADOW, EffectTarget.Self),
            ),
        ))
        description = "{0}: Until end of turn, this creature gets -1/-1 and gains your choice of double strike, " +
            "protection from red, vigilance, or shadow."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "42"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6c92ae75-a209-4cc4-8817-06ff18f3ac02.jpg?1783943162"
    }
}
