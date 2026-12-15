package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Shivan Wumpus
 * {3}{R}
 * Creature — Beast
 * 6/6
 * Trample
 * When this creature enters, any player may sacrifice a land of their choice. If a player does,
 * put this creature on top of its owner's library.
 *
 * Brain Gorgers' shape: the 2007-02-01 ruling asks the active player first, then each other player
 * in turn order, and once someone sacrifices "all remaining players still get the option". So it is
 * a `ForEachPlayer(ActivePlayerFirst)` over a per-player `MayPay` — not `AnyPlayerMayPay`, which
 * stops asking at the first payer. Each iteration rebinds the controller, so the land comes from
 * (and the pick is offered to) the player being asked. A later payer's "put this creature on top"
 * finds the Wumpus already gone — `EffectTarget.Self` resolves to nothing once the source has
 * changed zones (CR 400.7) — so it does nothing, but their sacrifice still happens.
 */
val ShivanWumpus = card("Shivan Wumpus") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Beast"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "When this creature enters, any player may sacrifice a land of their choice. If a player does, " +
        "put this creature on top of its owner's library."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachPlayer(
            Player.ActivePlayerFirst,
            Effects.MayPay(
                cost = Effects.SacrificeOwn(GameObjectFilter.Land),
                then = Effects.PutOnTopOfLibrary(EffectTarget.Self),
                descriptionOverride = "You may sacrifice a land. If you do, put Shivan Wumpus on top of " +
                    "its owner's library.",
            ),
        )
        description = "When this creature enters, any player may sacrifice a land of their choice. " +
            "If a player does, put this creature on top of its owner's library."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "121"
        artist = "Ron Spears"
        flavorText = "It's easier to move the village than to divert the wumpus."
        imageUri = "https://cards.scryfall.io/normal/front/7/9/7958a1e5-b671-4ecb-95de-240ffaf5021e.jpg?1783943143"

        ruling("2007-02-01", "When Shivan Wumpus enters, first the active player gets the option to sacrifice a land. If they decline, the next player in turn order gets the option. If a player elects to sacrifice a land, Shivan Wumpus is put on top of its owner's library, but then all remaining players still get the option. If all players decline, then nothing happens and Shivan Wumpus stays on the battlefield.")
    }
}
