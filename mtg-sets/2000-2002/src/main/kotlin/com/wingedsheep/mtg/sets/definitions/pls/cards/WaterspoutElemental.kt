package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val WaterspoutElemental = card("Waterspout Elemental") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental"
    power = 3
    toughness = 4
    oracleText = "Kicker {U} (You may pay an additional {U} as you cast this spell.)\n" +
        "Flying\n" +
        "When this creature enters, if it was kicked, return all other creatures to their owners' hands " +
        "and you skip your next turn."

    keywordAbility(KeywordAbility.kicker("{U}"))
    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasKicked
        effect = Patterns.Group.returnAllToHand(GroupFilter.AllOtherCreatures) then Effects.SkipNextTurn()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Mark Romanoski"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/425156e6-8eee-4bff-8f2f-86edd9a4f73b.jpg?1783945622"
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2004-10-04", "It affects your creatures as well as your opponent's.")
    }
}
