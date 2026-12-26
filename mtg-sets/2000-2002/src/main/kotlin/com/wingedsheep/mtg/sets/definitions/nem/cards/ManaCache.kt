package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ManaCache = card("Mana Cache") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's end step, put a charge counter on this enchantment for each " +
        "untapped land that player controls.\n" +
        "Remove a charge counter from this enchantment: Add {C}. Any player may activate this ability but " +
        "only during their turn before the end step."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.AddDynamicCounters(
            CounterType.CHARGE,
            DynamicAmounts.battlefield(Player.TriggeringPlayer, GameObjectFilter.Land.untapped()).count(),
            EffectTarget.Self
        )
    }

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.CHARGE)
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
        restrictions = listOf(
            ActivationRestriction.AnyPlayerMay,
            ActivationRestriction.OnlyDuringYourTurn,
            ActivationRestriction.BeforeStep(Step.END)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "92"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/583a33b3-7833-48e5-88c3-849a5771ef6e.jpg?1783945818"
    }
}
