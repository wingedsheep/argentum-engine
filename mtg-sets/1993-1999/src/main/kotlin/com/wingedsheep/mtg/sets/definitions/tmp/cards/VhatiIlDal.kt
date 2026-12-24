package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Vhati il-Dal — Tempest #274
 * {2}{B}{G} · Legendary Creature — Human Warrior · 3/3
 *
 * {T}: Until end of turn, target creature has base power 1 or base toughness 1.
 *
 * Power or toughness is chosen as the ability resolves, not on activation (ruling), so this is a
 * choice between two effects on the one announced target rather than a modal ability. Only the base
 * value is set: counters and pump effects still apply on top.
 */
val VhatiIlDal = card("Vhati il-Dal") {
    manaCost = "{2}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Human Warrior"
    power = 3
    toughness = 3
    oracleText = "{T}: Until end of turn, target creature has base power 1 or base toughness 1."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature)
        effect = Effects.ChooseAction(
            listOf(
                EffectChoice(
                    label = "Base power 1",
                    effect = Effects.SetBasePower(creature, DynamicAmounts.fixed(1), Duration.EndOfTurn),
                ),
                EffectChoice(
                    label = "Base toughness 1",
                    effect = Effects.SetBaseToughness(creature, DynamicAmounts.fixed(1), Duration.EndOfTurn),
                ),
            )
        )
        description = "{T}: Until end of turn, target creature has base power 1 or base toughness 1."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "274"
        artist = "Ron Spencer"
        flavorText = "\"Sir, I just thought . . . ,\" explained Vhati. \"Don't think,\" interrupted Greven. \"It doesn't " +
            "suit you.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be535a4a-c00d-4c58-a663-a3419a54da51.jpg?1783946608"
        ruling(
            "2006-09-25",
            "You don't choose whether to affect the targeted creature's power or its toughness until the " +
                "ability resolves."
        )
    }
}
