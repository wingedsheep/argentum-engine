package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.divRoundedUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Temporal Extortion
 * {B}{B}{B}{B}
 * Sorcery
 * When you cast this spell, any player may pay half their life, rounded up. If a player does,
 * counter Temporal Extortion.
 * Take an extra turn after this one.
 *
 * Same shape as Dash Hopes and Brain Gorgers: the 2007-02-01 ruling asks the active player first,
 * then each other player in turn order, and "the remaining players still get the option" after
 * someone pays — a `ForEachPlayer(ActivePlayerFirst)` over a per-player `MayPay`, not
 * `AnyPlayerMayPay`. Each iteration rebinds the controller, so `Player.You` in both the life total
 * and the payer is the player being asked: "half *their* life", read when they're asked.
 *
 * `Gate.MayPay` checks `canPayLife` for a `PayDynamicLife` cost; half a life total rounded up never
 * exceeds it, so any player who can pay life is offered the choice. At 0 or less life the amount is
 * 0, and paying 0 life is always allowed.
 */
val TemporalExtortion = card("Temporal Extortion") {
    manaCost = "{B}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "When you cast this spell, any player may pay half their life, rounded up. " +
        "If a player does, counter Temporal Extortion.\n" +
        "Take an extra turn after this one."

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.ForEachPlayer(
            Player.ActivePlayerFirst,
            Effects.MayPay(
                cost = Effects.PayDynamicLife(DynamicAmounts.lifeTotal(Player.You) divRoundedUp 2),
                then = Effects.CounterTriggeringSpell(),
                descriptionOverride = "You may pay half your life, rounded up. If you do, counter Temporal Extortion.",
            ),
        )
        description = "When you cast this spell, any player may pay half their life, rounded up. " +
            "If a player does, counter Temporal Extortion."
    }

    spell {
        effect = Effects.TakeExtraTurn()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Steven Belledin"
        flavorText = "\"The scythe of time or my blade at your throat—the choice is yours.\"\n" +
            "—Holux, stronghold racketeer"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/883a1afb-423d-4f12-93e1-75cc336553b8.jpg?1783943152"

        ruling("2007-02-01", "As the triggered ability resolves, the active player gets the option to perform the action. If that player declines, the next player in turn order gets the option. As soon as any player performs the action, the spell is countered, but the remaining players still get the option. If all players decline, the spell remains on the stack.")
        ruling("2007-02-01", "When this spell is cast, its \"when you cast\" ability triggers and goes on the stack on top of it.")
    }
}
