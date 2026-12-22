package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.RepeatCondition
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ForbiddenRitual = card("Forbidden Ritual") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Sacrifice a nontoken permanent. If you do, target opponent loses 2 life unless that player " +
        "sacrifices a permanent of their choice or discards a card. You may repeat this process any number " +
        "of times."

    spell {
        val opponent = target(Targets.Opponent)
        val nontoken = GameObjectFilter.Permanent.nontoken()
        effect = Effects.RepeatWhile(
            body = Effects.IfYouDo(
                action = Effects.SacrificeOwn(nontoken),
                successCriterion = SuccessCriterion.PermanentsSacrificed,
                then = Effects.PayOrSuffer(
                    cost = Costs.pay.Choice(listOf(Costs.pay.Sacrifice(), Costs.pay.Discard())),
                    player = opponent,
                    suffer = Effects.LoseLife(2, opponent),
                    consequenceDescription = "lose 2 life"
                )
            ),
            repeatCondition = RepeatCondition.PlayerChooses(
                decider = EffectTarget.Controller,
                prompt = "Sacrifice another nontoken permanent to repeat this process?",
                onlyIf = Conditions.YouControl(nontoken)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Christopher Rush"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5327e6d-db4e-4b44-a00e-b764e80b8946.jpg?1783946994"
        ruling("2004-10-04", "If you choose to repeat the process, you repeat the effect but do not get to pick a different target opponent.")
        ruling("2004-10-04", "You choose the target opponent on casting.")
        ruling("2004-10-04", "You sacrifice during resolution, not during casting.")
    }
}
