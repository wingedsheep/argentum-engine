package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.partnerWith
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ToothyImaginaryFriend = card("Toothy, Imaginary Friend") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Illusion"
    power = 1
    toughness = 1
    oracleText = "Partner with Pir, Imaginative Rascal (When this creature enters, target player may put Pir into their hand from their library, then shuffle.)\n" +
        "Whenever you draw a card, put a +1/+1 counter on Toothy.\n" +
        "When Toothy leaves the battlefield, draw a card for each +1/+1 counter on it."

    partnerWith("Pir, Imaginative Rascal")

    triggeredAbility {
        trigger = Triggers.you.draws()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.DrawCards(DynamicAmounts.lastKnownSourceCounters(CounterType.PLUS_ONE_PLUS_ONE))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Zoltan Boros"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/ebdf2f50-f69a-47c4-a75f-ff55781bb0c8.jpg?1783934877"
        ruling("2018-06-08", "If a spell or ability causes you to put cards in your hand without specifically using the word \"draw,\" Toothy's middle ability won't trigger.")
        ruling("2018-06-08", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from one of them, not from both of them combined. Command Beacon's effect puts one into your hand from the command zone, not both.")
        ruling("2018-06-08", "The triggered ability of the \"partner with\" keyword still triggers in a Commander game. If your other commander has somehow ended up in your library, you can find it. You can also target another player who might have that card in their library.")
        ruling("2018-06-08", "If you draw multiple cards, Toothy's middle ability triggers that many times. If your team also controls Pir, each of those resolving triggered abilities puts two +1/+1 counters on Toothy.")
        ruling("2018-06-08", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Khorvath and Sylvia are your commanders, your deck may contain cards with red and/or white in their color identity, but not blue, black, or green.")
        ruling("2018-06-08", "The second ability represented by the \"partner with [name]\" keyword modifies the rules for deck construction in the Commander variant and has no function outside of that variant. If a legendary creature card with \"partner with [name]\" is designated as your commander, the named legendary creature card can also be designated as your commander. For more information on the Commander variant, please visit Wizards.com/Commander.")
        ruling("2018-06-08", "\"Partner with [name]\" represents two abilities. The first is a triggered ability: \"When this permanent enters the battlefield, target player may search their library for a card named [name], reveal it, put it into their hand, then shuffle their library.\"")
        ruling("2018-06-08", "Note that the target player searches their library (which may be affected by effects such as that of Stranglehold) and that the card they find is revealed, even though these words aren't included in the ability's reminder text.")
        ruling("2018-06-08", "If enough -1/-1 counters are put on Toothy at the same time to make its toughness 0 or less, the number of +1/+1 counters on it before it got any -1/-1 counters will be used to determine how many cards you draw. For example, if there are two +1/+1 counters on Toothy and it gets three -1/-1 counters, you'll draw two cards.")
        ruling("2018-06-08", "To have two commanders, both must have the partner ability (featured in the Magic: The Gathering—Commander™ (2016 Edition) set) or corresponding \"partner with\" abilities as the game begins. A creature with a \"partner with\" ability can't partner with any creature other than its designated partner. Losing a partner ability during the game doesn't cause either to cease to be your commander.")
        ruling("2018-06-08", "Both commanders start in the command zone, and the remaining 98 cards of your deck are shuffled to become your library.")
        ruling("2018-06-08", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
    }
}
