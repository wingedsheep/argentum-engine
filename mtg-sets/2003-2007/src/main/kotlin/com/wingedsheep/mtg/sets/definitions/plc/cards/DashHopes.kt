package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Dash Hopes
 * {B}{B}
 * Instant
 * When you cast this spell, any player may pay 5 life. If a player does, counter Dash Hopes.
 * Counter target spell.
 *
 * Same shape as Brain Gorgers: the 2007-02-01 ruling asks the active player first, then each other
 * player in turn order, and "the remaining players still get the option" after someone pays — a
 * `ForEachPlayer(ActivePlayerFirst)` over a per-player `MayPay`, not `AnyPlayerMayPay`. Each
 * iteration rebinds the controller, so the life comes from the player being asked.
 *
 * `Gate.MayPay` checks `canPayLife` for a `PayLife` cost, so a player with less than 5 life isn't
 * offered the choice (2013-07-01 ruling).
 */
val DashHopes = card("Dash Hopes") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "When you cast this spell, any player may pay 5 life. If a player does, counter Dash Hopes.\n" +
        "Counter target spell."

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.ForEachPlayer(
            Player.ActivePlayerFirst,
            Effects.MayPay(
                cost = Effects.PayLife(5),
                then = Effects.CounterTriggeringSpell(),
                descriptionOverride = "You may pay 5 life. If you do, counter Dash Hopes.",
            ),
        )
        description = "When you cast this spell, any player may pay 5 life. If a player does, counter Dash Hopes."
    }

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "68"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "\"Focus an enemy's mind on what's already gone, and it's easier to take away more.\"\n" +
            "—Holux, stronghold racketeer"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/814bcfc0-7539-4ed9-8b51-27e6a3ab9d9a.jpg?1783943155"

        ruling("2013-07-01", "A player can't choose to pay 5 life unless they actually have 5 or more life to pay.")
        ruling("2007-02-01", "When this spell is cast, its \"when you cast\" ability triggers and goes on the stack on top of it.")
        ruling("2007-02-01", "As the triggered ability resolves, the active player gets the option to perform the action. If that player declines, the next player in turn order gets the option. As soon as any player performs the action, the spell is countered, but the remaining players still get the option. If all players decline, the spell remains on the stack.")
    }
}
