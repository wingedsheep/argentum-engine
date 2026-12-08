package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Blood Tyrant
 * {4}{U}{B}{R}
 * Creature — Vampire
 * 5/5
 * Flying, trample
 * At the beginning of your upkeep, each player loses 1 life. Put a +1/+1 counter on this creature
 * for each 1 life lost this way.
 * Whenever a player loses the game, put five +1/+1 counters on this creature.
 *
 * "Life lost this way" is the life actually lost — `LoseLife(storeLostAs = …)` publishes the sum
 * after replacements, so a player whose loss is prevented adds no counter. You lose life too, and
 * that counts (2009-02-01 ruling).
 */
val BloodTyrant = card("Blood Tyrant") {
    manaCost = "{4}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Creature — Vampire"
    oracleText = "Flying, trample\n" +
        "At the beginning of your upkeep, each player loses 1 life. Put a +1/+1 counter on this creature for each 1 life lost this way.\n" +
        "Whenever a player loses the game, put five +1/+1 counters on this creature."
    power = 5
    toughness = 5

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        description = "At the beginning of your upkeep, each player loses 1 life. " +
            "Put a +1/+1 counter on this creature for each 1 life lost this way."
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.Each), storeLostAs = "lifeLost") then
            Effects.AddDynamicCounters(
                CounterType.PLUS_ONE_PLUS_ONE,
                DynamicAmounts.storedNumber("lifeLost"),
                EffectTarget.Self
            )
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.losesGame()
        description = "Whenever a player loses the game, put five +1/+1 counters on this creature."
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 5, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "99"
        artist = "Karl Kopinski"
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a235f619-6b44-4e60-ac16-0038b7531b77.jpg?1783942471"
        ruling("2009-02-01", "Blood Tyrant's second ability causes each player to lose 1 life, including you. Blood Tyrant will count each player's life loss, including yours, when determining how many +1/+1 counters it gets.")
        ruling("2009-02-01", "Blood Tyrant's third ability will trigger no matter how a player loses the game: due to a state-based action (as a result of having a life total of 0 or less, trying to draw a card from an empty library, or having ten poison counters), a spell or ability that says that player loses the game, a concession, or a game loss awarded by a judge.")
    }
}
