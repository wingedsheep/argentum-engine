package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val StormscapeBattlemage = card("Stormscape Battlemage") {
    manaCost = "{2}{U}"
    colorIdentity = "WUB"
    typeLine = "Creature — Metathran Wizard"
    power = 2
    toughness = 2
    oracleText = "Kicker {W} and/or {2}{B} (You may pay an additional {W} and/or {2}{B} as you cast this spell.)\n" +
        "When this creature enters, if it was kicked with its {W} kicker, you gain 3 life.\n" +
        "When this creature enters, if it was kicked with its {2}{B} kicker, destroy target nonblack " +
        "creature. That creature can't be regenerated."

    keywordAbility(KeywordAbility.kicker("{W}"))
    keywordAbility(KeywordAbility.kicker("{2}{B}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasKickedWithFirstKicker
        effect = Effects.GainLife(3)
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasKickedWithSecondKicker
        target(TargetFilter.Creature.notColor(Color.BLACK))
        effect = Effects.Pipeline {
            destroy(gather(CardSource.ChosenTargets), noRegenerate = true)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "35"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d46a39d-c6f4-4281-b31f-f0a0c9fba887.jpg?1783945624"
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
    }
}
