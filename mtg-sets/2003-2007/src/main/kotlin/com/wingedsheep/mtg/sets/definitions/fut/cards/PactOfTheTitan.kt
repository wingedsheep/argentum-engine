package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Pact of the Titan — Future Sight #103 (canonical; reprinted in TSR — not modelled here)
 * {0} · Instant · red color indicator
 *
 * Create a 4/4 red Giant creature token.
 * At the beginning of your next upkeep, pay {4}{R}. If you don't, you lose the game.
 *
 * A plain token mint followed by Pact of Negation's delayed upkeep trigger. The trigger is scheduled
 * by the spell's resolution, so a countered Pact schedules nothing, while the payment is still due
 * even if the Giant is gone by then (2021 rulings). Future Sight has no token set on Scryfall; the
 * Giant uses its Time Spiral Remastered (`ttsr`) token art.
 */
val PactOfTheTitan = card("Pact of the Titan") {
    manaCost = "{0}"
    colorIdentity = "R"
    colorIndicator = "R"
    typeLine = "Instant"
    oracleText = "Create a 4/4 red Giant creature token.\n" +
        "At the beginning of your next upkeep, pay {4}{R}. If you don't, you lose the game."

    spell {
        effect = Effects.CreateToken(
            power = 4,
            toughness = 4,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Giant"),
            imageUri = "https://cards.scryfall.io/normal/front/0/1/0197284c-3c17-438b-a46d-83131d56c768.jpg?1783927695",
        ) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            fireOnPlayer = EffectTarget.PlayerRef(Player.You),
            effect = Effects.PayOrSuffer(
                cost = Costs.pay.Mana("{4}{R}"),
                suffer = Effects.LoseGame(),
                consequenceDescription = "lose the game",
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "103"
        artist = "Raymond Swanland"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f332ef3-335a-494d-a90f-61a9e9834ccd.jpg?1783943105"
        ruling(
            "2021-03-19",
            "You have to pay Pact of the Titan's cost during your next upkeep even if the Giant token doesn't " +
                "survive that long. Okay, you don't have to, but it's a fairly good idea."
        )
        ruling(
            "2021-03-19",
            "If Pact of the Titan is countered, the delayed triggered ability that threatens you with a game " +
                "loss won't trigger at the beginning of your next upkeep."
        )
        ruling(
            "2013-06-07",
            "Although originally printed with a characteristic-defining ability that defined its color, this " +
                "card now has a color indicator. This color indicator can't be affected by text-changing effects " +
                "(such as the one created by Crystal Spray), although color-changing effects can still overwrite it."
        )
    }
}
