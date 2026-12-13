package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownLookScope
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Intet, the Dreamer
 * {3}{G}{U}{R}
 * Legendary Creature — Dragon
 * 6/6
 * Flying
 * Whenever Intet deals combat damage to a player, you may pay {2}{U}. If you do, exile the top card
 * of your library face down. You may look at that card for as long as it remains exiled. You may
 * play that card without paying its mana cost for as long as Intet remains on the battlefield.
 *
 * The look is granted on its own rather than through the play permission, because the two have
 * different lifetimes: the look lasts as long as the card is exiled, while the permission belongs
 * to this Intet and is never created if Intet is already gone.
 */
val IntetTheDreamer = card("Intet, the Dreamer") {
    manaCost = "{3}{G}{U}{R}"
    colorIdentity = "GUR"
    typeLine = "Legendary Creature — Dragon"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "Whenever Intet deals combat damage to a player, you may pay {2}{U}. If you do, exile the " +
        "top card of your library face down. You may look at that card for as long as it remains " +
        "exiled. You may play that card without paying its mana cost for as long as Intet remains " +
        "on the battlefield."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.MayPay(
            cost = Effects.PayMana("{2}{U}"),
            then = Effects.Pipeline {
                val dreamed = gather(CardSource.TopOfLibrary(1))
                exile(dreamed, faceDown = FaceDownMode.HIDDEN)
                run(Effects.LookAtFaceDown(
                    dreamed.asTarget,
                    FaceDownLookScope.SINGLE_TARGET
                ))
                val expiry = MayPlayExpiry.WhileSourceOnBattlefield("Intet")
                run(Effects.GrantMayPlayFromExile(dreamed, expiry))
                run(Effects.GrantPlayWithoutPayingCost(dreamed, expiry))
            }
        )
        description = "Whenever Intet deals combat damage to a player, you may pay {2}{U}. If you do, exile " +
            "the top card of your library face down. You may look at that card for as long as it remains " +
            "exiled. You may play that card without paying its mana cost for as long as Intet remains on " +
            "the battlefield."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "158"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/3/9/394e4fe9-2bb0-4a5c-bf10-b72b519d5226.jpg?1783943134"
        ruling("2007-02-01", "After Intet leaves the battlefield, if a card exiled this way is still exiled, you may still look at it. You won't be able to play it, though.")
        ruling("2007-02-01", "Once you play a card this way, it leaves the Exile zone and goes to the stack. You won't be able to play it again.")
    }
}
