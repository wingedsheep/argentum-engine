package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShiftyDoppelganger = card("Shifty Doppelganger") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter"
    power = 1
    toughness = 1
    oracleText = "{3}{U}, Exile this creature: You may put a creature card from your hand onto the battlefield. If " +
        "you do, that creature gains haste until end of turn. At the beginning of the next end step, " +
        "sacrifice that creature. If you do, return this card to the battlefield."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{U}"), Costs.ExileSelf)
        effect = Effects.Pipeline {
            val chosen = chooseUpTo(1, gather(Zone.HAND, Player.You, GameObjectFilter.Creature))
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            ifNotEmpty(chosen) {
                run(Effects.GrantKeyword(Keyword.HASTE, chosen.asTarget))
                run(Effects.CreateDelayedTrigger(
                    step = Step.END, expiry = DelayedTriggerExpiry.Never, fireOnce = true,
                    carry = listOf(chosen),
                    effect = Effects.IfYouDo(
                        action = Effects.SacrificeTarget(chosen.asTarget),
                        then = Effects.Move(
                            EffectTarget.Self, Zone.BATTLEFIELD,
                            controllerOverride = EffectTarget.Controller, fromZone = Zone.EXILE
                        ),
                        successCriterion = SuccessCriterion.PermanentsSacrificed
                    )
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "101"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/5/3/538ffe1e-c312-4797-99dd-9bf5f896bdc3.jpg?1783945256"
        ruling("2008-08-01", "This card has received errata such that putting a creature card from your hand onto the battlefield is now optional. This means you no longer need a third-party to verify that you don't have any creature cards in your hand if you don't put something onto the battlefield.")
        ruling("2007-05-01", "Putting the card onto the battlefield is optional. When the ability resolves, you can choose not to.")
        ruling("2004-10-04", "If the creature is not still on the battlefield at beginning of the End step, then you do not return this card to the battlefield.")
    }
}
