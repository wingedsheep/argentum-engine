package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ElementalistsPalette = card("Elementalist's Palette") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever you cast a spell with {X} in its mana cost, put two charge counters on this artifact.\n" +
        "{T}: Add one mana of any color.\n" +
        "{T}: Add {C} for each charge counter on this artifact. Spend this mana only on costs that contain " +
        "{X}."

    triggeredAbility {
        trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.HasXInCost))
        effect = Effects.AddCounters(CounterType.CHARGE, 2, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfChoice()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(
            DynamicAmounts.countersOnSelf(CounterType.CHARGE),
            ManaRestriction.CostsContainingSymbolOnly(ManaSymbol.X),
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "76"
        artist = "Alessandra Pisano"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d66053f6-9313-4ff1-9618-3403c2cc6ec8.jpg?1783927584"
        ruling("2021-04-16", "If you cast a spell with multiple {X} mana symbols in its cost, the first ability triggers only once.")
        ruling("2021-04-16", "The mana added by the last ability can be used only to pay costs with at least one {X}, but it can be used to pay for any part of that cost, not just the {X}. That {X} could be in a spell's total cost, an ability's activation cost, or a cost you're asked to pay as a spell or ability resolves.")
        ruling("2021-04-16", "The mana added by the last ability doesn't all have to spent on the same cost.")
    }
}
