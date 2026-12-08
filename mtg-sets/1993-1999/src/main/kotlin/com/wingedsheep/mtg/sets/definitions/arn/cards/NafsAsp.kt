package com.wingedsheep.mtg.sets.definitions.arn.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerStopCost
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Nafs Asp
 * {G}
 * Creature — Snake
 * 1/1
 *
 * "Whenever this creature deals damage to a player, that player loses 1 life at
 * the beginning of their next draw step unless they pay {1} before that draw step."
 *
 * Modelled as: on damage, schedule a one-shot delayed trigger that fires at the
 * start of the damaged player's NEXT draw step. The damaged player is captured
 * via [CreateDelayedTriggerEffect.fireOnPlayer], which both gates the firing step
 * to that player's turn and re-exposes them as `Player.TriggeringPlayer` to the
 * inner LoseLife.
 *
 * "Unless they pay {1} before that draw step" is the trigger's
 * [DelayedTriggerStopCost]: the damaged player may pay {1} as a special action any
 * time they have priority before it triggers (CR 116.2c) — "people commonly pay
 * during upkeep" (2004 ruling). Once it has triggered, paying no longer helps.
 */
val NafsAsp = card("Nafs Asp") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Snake"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature deals damage to a player, that player " +
        "loses 1 life at the beginning of their next draw step unless they pay " +
        "{1} before that draw step."

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.AnyPlayer)
        effect = Effects.CreateDelayedTrigger(
            step = Step.DRAW,
            fireOnPlayer = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            timing = DelayedTriggerTiming.CURRENT_TURN_OR_LATER,
            effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.TriggeringPlayer)),
            stopCost = DelayedTriggerStopCost(
                ManaCost.parse("{1}"),
                payer = EffectTarget.PlayerRef(Player.TriggeringPlayer)
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "Christopher Rush"
        imageUri = "https://cards.scryfall.io/normal/front/9/6/965f722c-2b18-4c22-8c30-12552def5940.jpg?1562922939"
        ruling(
            "2004-10-04",
            "If its damage gets redirected to its controller, it will still trigger the ability."
        )
        ruling(
            "2004-10-04",
            "If it damages a player twice, they get to pay or take damage twice during their next draw step."
        )
        ruling(
            "2004-10-04",
            "The ability does not cause itself to trigger again. It causes loss of life, not damage."
        )
    }
}
