package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SereneMaster = card("Serene Master") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Monk"
    power = 0
    toughness = 2
    oracleText = "Whenever this creature blocks, exchange its power and the power of target creature it's blocking " +
        "until end of combat."

    triggeredAbility {
        trigger = Triggers.self.blocks()
        val attacker = target(TargetFilter(GameObjectFilter.Creature.blockedBySource()))
        effect = Effects.If(
            Conditions.SourceMatches(GameObjectFilter.Creature.onBattlefield()),
            Effects.Pipeline {
                // Read both powers before either base value changes.
                val mine = storeNumber(DynamicAmounts.sourcePower())
                val theirs = storeNumber(DynamicAmounts.powerOf(attacker))
                run(Effects.SetBasePower(EffectTarget.Self, theirs.amount, Duration.EndOfCombat))
                run(Effects.SetBasePower(attacker, mine.amount, Duration.EndOfCombat))
            },
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Mark Zug"
        flavorText = "\"A great warrior studies many different disciplines and takes the best from each.\"\n—Gideon Jura"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06223a09-a32c-4c60-86a1-f8f7bf5a7cdd.jpg?1783939689"
        ruling("2013-10-17", "The exchange is made only if both Serene Master and the target creature are on the battlefield when the ability resolves.")
        ruling("2013-10-17", "Any power-modifying effects, counters, Auras, or Equipment will apply to the creatures’ new powers. For example, say Serene Master is enchanted with Lightning Talons, which gives it +3/+0, and it blocks a 5/5 creature. After the exchange, Serene Master would be an 8/2 creature (its power became 5, which was then modified by Lightning Talons), and the other creature would be 3/5.")
        ruling("2013-10-17", "If Serene Master blocks multiple creatures, its ability will trigger only once, and it will exchange power with only the target creature. (Note that Serene Master can’t block multiple creatures normally.)")
        ruling("2013-10-17", "When Serene Master’s ability resolves, its power becomes equal to the former power of the target creature. At the same time, that creature’s power will become equal to Serene Master’s former power.")
    }
}
