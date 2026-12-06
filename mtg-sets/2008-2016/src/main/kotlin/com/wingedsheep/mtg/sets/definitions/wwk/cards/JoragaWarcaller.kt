package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Joraga Warcaller
 * {G}
 * Creature — Elf Warrior
 * 1/1
 *
 * Multikicker {1}{G}
 * This creature enters with a +1/+1 counter on it for each time it was kicked.
 * Other Elf creatures you control get +1/+1 for each +1/+1 counter on this creature.
 *
 * Entering counters as [GnarlidPack]; the lord reads the live +1/+1 counter total via
 * [DynamicAmounts.countersOnSelf] (as [com.wingedsheep.mtg.sets.definitions.inv.cards.KangeeAerieKeeper]),
 * so counters from any source count, per the 2010-03-01 ruling.
 */
val JoragaWarcaller = card("Joraga Warcaller") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Warrior"
    power = 1
    toughness = 1
    oracleText = "Multikicker {1}{G} (You may pay an additional {1}{G} any number of times as you cast this spell.)\n" +
        "This creature enters with a +1/+1 counter on it for each time it was kicked.\n" +
        "Other Elf creatures you control get +1/+1 for each +1/+1 counter on this creature."

    keywordAbility(KeywordAbility.multikicker("{1}{G}"))

    replacementEffect(
        EntersWithDynamicCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            count = DynamicAmounts.castChoice(ChoiceSlot.KICKED)
        )
    )

    staticAbility {
        val counters = DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE)
        ability = GrantDynamicStats(
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype("Elf").youControl(), excludeSelf = true),
            powerBonus = counters,
            toughnessBonus = counters
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "106"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/6/5/650200df-4408-4d2c-97b0-ef4cd744196c.jpg?1783942043"
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2010-03-01", "The last ability counts the total number of +1/+1 counters on Joraga Warcaller, not just the ones placed on it as a result of its \"enters\" ability.")
    }
}
