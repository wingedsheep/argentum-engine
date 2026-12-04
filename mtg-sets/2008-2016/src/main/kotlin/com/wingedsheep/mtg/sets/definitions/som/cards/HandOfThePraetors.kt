package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Hand of the Praetors — Scars of Mirrodin #66
 * {3}{B} · Creature — Phyrexian Zombie · 3/2
 *
 * Infect
 * Other creatures you control with infect get +1/+1.
 * Whenever you cast a creature spell with infect, target player gets a poison counter.
 *
 * The lord reads infect off projected keywords (Sprite Noble's shape), so a creature granted infect
 * is pumped too. The cast trigger checks the spell on the stack, where the keyword matcher falls
 * back to the card's own keywords.
 */
val HandOfThePraetors = card("Hand of the Praetors") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Zombie"
    power = 3
    toughness = 2
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "Other creatures you control with infect get +1/+1.\n" +
        "Whenever you cast a creature spell with infect, target player gets a poison counter."

    keywords(Keyword.INFECT)

    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(GameObjectFilter.Creature.withKeyword(Keyword.INFECT).youControl(), excludeSelf = true),
        )
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Creature.withKeyword(Keyword.INFECT))
        val player = target(Targets.Player)
        effect = Effects.AddCounters(CounterType.POISON, 1, player)
        description = "Whenever you cast a creature spell with infect, target player gets a poison counter."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Izzy"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/94ca493e-f09b-4b11-bb47-0562dfc203ca.jpg?1783941730"
    }
}
