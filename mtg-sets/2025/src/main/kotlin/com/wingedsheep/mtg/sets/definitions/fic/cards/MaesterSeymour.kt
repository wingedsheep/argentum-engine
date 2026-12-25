package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val MaesterSeymour = card("Maester Seymour") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Elf Cleric"
    power = 1
    toughness = 3
    oracleText = "At the beginning of combat on your turn, put a number of +1/+1 counters equal to Maester " +
        "Seymour's power on another target creature you control.\n" +
        "{3}{G}{G}: Monstrosity X, where X is the number of counters among creatures you control. (If this " +
        "creature isn't monstrous, put X +1/+1 counters on it and it becomes monstrous.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter.OtherCreatureYouControl)
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.sourcePower(), t)
    }

    activatedAbility {
        cost = Costs.Mana("{3}{G}{G}")
        effect = Effects.Monstrosity(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).totalCounters())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Norikatsu Miyoshi"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6a4267b-aa76-4dec-bc72-252236c44968.jpg?1783906351"
        ruling("2025-06-06", "The value of X is determined only once, as Maester Seymour's last ability resolves.")
        ruling("2025-06-06", "Once a creature becomes monstrous, it can't become monstrous again. If the creature is already monstrous when the monstrosity ability resolves, nothing happens.")
        ruling("2025-06-06", "If Maester Seymour is no longer on the battlefield when its first ability resolves, use its power as it last existed on the battlefield to determine how many +1/+1 counters to put on the target creature.")
        ruling("2025-06-06", "Monstrous isn't an ability that a creature has. It's just something true about that creature. If the creature stops being a creature or loses its abilities, it will continue to be monstrous.")
    }
}
