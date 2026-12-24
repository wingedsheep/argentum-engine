package com.wingedsheep.mtg.sets.definitions.c21

import com.wingedsheep.sdk.dsl.CardBuilder
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * The five Techniques use the same cast trigger. The caster completes their copy and any
 * retargeting before choosing an opponent. That opponent's copy resolves first.
 */
internal fun CardBuilder.demonstrate() {
    triggeredAbility {
        trigger = Triggers.self.isCast()
        description = "Demonstrate — You may copy this spell. If you do, choose an opponent to also copy it."
        effect = Effects.May(Effects.Pipeline {
            run(Effects.CopyTargetSpell(EffectTarget.TriggeringEntity))
            val opponent = selectTarget(
                Targets.Opponent, nonTargeting = true,
                prompt = "Choose an opponent to copy this spell.",
            )
            run(Effects.ForEachPlayer(opponent.asPlayers, Effects.CopyTargetSpell(EffectTarget.TriggeringEntity)))
        })
    }
}
