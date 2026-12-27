package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SunscapeBattlemage = card("Sunscape Battlemage") {
    manaCost = "{2}{W}"
    colorIdentity = "WUG"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "Kicker {1}{G} and/or {2}{U} (You may pay an additional {1}{G} and/or {2}{U} as you cast this " +
        "spell.)\n" +
        "When this creature enters, if it was kicked with its {1}{G} kicker, destroy target creature with " +
        "flying.\n" +
        "When this creature enters, if it was kicked with its {2}{U} kicker, draw two cards."

    keywordAbility(KeywordAbility.kicker("{1}{G}"))
    keywordAbility(KeywordAbility.kicker("{2}{U}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasKickedWithFirstKicker
        val flier = target(TargetFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.Destroy(flier)
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasKickedWithSecondKicker
        effect = Effects.DrawCards(2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "Tony Szczudlo"
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a85e590f-0a4a-4ad0-b8ef-d3a18edadc05.jpg?1783945628"
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
    }
}
