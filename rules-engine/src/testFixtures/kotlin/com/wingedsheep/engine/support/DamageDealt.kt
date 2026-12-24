package com.wingedsheep.engine.support

import com.wingedsheep.engine.core.DamageDealtEvent
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.sdk.model.EntityId

/** How much damage [target] would really be dealt if [source] dealt it [amount] now. The game stays as it is. */
fun GameTestDriver.damageDealt(target: EntityId, amount: Int, source: EntityId? = null): Int =
    DamageUtils.dealDamageToTarget(zones, state, target, amount, source).events
        .filterIsInstance<DamageDealtEvent>().filter { it.targetId == target }.sumOf { it.amount }
