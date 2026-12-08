package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerStopCost
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Quenchable Fire
 * {3}{R}
 * Sorcery
 *
 * Quenchable Fire deals 3 damage to target player or planeswalker. It deals an additional 3 damage
 * to that player or planeswalker at the beginning of your next upkeep step unless that player or
 * that planeswalker's controller pays {U} before that step.
 *
 * The second 3 is a delayed trigger on the caster's next upkeep; "unless … pays {U} before that
 * step" is its [DelayedTriggerStopCost]: the targeted player (or the planeswalker's controller) may
 * pay {U} as a special action any time they have priority until it triggers (CR 116.2c).
 */
val QuenchableFire = card("Quenchable Fire") {
    manaCost = "{3}{R}"
    typeLine = "Sorcery"
    oracleText = "Quenchable Fire deals 3 damage to target player or planeswalker. It deals an additional " +
        "3 damage to that player or planeswalker at the beginning of your next upkeep step unless that " +
        "player or that planeswalker's controller pays {U} before that step."

    spell {
        val victim = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(3, victim) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            fireOnPlayer = EffectTarget.PlayerRef(Player.You),
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DealDamage(3, victim),
            stopCost = DelayedTriggerStopCost(ManaCost.parse("{U}"), payer = victim),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "70"
        artist = "Jean-Sébastien Rossbach"
        flavorText = "\"You'd better know how to pray for rain.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee1c0ded-2a80-4ed4-b9fc-3a18bf5c3239.jpg?1783942478"
        ruling("2009-02-01", "After Quenchable Fire resolves, the targeted player becomes able to perform a special action of paying {U}. This action may be performed any time the player has priority, and it doesn't use the stack. It may be performed only once, and only before your next upkeep begins. If the player has performed the action by then, the \"deal an additional 3 damage\" ability won't trigger. Otherwise, it will. If it triggers, the player can't stop it by paying {U}.")
        ruling("2009-02-01", "Quenchable Fire's delayed triggered ability (and the special action of paying {U}) will affect the player who was targeted by the spell, even if the original 3 damage is prevented or redirected to a different permanent or player.")
    }
}
