package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Intimidator Initiate
 * {R}
 * Creature — Goblin Shaman
 * 1 / 1
 *
 * Whenever a player casts a red spell, you may pay {1}. If you do, target creature can't block
 * this turn.
 *
 * - Same shape as the other SHM Initiates (Apothecary Initiate, Drowner Initiate):
 *   `Triggers.anyPlayer.casts(...)` with an [Effects.MayPay] gate; the payoff is
 *   [Effects.CantBlock] on the targeted creature until end of turn.
 */
val IntimidatorInitiate = card("Intimidator Initiate") {
    manaCost = "{R}"
    typeLine = "Creature — Goblin Shaman"
    power = 1
    toughness = 1
    oracleText = "Whenever a player casts a red spell, you may pay {1}. If you do, target creature can't block this turn."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.Any.withColor(Color.RED))
        val creature = target(TargetFilter.Creature)
        effect = Effects.MayPay(
            cost = ManaCost.parse("{1}"),
            then = Effects.CantBlock(creature)
        )
        description = "Whenever a player casts a red spell, you may pay {1}. If you do, target creature can't block this turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "96"
        artist = "Ralph Horsley"
        flavorText = "Don't stand in his way, for his way is full of pointy things and fire."
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c19dd557-dd49-450d-8446-71ce351d4f52.jpg"
    }
}
