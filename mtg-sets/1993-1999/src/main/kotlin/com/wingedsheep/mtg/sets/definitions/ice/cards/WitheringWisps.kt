package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WitheringWisps = card("Withering Wisps") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of the end step, if no creatures are on the battlefield, sacrifice this " +
        "enchantment.\n" +
        "{B}: This enchantment deals 1 damage to each creature and each player. Activate no more times " +
        "each turn than the number of snow Swamps you control."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.NoCreaturesOnBattlefield
        effect = SacrificeSelfEffect
    }

    activatedAbility {
        cost = Costs.Mana("{B}")
        val swamps = GameObjectFilter.Land.snow().withSubtype(Subtype.SWAMP)
        restrictions = listOf(ActivationRestriction.MaxPerTurn(
            dynamicCount = DynamicAmounts.battlefield(Player.You, swamps).count()
        ))
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures, Effects.DealDamage(1, EffectTarget.IterationEntity)
        ) then Effects.ForEachPlayer(
            Player.Each, listOf(Effects.DealDamage(1, EffectTarget.Controller))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "168"
        artist = "NéNé Thomas"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad1e6ae5-c972-42c0-ae78-f203873aeeb1.jpg?1783947494"
        ruling("2008-10-01", "Withering Wisps's triggered ability has an \"intervening 'if' clause.\" That means (1) the ability won't trigger at all unless there are no creatures on the battlefield when a turn's end step begins, and (2) the ability will do nothing if there are any creatures on the battlefield by the time the ability resolves.")
        ruling("2008-10-01", "If all creatures leave the battlefield during a turn's End step (after any \"at the beginning of the end step\" triggers would have triggered that turn), Withering Wisps will remain on the battlefield because the trigger condition has already passed.")
        ruling("2008-10-01", "The number of snow Swamps you control and the number of times Withering Wisps's ability has been activated so far that turn are checked each time you attempt to activate the ability.")
    }
}
