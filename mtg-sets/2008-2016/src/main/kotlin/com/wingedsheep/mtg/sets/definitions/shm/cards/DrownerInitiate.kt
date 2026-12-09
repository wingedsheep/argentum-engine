package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Drowner Initiate
 * {U}
 * Creature — Merfolk Wizard
 * 1 / 1
 *
 * Whenever a player casts a blue spell, you may pay {1}. If you do, target player mills two cards.
 *
 * - Same shape as the other SHM Initiates (Apothecary Initiate): `Triggers.anyPlayer.casts(...)`
 *   with an [Effects.MayPay] gate; the payoff is [Patterns.Library.mill] on the targeted player.
 */
val DrownerInitiate = card("Drowner Initiate") {
    manaCost = "{U}"
    typeLine = "Creature — Merfolk Wizard"
    power = 1
    toughness = 1
    oracleText = "Whenever a player casts a blue spell, you may pay {1}. If you do, target player mills two cards."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.Any.withColor(Color.BLUE))
        val player = target(Targets.Player)
        effect = Effects.MayPay(
            cost = ManaCost.parse("{1}"),
            then = Patterns.Library.mill(2, player)
        )
        description = "Whenever a player casts a blue spell, you may pay {1}. If you do, target player mills two cards."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "36"
        artist = "E. M. Gist"
        flavorText = "Nothing satisfies a merrow as much as drowning what it cannot have."
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28accc5f-63a5-47d0-b0e6-747aa0aa43e5.jpg"
    }
}
