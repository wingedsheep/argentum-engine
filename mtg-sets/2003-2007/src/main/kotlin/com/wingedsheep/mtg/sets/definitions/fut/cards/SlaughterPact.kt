package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Slaughter Pact — Future Sight #78 (canonical; reprinted in MMA, MP2, TSR — none modelled here)
 * {0} · Instant · black color indicator
 *
 * Destroy target nonblack creature.
 * At the beginning of your next upkeep, pay {2}{B}. If you don't, you lose the game.
 *
 * Doom Blade's destroy followed by Pact of Negation's delayed upkeep trigger. The trigger is scheduled
 * by the spell's resolution, so a fizzled Pact schedules nothing, while a resolved Pact whose target
 * survives (indestructible, regenerated) still demands payment (2021 rulings).
 */
val SlaughterPact = card("Slaughter Pact") {
    manaCost = "{0}"
    colorIdentity = "B"
    colorIndicator = "B"
    typeLine = "Instant"
    oracleText = "Destroy target nonblack creature.\n" +
        "At the beginning of your next upkeep, pay {2}{B}. If you don't, you lose the game."

    spell {
        val creature = target(TargetFilter.Creature.notColor(Color.BLACK))
        effect = Effects.Destroy(creature) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            fireOnPlayer = EffectTarget.PlayerRef(Player.You),
            effect = Effects.PayOrSuffer(
                cost = Costs.pay.Mana("{2}{B}"),
                suffer = Effects.LoseGame(),
                consequenceDescription = "lose the game",
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "78"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42696fdb-de1f-44ae-bef3-b6af068958d0.jpg?1783943111"
        ruling(
            "2021-03-19",
            "If Slaughter Pact is countered or otherwise doesn't resolve (perhaps because its target became " +
                "illegal), the delayed triggered ability that threatens you with a game loss won't trigger at " +
                "the beginning of your next upkeep."
        )
        ruling(
            "2021-03-19",
            "If Slaughter Pact resolves with a legal target but the target is not destroyed (perhaps because it " +
                "has indestructible or regenerated), the delayed triggered ability will still trigger at the " +
                "beginning of your next upkeep and you will have to pay the cost or lose the game."
        )
        ruling(
            "2013-06-07",
            "Although originally printed with a characteristic-defining ability that defined its color, this " +
                "card now has a color indicator. This color indicator can't be affected by text-changing effects " +
                "(such as the one created by Crystal Spray), although color-changing effects can still overwrite it."
        )
    }
}
