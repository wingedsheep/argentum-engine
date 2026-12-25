package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NemesisPhoenix = card("Nemesis Phoenix") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phoenix"
    power = 4
    toughness = 2
    oracleText = "Flying\n" +
        "{2}{R}: Return this card from your graveyard to the battlefield tapped and attacking. Activate " +
        "only during the declare attackers step and only if you're attacking two or more opponents."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{2}{R}")
        effect = Effects.Pipeline {
            move(
                gather(CardSource.Entity(EffectTarget.Self)),
                CardDestination.ToZone(Zone.BATTLEFIELD, Player.You, ZonePlacement.TappedAndAttacking),
                filter = GameObjectFilter.Any.currentlyIn(Zone.GRAVEYARD),
                attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
            )
        }
        activateFromZone = Zone.GRAVEYARD
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.All(Conditions.IsInStep(Step.DECLARE_ATTACKERS, yoursOnly = false), Conditions.CompareAmounts(DynamicAmounts.opponentsAttackedThisCombat(), ComparisonOperator.GTE, DynamicAmounts.fixed(2)))))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "189"
        artist = "Ben Wootten"
        flavorText = "A flame as bright and merciless as the sun."
        imageUri = "https://cards.scryfall.io/normal/front/1/7/1743840f-fe99-4cb4-a558-1763b605b35f.jpg?1783922733"
    }
}
