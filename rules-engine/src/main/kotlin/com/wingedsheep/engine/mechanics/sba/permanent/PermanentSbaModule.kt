package com.wingedsheep.engine.mechanics.sba.permanent

import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.mechanics.sba.StateBasedActionCheck
import com.wingedsheep.engine.mechanics.sba.StateBasedActionModule
import com.wingedsheep.engine.registry.CardRegistry

class PermanentSbaModule(
    private val zones: ZoneTransitionService,
    private val decisionHandler: DecisionHandler,
    private val cardRegistry: CardRegistry
) : StateBasedActionModule {
    override fun checks(): List<StateBasedActionCheck> = listOf(
        DayNightCheck(cardRegistry),
        TransformCopyCheck(cardRegistry, zones.predicateEvaluator),
        TransformAttachCheck(cardRegistry, zones.predicateEvaluator),
        EndedDurationExpiryCheck(),
        AttachedCopyExpiryCheck(cardRegistry),
        AttackedPermanentRemovedFromCombatCheck(),
        PlaneswalkerLoyaltyCheck(zones),
        BattleDefenseCheck(zones),
        BattleProtectorCheck(zones),
        SectorAssignmentCheck(),
        LegendRuleCheck(decisionHandler, cardRegistry, predicateEvaluator = zones.predicateEvaluator),
        WorldRuleCheck(zones),
        CounterAnnihilationCheck(),
        CounterLimitCheck(),
        UnattachedAurasCheck(zones, cardRegistry),
        SoulbondPairingCheck(),
        SagaSacrificeCheck(zones, cardRegistry),
        LinkedExileLookLatchCheck(cardRegistry),
        CommanderZoneChoiceCheck(decisionHandler),
    )
}
