package com.wingedsheep.engine.handlers.effects.life

import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.LifeChangedEvent
import com.wingedsheep.engine.handlers.EffectContext

/**
 * Names the controller of the resolving spell or ability as the cause of every life loss in this list,
 * for "whenever a spell or ability you control causes you to lose life" (Sahir, Visitor in Darkness).
 */
internal fun List<GameEvent>.lifeLossCausedBy(context: EffectContext): List<GameEvent> = map {
    if (it is LifeChangedEvent && it.newLife < it.oldLife && it.causeControllerId == null) {
        it.copy(causeControllerId = context.effectControllerId ?: context.controllerId)
    } else it
}
