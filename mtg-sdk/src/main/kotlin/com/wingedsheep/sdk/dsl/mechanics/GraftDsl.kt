package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Add Graft [n] (CR 702.58) — the display keyword plus the two abilities it abbreviates:
 *
 * > **CR 702.58a** — "Graft N" means "This permanent enters with N +1/+1 counters on it" and
 * > "Whenever another creature enters, if this permanent has a +1/+1 counter on it, you may move a
 * > +1/+1 counter from this permanent onto that creature."
 *
 * Pure composition: an [EntersWithCounters] replacement and an optional trigger on any other creature
 * entering, whoever controls it. The counter check is an intervening "if" (CR 603.4), so it is made
 * again on resolution, and the +1/+1 counter moved needn't be one graft put there. The permanent may be
 * a noncreature (Llanowar Reborn is a land). Each call adds both abilities, so several instances work
 * separately (CR 702.58b).
 */
fun CardBuilder.graft(n: Int) {
    require(n > 0) { "Graft N needs a positive N, got $n" }
    keywordAbility(KeywordAbility.Numeric(Keyword.GRAFT, n))
    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, count = n, selfOnly = true))
    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).enters()
        interveningIf = Conditions.SourceHasCounter(CounterType.PLUS_ONE_PLUS_ONE)
        effect = Effects.May(
            Effects.MoveCounters(
                counterType = CounterType.PLUS_ONE_PLUS_ONE,
                amount = DynamicAmounts.fixed(1),
                source = EffectTarget.Self,
                destination = EffectTarget.TriggeringEntity,
            ),
            prompt = "Move a +1/+1 counter from this permanent onto that creature?",
        )
        description = "Graft $n (Whenever another creature enters, if this permanent has a +1/+1 counter " +
            "on it, you may move a +1/+1 counter from this permanent onto that creature.)"
    }
}
