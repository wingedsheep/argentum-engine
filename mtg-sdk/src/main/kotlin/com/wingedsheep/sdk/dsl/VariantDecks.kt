package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.TriggerSpec
import com.wingedsheep.sdk.scripting.VariantEventKind
import com.wingedsheep.sdk.scripting.effects.VariantDeckEffect
import com.wingedsheep.sdk.scripting.effects.VariantDeckEffect.Operation

object VariantTriggers {
    private fun self(kind: VariantEventKind) = TriggerSpec(EventPattern.Variant(kind))
    fun planeswalkTo() = self(VariantEventKind.ARRIVE)
    fun planeswalkAway() = self(VariantEventKind.DEPART)
    fun encounter() = self(VariantEventKind.ENCOUNTER)
    fun chaos() = self(VariantEventKind.CHAOS)
    fun planarDieRolled() = self(VariantEventKind.ROLL)
    fun planarDieBlank() = self(VariantEventKind.BLANK)
    fun setInMotion() = self(VariantEventKind.MOTION)
    fun nonOngoingSchemeSetInMotion() =
        TriggerSpec(EventPattern.Variant(VariantEventKind.NON_ONGOING_MOTION), TriggerBinding.ANY)
}

object VariantEffects {
    fun recordMode(modeId: String) = VariantDeckEffect(Operation.RECORD_MODE, modeId)
    fun planeswalk() = VariantDeckEffect(Operation.PLANESWALK)
    fun chaos() = VariantDeckEffect(Operation.CHAOS)
    fun chaosOnNextPlane() = VariantDeckEffect(Operation.NEXT_CHAOS)
    fun addPlane() = VariantDeckEffect(Operation.ADD_PLANE)
    fun mergePlanes() = VariantDeckEffect(Operation.MERGE)
    fun blanksAreChaos() = VariantDeckEffect(Operation.BLANKS_CHAOS)
    fun replacePlaneswalkWithChaosUntilNextTurn() = VariantDeckEffect(Operation.WALK_CHAOS)
    fun abandonScheme() = VariantDeckEffect(Operation.ABANDON)
    fun repeatScheme() = VariantDeckEffect(Operation.REPEAT)
    fun tripleNextScheme() = VariantDeckEffect(Operation.TRIPLE)
}
