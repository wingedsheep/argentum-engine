package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TideShaper = card("Tide Shaper") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Wizard"
    power = 1
    toughness = 1
    oracleText = "Kicker {1} (You may pay an additional {1} as you cast this spell.)\n" +
        "When this creature enters, if it was kicked, target land becomes an Island for as long as this creature remains on the battlefield.\n" +
        "This creature gets +1/+1 as long as an opponent controls an Island."

    keywordAbility(KeywordAbility.kicker("{1}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasKicked
        val x = target(TargetFilter.Land)
        effect = Effects.SetLandType("Island", x, Duration.WhileSourceOnBattlefield())
    }

    staticAbility {
        ability = ModifyStats(1, 1, Filters.Self)
        condition = Conditions.OpponentControls(GameObjectFilter.Land.withSubtype("Island"))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "72"
        artist = "Lie Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2ff414bc-6736-428b-bb60-9d62793a5ae5.jpg?1783926867"
        ruling("2021-06-18", "A land that becomes an Island gains \"{T}: Add {U}\" and loses all other abilities. It loses any other land types, but it doesn't lose any types or supertypes, such as creature, legendary, or snow.")
        ruling("2021-06-18", "If Tide Shaper leaves the battlefield before its triggered ability resolves, the target land will not become an Island.")
        ruling("2021-06-18", "Tide Shaper will get +1/+1 as long as an opponent controls any land with the Island land type, not just ones named Island.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
    }
}
