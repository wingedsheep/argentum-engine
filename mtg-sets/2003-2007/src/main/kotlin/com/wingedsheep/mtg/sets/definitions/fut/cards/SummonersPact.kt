package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Summoner's Pact — Future Sight #139 (canonical; reprinted in MMA, A25, TSR, MB2 — none modelled here)
 * {0} · Instant · green color indicator
 *
 * Search your library for a green creature card, reveal it, put it into your hand, then shuffle.
 * At the beginning of your next upkeep, pay {2}{G}{G}. If you don't, you lose the game.
 *
 * The stock revealed tutor-to-hand followed by Pact of Negation's delayed upkeep trigger. The trigger
 * is scheduled by the spell's resolution, so a countered Pact schedules nothing, while a resolved Pact
 * that finds nothing still demands payment.
 */
val SummonersPact = card("Summoner's Pact") {
    manaCost = "{0}"
    colorIdentity = "G"
    colorIndicator = "G"
    typeLine = "Instant"
    oracleText = "Search your library for a green creature card, reveal it, put it into your hand, then shuffle.\n" +
        "At the beginning of your next upkeep, pay {2}{G}{G}. If you don't, you lose the game."

    spell {
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Creature.withColor(Color.GREEN),
            count = 1,
            destination = SearchDestination.HAND,
            reveal = true,
            shuffleAfter = true,
        ) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            fireOnPlayer = EffectTarget.PlayerRef(Player.You),
            effect = Effects.PayOrSuffer(
                cost = Costs.pay.Mana("{2}{G}{G}"),
                suffer = Effects.LoseGame(),
                consequenceDescription = "lose the game",
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "139"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/948b026c-cfce-462b-afb6-7a383bd121de.jpg?1783943096"
        ruling(
            "2021-03-19",
            "If Summoner's Pact is countered, the delayed triggered ability that threatens you with a game " +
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
