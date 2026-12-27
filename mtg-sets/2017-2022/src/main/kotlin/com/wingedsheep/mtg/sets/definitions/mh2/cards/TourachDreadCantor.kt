package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TourachDreadCantor = card("Tourach, Dread Cantor") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Cleric"
    power = 2
    toughness = 1
    oracleText = "Kicker {B}{B} (You may pay an additional {B}{B} as you cast this spell.)\n" +
        "Protection from white\n" +
        "Whenever an opponent discards a card, put a +1/+1 counter on Tourach.\n" +
        "When Tourach enters, if it was kicked, target opponent discards two cards at random."

    keywordAbility(KeywordAbility.kicker("{B}{B}"))

    keywordAbility(KeywordAbility.protectionFrom(Color.WHITE))

    triggeredAbility {
        trigger = Triggers.anOpponent.discards()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasKicked
        val x = target(Targets.Opponent)
        effect = Patterns.Hand.discardRandom(2, x)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "102"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3526751-0101-4d91-a496-c53cd92326e0.jpg?1783926855"
        ruling("2021-06-18", "Triggered abilities are put on the stack in turn order, starting with the player whose turn it is. For example, if an opponent discards a card with madness during your turn, the madness trigger will resolve before Tourach's ability can put a +1/+1 counter on it. If they discard it during their turn, Tourach's ability puts a +1/+1 counter on it before they can cast the spell.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
    }
}
