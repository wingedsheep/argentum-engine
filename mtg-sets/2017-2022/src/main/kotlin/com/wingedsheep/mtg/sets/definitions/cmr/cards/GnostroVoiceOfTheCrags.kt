package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val GnostroVoiceOfTheCrags = card("Gnostro, Voice of the Crags") {
    manaCost = "{1}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Chimera"
    power = 3
    toughness = 3
    oracleText = "{T}: Choose one. X is the number of spells you've cast this turn.\n" +
        "• Scry X.\n" +
        "• Gnostro deals X damage to target creature.\n" +
        "• You gain X life."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Modal(
            modes = listOf(
                Mode.noTarget(Patterns.Library.scry(DynamicAmounts.spellsCastThisTurn())),
                Mode.withTarget(
                    target = TargetObject(filter = TargetFilter.Creature),
                    effect = Effects.DealDamage(DynamicAmounts.spellsCastThisTurn(), EffectTarget.ContextTarget(0)),
                ),
                Mode.noTarget(Effects.GainLife(DynamicAmounts.spellsCastThisTurn())),
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "276"
        artist = "Lars Grant-West"
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c171f179-9ccf-4819-915c-7f2cd3a91ad8.jpg?1783928773"
        ruling("2020-11-10", "The value of X is determined as Gnostro's ability resolves.")
    }
}
