package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Quest for the Goblin Lord
 * {R}
 * Enchantment
 *
 * Whenever a Goblin you control enters, you may put a quest counter on this enchantment.
 * As long as this enchantment has five or more quest counters on it, creatures you control
 * get +2/+0.
 */
val QuestForTheGoblinLord = card("Quest for the Goblin Lord") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a Goblin you control enters, you may put a quest counter on this enchantment.\n" +
        "As long as this enchantment has five or more quest counters on it, creatures you control get +2/+0."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Goblin").youControl()).enters()
        optional = true
        effect = Effects.AddCounters(CounterType.QUEST, 1, EffectTarget.Self)
    }

    staticAbility {
        condition = Conditions.SourceCounterCountAtLeast(CounterType.QUEST, 5)
        ability = ModifyStats(+2, +0, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "86"
        artist = "Jesper Ejsing"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e23adb09-d216-47f5-a7d4-cb6a2ce48ada.jpg?1783942049"
    }
}
