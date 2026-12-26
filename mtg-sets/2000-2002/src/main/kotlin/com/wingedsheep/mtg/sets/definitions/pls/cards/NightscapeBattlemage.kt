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

val NightscapeBattlemage = card("Nightscape Battlemage") {
    manaCost = "{2}{B}"
    colorIdentity = "UBR"
    typeLine = "Creature — Zombie Wizard"
    power = 2
    toughness = 2
    oracleText = "Kicker {2}{U} and/or {2}{R} (You may pay an additional {2}{U} and/or {2}{R} as you cast this " +
        "spell.)\n" +
        "When this creature enters, if it was kicked with its {2}{U} kicker, return up to two target " +
        "nonblack creatures to their owners' hands.\n" +
        "When this creature enters, if it was kicked with its {2}{R} kicker, destroy target land."

    keywordAbility(KeywordAbility.kicker("{2}{U}"))
    keywordAbility(KeywordAbility.kicker("{2}{R}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasKickedWithFirstKicker
        targets(TargetFilter.Creature.notColor(Color.BLACK), count = 2, optional = true)
        effect = Effects.Pipeline { toHand(gather(CardSource.ChosenTargets)) }
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasKickedWithSecondKicker
        val land = target(TargetFilter.Land)
        effect = Effects.Destroy(land)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "47"
        artist = "Andrew Goldhawk"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5389643-4cc0-4a17-bc2d-7f9b76d30f9f.jpg?1783945621"
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
    }
}
