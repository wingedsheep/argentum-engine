package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.revealFromOpeningHand
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CounterTargetSource
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Chancellor of the Annex — New Phyrexia #6
 * {4}{W}{W}{W} · Creature — Phyrexian Angel · 5/6
 *
 * The opening-hand reveal (CR 103.6b) creates one delayed trigger per opponent: inside the
 * per-player loop `Player.You` names the iterated opponent, so each trigger watches that player's
 * casts, while the trigger itself stays the revealer's (CR 603.7g). The reveal happens before the
 * first turn, so "the next spell that player casts" is "their first spell of the game"; a delayed
 * trigger without a stated duration fires once (CR 603.7b), so it lasts the whole game until it
 * does. Each revealed copy makes its own set of triggers (2011-06-01 ruling).
 */
val ChancellorOfTheAnnex = card("Chancellor of the Annex") {
    manaCost = "{4}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Phyrexian Angel"
    power = 5
    toughness = 6
    oracleText = "You may reveal this card from your opening hand. If you do, when each opponent casts their " +
        "first spell of the game, counter that spell unless that player pays {1}.\n" +
        "Flying\n" +
        "Whenever an opponent casts a spell, counter it unless that player pays {1}."

    revealFromOpeningHand(
        Effects.ForEachPlayer(
            Player.EachOpponent,
            Effects.CreateDelayedTrigger(
                trigger = Triggers.anyPlayer.casts(),
                watchedTarget = EffectTarget.PlayerRef(Player.You),
                expiry = DelayedTriggerExpiry.Never,
                fireOnce = true,
                effect = Effects.CounterUnlessPays("{1}", targetSource = CounterTargetSource.TriggeringEntity),
            )
        )
    )

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.anOpponent.casts()
        effect = Effects.CounterUnlessPays("{1}", targetSource = CounterTargetSource.TriggeringEntity)
        description = "Whenever an opponent casts a spell, counter it unless that player pays {1}."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Min Yum"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be1b482a-badb-4b9a-ab63-2e7944826aa0.jpg?1783941327"
        ruling(
            "2021-03-19",
            "A player's \"opening hand\" is the hand of cards the player has after all players have taken " +
                "mulligans. If players have any cards in hand that allow actions to be taken with them from a " +
                "player's opening hand, the starting player takes all such actions first in any order, followed " +
                "by each other player in turn order. Then the first turn begins."
        )
        ruling(
            "2011-06-01",
            "If you reveal more than one Chancellor of the Annex from your opening hand, each will trigger when " +
                "an opponent casts their first spell of the game. That player will have to pay {1} that many " +
                "times or the spell will be countered."
        )
        ruling(
            "2011-06-01",
            "In a multiplayer game, if you reveal Chancellor of the Annex from your opening hand, it will " +
                "trigger each time an opponent casts their first spell of the game."
        )
    }
}
