package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Punishing Fire
 * {1}{R}
 * Instant
 * Punishing Fire deals 2 damage to any target.
 * Whenever an opponent gains life, you may pay {R}. If you do, return this card from your
 * graveyard to your hand.
 *
 * The recursion functions only from the graveyard (`triggerZone = GRAVEYARD`), the same shape as
 * Pyre Zombie and Nether Traitor. If the card has left the graveyard by resolution you may still
 * pay {R}, but nothing returns (ruling 2009-10-01).
 */
val PunishingFire = card("Punishing Fire") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Punishing Fire deals 2 damage to any target.\n" +
        "Whenever an opponent gains life, you may pay {R}. If you do, return this card from your graveyard to your hand."

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(2, t)
    }

    triggeredAbility {
        trigger = Triggers.anOpponent.gainsLife()
        triggerZone = Zone.GRAVEYARD
        effect = Effects.MayPay(
            cost = ManaCost.parse("{R}"),
            then = Effects.ReturnToHandFromGraveyard(EffectTarget.Self),
        )
        description = "Whenever an opponent gains life, you may pay {R}. If you do, return Punishing Fire " +
            "from your graveyard to your hand."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "142"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/56e76f1c-5a07-455a-a3df-4c45b5b25b82.jpg?1783942141"
        ruling(
            "2009-10-01",
            "Punishing Fire's triggered ability triggers only if it's already in your graveyard at the time an " +
                "opponent gains life. For example, you can cast it in response to a spell or ability that will " +
                "cause an opponent to gain life. In that case, Punishing Fire will resolve first, so it will be in " +
                "the graveyard by the time the opponent gains life. However, if you wait until an opponent actually " +
                "gains life and then cast Punishing Fire, you won't be able to return it to your hand at that time."
        )
        ruling("2009-10-01", "You choose whether to pay {R} as the triggered ability resolves.")
        ruling(
            "2009-10-01",
            "If Punishing Fire has left your graveyard by the time its triggered ability resolves, you may still " +
                "pay {R}, but you won't return it to your hand. This is true even if Punishing Fire has left your " +
                "graveyard and returned to it by the time its triggered ability resolves."
        )
    }
}
