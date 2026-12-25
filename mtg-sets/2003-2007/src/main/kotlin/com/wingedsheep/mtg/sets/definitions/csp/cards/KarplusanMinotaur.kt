package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity

val KarplusanMinotaur = card("Karplusan Minotaur") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Minotaur Warrior"
    power = 3
    toughness = 3
    oracleText = "Cumulative upkeep—Flip a coin. (At the beginning of your upkeep, put an age counter on this permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "Whenever you win a coin flip, this creature deals 1 damage to any target.\n" +
        "Whenever you lose a coin flip, this creature deals 1 damage to any target of an opponent's choice."

    cumulativeUpkeep(
        costText = "Flip a coin",
        cost = Effects.Repeat(DynamicAmounts.countersOnSelf(CounterType.AGE), Effects.FlipCoin())
    )

    triggeredAbility {
        trigger = Triggers.you.flipsCoin(won = true)
        val any = target(Targets.Any)
        effect = Effects.DealDamage(1, any)
    }

    triggeredAbility {
        trigger = Triggers.you.flipsCoin(won = false)
        val any = target(Targets.AnyChosenByOpponent)
        effect = Effects.DealDamage(1, any)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "86"
        artist = "Wayne England"
        imageUri = "https://cards.scryfall.io/normal/front/9/6/963f45d7-ce84-47af-ae1c-727172a31f0f.jpg?1783943339"
        ruling("2006-07-15", "The coin flip rules have changed. You now win or lose a flip only if *you* flipped the coin. If your opponent loses a flip, that no longer means that you win that flip. Only coin flips caused by cards that say “win” and/or “lose” anywhere on them have a winner or loser.")
        ruling("2006-07-15", "If a spell or ability uses a coin flip to determine what happens on a heads result versus a tails result, the flipping player doesn’t call “heads” or “tails.” Such flips have no winner or loser.")
        ruling("2006-07-15", "When Karplusan Minotaur’s cumulative upkeep ability resolves, you either flip a number of coins equal to the number of age counters on it, or you sacrifice it. Once you start to flip, you can’t stop; you must continue until all flips are made. If you flip, you call heads or tails for each flip. Each time you’re right, the Minotaur’s second ability triggers. Each time you’re wrong, the Minotaur’s third ability triggers. The triggers wait until after you’re done flipping, then they all go on the stack in whatever order you choose. Each may have a different target.")
        ruling("2006-07-15", "The Minotaur’s last two abilities will trigger whenever you win or lose any coin flip. For example, if you cast Stitch in Time, one of the Minotaur’s abilities will trigger.")
    }
}
