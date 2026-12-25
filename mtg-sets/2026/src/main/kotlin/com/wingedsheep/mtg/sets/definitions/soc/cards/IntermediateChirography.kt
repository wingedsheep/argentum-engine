package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player

val IntermediateChirography = card("Intermediate Chirography") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Class"
    oracleText = "(Gain the next level as a sorcery to add its ability.)\n" +
        "When this Class enters, create a 2/1 white and black Inkling creature token with flying.\n" +
        "{1}{B}: Level 2\n" +
        "Whenever you lose life for the first time each turn, put a +1/+1 counter on target creature you " +
        "control.\n" +
        "{2}{B}: Level 3\n" +
        "At the beginning of each end step, if a modified creature died under your control this turn, " +
        "create a 2/1 white and black Inkling creature token with flying. (Equipment, Auras you control, " +
        "and counters are modifications.)"

    val inkling = Effects.CreateToken(
        power = 2, toughness = 1, count = 1,
        creatureTypes = setOf("Inkling"),
        colors = setOf(Color.WHITE, Color.BLACK),
        keywords = setOf(Keyword.FLYING),
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b2ef67fc-b544-4fb3-8362-a29d4533fdd7.jpg?1783903569"
    )

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = inkling
    }

    classLevel(2, "{1}{B}") {
        triggeredAbility {
            trigger = Triggers.you.losesLife(firstTimeEachTurn = true)
            val t = target(TargetFilter.CreatureYouControl)
            effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
        }
    }

    classLevel(3, "{2}{B}") {
        triggeredAbility {
            trigger = Triggers.anyPlayer.beginningOf(Step.END)
            interveningIf = Conditions.CompareAmounts(
                DynamicAmounts.creaturesDiedThisTurnMatching(
                    GameObjectFilter.Creature.withStatePredicate(StatePredicate.IsModified), Player.You
                ), ComparisonOperator.GTE, 1
            )
            effect = inkling
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d60c64aa-57a9-4082-82f4-af0d89c1a52d.jpg?1783903857"
        ruling("2026-03-20", "A creature that is equipped is considered modified no matter who controls the Equipment that's attached to it.")
        ruling("2026-03-20", "Intermediate Chirography's level 3 ability will check as your end step starts to see if any modified creatures died under your control this turn. If none did, the ability won't trigger at all. It's not possible to cause creatures to die during your end step in time to have the ability trigger.")
        ruling("2026-03-20", "Intermediate Chirography's level 2 ability triggers just once for your first life-losing event on each turn, no matter how much life you lose.")
        ruling("2026-03-20", "A creature with a counter on it is considered modified no matter what kind of counter it is or which player put it on that creature.")
        ruling("2026-03-20", "If you lose life during a turn before Intermediate Chirography has its level 2 ability, that ability won't trigger that turn even if you lose life again later in the turn.")
        ruling("2026-03-20", "An Aura controlled by another player does not cause a creature you control to be modified.")
    }
}
