package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Modular N. Only the entry replacement uses N. Each instance targets an artifact creature
 * when it triggers and offers to put the source's last known +1/+1 counters on it at resolution.
 */
fun CardBuilder.modular(count: Int) {
    keywordAbility(KeywordAbility.modular(count))
    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, count = count, selfOnly = true))
    triggeredAbility {
        trigger = Triggers.self.dies()
        val heir = target(TargetFilter(GameObjectFilter.ArtifactCreature))
        optional = true
        effect = Effects.AddDynamicCounters(
            CounterType.PLUS_ONE_PLUS_ONE,
            DynamicAmounts.lastKnownPlusOneCounters(),
            heir,
            fromKeyword = com.wingedsheep.sdk.core.Keyword.MODULAR
        )
        description = "When this creature dies, you may put its +1/+1 counters on target artifact creature."
    }
}
