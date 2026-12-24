package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OutOfTime = card("Out of Time") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, untap all creatures, then those creatures phase out until this " +
        "enchantment leaves the battlefield. Put a time counter on this enchantment for each creature that " +
        "phased out this way.\n" +
        "Vanishing (At the beginning of your upkeep, remove a time counter from this enchantment. When the " +
        "last is removed, sacrifice it.)"

    keywords(Keyword.VANISHING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature)
            run(Effects.TapCollection(creatures, tap = false))
            run(Effects.ForEachInCollection(creatures, Effects.PhaseOutUntilLeaves(EffectTarget.IterationEntity)))
            run(Effects.AddDynamicCounters(CounterType.TIME, creatures.count, EffectTarget.Self))
        }
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.PhaseInLinkedToSource()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Tobias Kwan"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/053d6b3b-72d4-4a55-a79e-0a601aecf108.jpg?1783926888"
        ruling("2021-06-18", "If there are no creatures on the battlefield when Out of Time's triggered ability resolves, nothing phases out and Out of Time won't get any time counters. It will remain on the battlefield and won't be sacrificed, since the last time counter will never be removed.")
        ruling("2021-06-18", "While a permanent is phased out, it's treated as though it doesn't exist. It can't be the target of spells or abilities, its static abilities have no effect on the game, its triggered abilities can't trigger, it can't attack or block, and so on.")
        ruling("2021-06-18", "If Out of Time leaves the battlefield before its enter the battlefield trigger resolves, creatures will untap, but they won't phase out.")
        ruling("2021-06-18", "Any one-shot effects that are waiting \"until [this] leaves the battlefield,\" such as that of Banisher Priest, won't happen when a permanent phases out.")
        ruling("2021-06-18", "Choices made for permanents as they entered the battlefield are remembered when they phase in.")
        ruling("2021-06-18", "Each Aura and Equipment attached to a permanent that's phasing out also phases out. They will phase in with that permanent and still be attached to it. Similarly, permanents that phase out with counters phase in with those counters.")
        ruling("2021-06-18", "Any continuous effects with a \"for as long as\" duration, such as that of Tide Shaper, ignore phased-out objects. Any such effects will expire if their conditions are no longer met after ignoring the phased-out objects.")
        ruling("2021-06-18", "If Out of Time happens to be a creature when its enter the battlefield trigger resolves, it will phase out along with all other creatures. You'll never remove the last counter since it's phased out, so all creatures will remain phased out indefinitely.")
        ruling("2021-06-18", "A creature phased out by Out of Time doesn't phase in during its controller's untap step as normal.")
        ruling("2021-06-18", "Phasing out doesn't cause any \"leaves the battlefield\" abilities to trigger. Similarly, phasing in won't cause any \"enters the battlefield\" abilities to trigger.")
    }
}
