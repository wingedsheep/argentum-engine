package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AdmiralBrassUnsinkable = card("Admiral Brass, Unsinkable") {
    manaCost = "{2}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Human Pirate"
    power = 3
    toughness = 3
    oracleText = "When Admiral Brass enters, mill four cards.\n" +
        "At the beginning of combat on your turn, you may return target Pirate creature card from your " +
        "graveyard to the battlefield with a finality counter on it. It has base power and toughness 4/4. " +
        "It gains haste until end of turn. (If a creature with a finality counter on it would die, exile " +
        "it instead.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Library.mill(4)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        optional = true
        val t = target(TargetFilter(GameObjectFilter.Creature.withSubtype("Pirate").ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.Move(
            t,
            Zone.BATTLEFIELD,
            fromZone = Zone.GRAVEYARD,
            addCounterType = CounterType.FINALITY,
            entersWith = EntersWithCharacteristics(power = 4, toughness = 4)
        ) then
            Effects.GrantKeyword(Keyword.HASTE, t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Jason Rainville"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bdc2d492-9d1e-4543-8b9c-c66ee67992ce.jpg?1783913937"
        ruling("2023-11-10", "Finality counters work on any permanent, not only creatures. If a permanent with a finality counter on it would be put into a graveyard from the battlefield, exile it instead.")
        ruling("2023-11-10", "Finality counters don't stop permanents from going to zones other than the graveyard from the battlefield. For example, if a permanent with a finality counter on it would be put into its owner's hand from the battlefield, it does so normally.")
        ruling("2023-11-10", "Multiple finality counters on a single permanent are redundant.")
        ruling("2023-11-10", "Finality counters aren't keyword counters, and a finality counter doesn't give any abilities to the permanent it's on. If that permanent loses its abilities and then would go to a graveyard, it will still be exiled instead.")
        ruling("2023-11-10", "Admiral Brass, Unsinkable's effect will overwrite any previous effects that set the returned creature's power and toughness to specific numbers. Effects that otherwise modify the returned creature's power and toughness will still apply no matter when they took effect. The same is true for +1/+1 counters.")
    }
}
