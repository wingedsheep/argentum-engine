package com.wingedsheep.gameserver.priority

import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.CrewVehicle
import com.wingedsheep.engine.core.CycleCard
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.mechanics.layers.StateProjector
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardFace
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.combat.BlockersDeclaredThisCombatComponent
import com.wingedsheep.engine.state.components.combat.BlockingComponent
import com.wingedsheep.engine.view.AdditionalCostInfo
import com.wingedsheep.engine.view.LegalActionInfo
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.AbilityIdentity
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import com.wingedsheep.engine.legalactions.OwnStackStop
import io.mockk.every
import io.mockk.mockk

/**
 * Type of stack item for test mocking.
 */
enum class StackItemType {
    ABILITY,
    TRIGGERED_ABILITY,
    PERMANENT_SPELL,
    AURA_SPELL,
    INSTANT_SORCERY,
    /**
     * A split-layout card (Omen / Adventure / MDFC) cast as its instant/sorcery face. The base
     * [CardComponent] still describes the permanent (creature) face — `isPermanent = true` — but the
     * spell carries `faceIndex`, and the registry resolves that face to an instant. The auto-pass
     * logic must treat it as a non-permanent spell and stop, not auto-resolve it like a creature.
     */
    OMEN_INSTANT_FACE
}

/**
 * Tests for the Arena-style AutoPassManager.
 *
 * These tests verify the 4 Rules:
 * - Rule 1: Meaningful Action Filter
 * - Rule 2: Opponent's Turn Compression
 * - Rule 3: My Turn Optimization
 * - Rule 4: Stack Response (Absolute Rule)
 */
class AutoPassManagerTest : FunSpec({
    // Registry that resolves split-card faces; configured per-test inside createMockState only for
    // the OMEN_INSTANT_FACE case. Relaxed so the unused getCard calls of other cases return null.
    val cardRegistry = mockk<CardRegistry>(relaxed = true)
    val autoPassManager = AutoPassManager(cardRegistry)
    val player1 = EntityId.generate()
    val player2 = EntityId.generate()

    fun createMockState(
        priorityPlayerId: EntityId?,
        activePlayerId: EntityId,
        step: Step,
        stackEmpty: Boolean = true,
        hasPendingDecision: Boolean = false,
        stackControllerId: EntityId? = null,
        stackItemType: StackItemType = StackItemType.ABILITY,
        blockersHaveBeenDeclared: Boolean = false,
        defendingPlayerId: EntityId? = null,
        hasAttackers: Boolean = false,
        stackAbilityIdentity: com.wingedsheep.sdk.scripting.AbilityIdentity? = null,
        priorityPlayerYieldsToStack: Boolean = false,
        emptyLibraries: Boolean = false,
    ): GameState {
        val state = mockk<GameState>(relaxed = true)
        // Persistent-yield lookup (backlog §C): default off so existing cases are unaffected.
        every { state.isYieldingTo(any(), any()) } returns priorityPlayerYieldsToStack
        every { state.priorityPlayerId } returns priorityPlayerId
        every { state.activePlayerId } returns activePlayerId
        // These cases model 2-player games (no teams), where turn ownership reduces to equality
        // with the active player. AutoPassManager reads turn ownership via isActiveTurnFor so it
        // can be team-aware in Two-Headed Giant; stub it to match for the 2-player mock. (EntityId
        // is a value class, so stub the two concrete ids rather than an any()-matcher.)
        every { state.isActiveTurnFor(player1) } returns (activePlayerId == player1)
        every { state.isActiveTurnFor(player2) } returns (activePlayerId == player2)
        every { state.step } returns step
        every { state.phase } returns step.phase

        // Set up turnOrder for blocker detection
        val defender = defendingPlayerId ?: if (activePlayerId == player1) player2 else player1
        every { state.turnOrder } returns listOf(activePlayerId, defender)
        // The button-label lookahead walks the turn order; two players alternate.
        every { state.getNextTeam(player1) } returns player2
        every { state.getNextTeam(player2) } returns player1
        every { state.sharedTurnTeam(player1) } returns listOf(player1)
        every { state.sharedTurnTeam(player2) } returns listOf(player2)
        every { state.isActiveSideGone } returns false
        // A relaxed mock's library would be empty — the decking-draw window. Give both a card.
        every { state.getLibrary(any()) } returns if (emptyLibraries) emptyList() else listOf(EntityId.generate())

        // Mock BlockersDeclaredThisCombatComponent on defender if blockers have been declared
        if (blockersHaveBeenDeclared) {
            val defenderEntity = mockk<com.wingedsheep.engine.state.ComponentContainer>(relaxed = true)
            every { defenderEntity.get<BlockersDeclaredThisCombatComponent>() } returns BlockersDeclaredThisCombatComponent
            every { state.getEntity(defender) } returns defenderEntity
        }

        // Mock attacking creatures on the battlefield
        if (hasAttackers) {
            val attackerId = EntityId.generate()
            val attackerEntity = mockk<com.wingedsheep.engine.state.ComponentContainer>(relaxed = true)
            every { attackerEntity.get<AttackingComponent>() } returns AttackingComponent(defender)
            every { state.getEntity(attackerId) } returns attackerEntity
            every { state.getBattlefield() } returns listOf(attackerId)
        }

        if (stackEmpty) {
            every { state.stack } returns emptyList()
        } else {
            val stackItemId = EntityId.generate()
            every { state.stack } returns listOf(stackItemId)

            // Mock the stack item entity with appropriate component
            val stackEntity = mockk<com.wingedsheep.engine.state.ComponentContainer>(relaxed = true)
            every { state.getEntity(stackItemId) } returns stackEntity

            val controllerId = stackControllerId ?: activePlayerId

            when (stackItemType) {
                StackItemType.ABILITY -> {
                    val abilityComponent = com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent(
                        sourceId = EntityId.generate(),
                        sourceName = "Test Ability",
                        controllerId = controllerId,
                        effect = mockk(relaxed = true),
                        abilityIdentity = stackAbilityIdentity
                    )
                    every { stackEntity.get<com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent>() } returns abilityComponent
                    every { stackEntity.get<com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent>() } returns null
                    every { stackEntity.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>() } returns null
                }
                StackItemType.TRIGGERED_ABILITY -> {
                    val triggerComponent = com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent(
                        sourceId = EntityId.generate(),
                        sourceName = "Jaws of Defeat",
                        controllerId = controllerId,
                        effect = mockk(relaxed = true),
                        description = "Target opponent loses life"
                    )
                    every { stackEntity.get<com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent>() } returns null
                    every { stackEntity.get<com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent>() } returns triggerComponent
                    every { stackEntity.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>() } returns null
                }
                StackItemType.PERMANENT_SPELL -> {
                    val spellComponent = com.wingedsheep.engine.state.components.stack.SpellOnStackComponent(
                        casterId = controllerId
                    )
                    val cardComponent = mockk<com.wingedsheep.engine.state.components.identity.CardComponent>(relaxed = true)
                    every { cardComponent.isPermanent } returns true
                    every { cardComponent.isAura } returns false
                    every { stackEntity.get<com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent>() } returns null
                    every { stackEntity.get<com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent>() } returns null
                    every { stackEntity.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>() } returns spellComponent
                    every { stackEntity.get<com.wingedsheep.engine.state.components.identity.CardComponent>() } returns cardComponent
                }
                StackItemType.AURA_SPELL -> {
                    val spellComponent = com.wingedsheep.engine.state.components.stack.SpellOnStackComponent(
                        casterId = controllerId
                    )
                    val cardComponent = mockk<com.wingedsheep.engine.state.components.identity.CardComponent>(relaxed = true)
                    every { cardComponent.isPermanent } returns true
                    every { cardComponent.isAura } returns true
                    every { stackEntity.get<com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent>() } returns null
                    every { stackEntity.get<com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent>() } returns null
                    every { stackEntity.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>() } returns spellComponent
                    every { stackEntity.get<com.wingedsheep.engine.state.components.identity.CardComponent>() } returns cardComponent
                }
                StackItemType.INSTANT_SORCERY -> {
                    val spellComponent = com.wingedsheep.engine.state.components.stack.SpellOnStackComponent(
                        casterId = controllerId
                    )
                    val cardComponent = mockk<com.wingedsheep.engine.state.components.identity.CardComponent>(relaxed = true)
                    every { cardComponent.isPermanent } returns false
                    every { stackEntity.get<com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent>() } returns null
                    every { stackEntity.get<com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent>() } returns null
                    every { stackEntity.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>() } returns spellComponent
                    every { stackEntity.get<com.wingedsheep.engine.state.components.identity.CardComponent>() } returns cardComponent
                }
                StackItemType.OMEN_INSTANT_FACE -> {
                    // Split card cast as its instant face: faceIndex set, base card is a permanent,
                    // but the registry-resolved cast face is an instant (isPermanent = false).
                    val spellComponent = com.wingedsheep.engine.state.components.stack.SpellOnStackComponent(
                        casterId = controllerId,
                        faceIndex = 0
                    )
                    val cardComponent = mockk<com.wingedsheep.engine.state.components.identity.CardComponent>(relaxed = true)
                    every { cardComponent.name } returns "Dirgur Island Dragon"
                    every { cardComponent.isPermanent } returns true   // base creature face
                    every { cardComponent.isAura } returns false
                    // Registry resolves cast face[0] to an instant so it is NOT a permanent spell.
                    val instantFace = mockk<CardFace>(relaxed = true)
                    val instantTypeLine = mockk<TypeLine>(relaxed = true)
                    every { instantTypeLine.isPermanent } returns false
                    every { instantTypeLine.isAura } returns false
                    every { instantFace.typeLine } returns instantTypeLine
                    val cardDef = mockk<CardDefinition>(relaxed = true)
                    every { cardDef.cardFaces } returns listOf(instantFace)
                    every { cardRegistry.getCard("Dirgur Island Dragon") } returns cardDef
                    every { stackEntity.get<com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent>() } returns null
                    every { stackEntity.get<com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent>() } returns null
                    every { stackEntity.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>() } returns spellComponent
                    every { stackEntity.get<com.wingedsheep.engine.state.components.identity.CardComponent>() } returns cardComponent
                }
            }
            every { stackEntity.get<com.wingedsheep.engine.state.components.identity.ControllerComponent>() } returns null
        }

        every { state.pendingDecision } returns if (hasPendingDecision) mockk() else null
        every { state.gameOver } returns false
        return state
    }

    fun passPriorityAction(playerId: EntityId) = LegalActionInfo(
        actionType = "PassPriority",
        description = "Pass priority",
        action = PassPriority(playerId)
    )

    fun manaAbilityAction(playerId: EntityId) = LegalActionInfo(
        actionType = "ActivateAbility",
        description = "Tap for mana",
        action = ActivateAbility(playerId, EntityId.generate(), AbilityId("mana")),
        isManaAbility = true
    )

    fun sacrificeManaAbilityAction(playerId: EntityId) = LegalActionInfo(
        actionType = "ActivateAbility",
        description = "Sacrifice a creature Goblin: Add {R}",
        action = ActivateAbility(playerId, EntityId.generate(), AbilityId("sac-mana")),
        isManaAbility = true,
        additionalCostInfo = AdditionalCostInfo(
            description = "Sacrifice a creature Goblin",
            costType = "SacrificePermanent",
            validSacrificeTargets = listOf(EntityId.generate())
        )
    )

    fun instantSpellAction(playerId: EntityId, hasTargets: Boolean = true) = LegalActionInfo(
        actionType = "CastSpell",
        description = "Cast Lightning Bolt",
        action = CastSpell(playerId, EntityId.generate()),
        requiresTargets = true,
        validTargets = if (hasTargets) listOf(EntityId.generate()) else emptyList()
    )

    fun nonTargetedSpellAction(playerId: EntityId) = LegalActionInfo(
        actionType = "CastSpell",
        description = "Cast Giant Growth",
        action = CastSpell(playerId, EntityId.generate()),
        requiresTargets = false
    )

    fun turnFaceUpAction(playerId: EntityId) = LegalActionInfo(
        actionType = "ActivateAbility",
        description = "Turn face-up ({4}{G}{G})",
        action = TurnFaceUp(playerId, EntityId.generate()),
        requiresTargets = false
    )

    fun cycleAction(playerId: EntityId, affordable: Boolean = true) = LegalActionInfo(
        actionType = "CycleCard",
        description = "Cycle Lonely Sandbar",
        action = CycleCard(playerId, EntityId.generate()),
        isAffordable = affordable
    )

    fun castFaceDownAction(playerId: EntityId, affordable: Boolean = true) = LegalActionInfo(
        actionType = "CastFaceDown",
        description = "Cast Krosan Cloudscraper face-down",
        action = CastSpell(playerId, EntityId.generate(), castFaceDown = true),
        isAffordable = affordable
    )

    fun pumpAbilityAction(playerId: EntityId, affordable: Boolean = true) = LegalActionInfo(
        actionType = "ActivateAbility",
        description = "{2}: +1/+0 until end of turn",
        action = ActivateAbility(playerId, EntityId.generate(), AbilityId("pump")),
        isAffordable = affordable
    )

    fun unaffordableCastAction(playerId: EntityId) = LegalActionInfo(
        actionType = "CastSpell",
        description = "Cast Krosan Cloudscraper",
        action = CastSpell(playerId, EntityId.generate()),
        isAffordable = false
    )

    fun playLandAction(playerId: EntityId) = LegalActionInfo(
        actionType = "PlayLand",
        description = "Play Forest",
        action = PlayLand(playerId, EntityId.generate())
    )

    /**
     * Crewing a Vehicle. Crew is an activated ability with no timing restriction (CR 702.122a /
     * 117.1b), so it must stop the auto-passer in the same windows an instant would — but only
     * when it's actually affordable (enough untapped power to pay the crew cost).
     */
    fun crewVehicleAction(playerId: EntityId, affordable: Boolean = true) = LegalActionInfo(
        actionType = "CrewVehicle",
        description = "Crew Mobile Homestead",
        action = CrewVehicle(playerId, EntityId.generate(), emptyList()),
        isAffordable = affordable
    )

    /**
     * A targeted activated ability restricted to the end-of-combat step (e.g. Desert:
     * "{T}: This land deals 1 damage to target attacking creature. Activate only during the
     * end of combat step."). The engine only enumerates it during END_COMBAT with a legal
     * (still-attacking) target, so its mere presence means the player can act now.
     */
    fun endOfCombatPingAction(playerId: EntityId, hasTargets: Boolean = true) = LegalActionInfo(
        actionType = "ActivateAbility",
        description = "Deal 1 damage to target attacking creature",
        action = ActivateAbility(playerId, EntityId.generate(), AbilityId("desert-ping")),
        requiresTargets = true,
        validTargets = if (hasTargets) listOf(EntityId.generate()) else emptyList()
    )

    /**
     * A cast for an alternative cost (Sneak, evoke, flashback, …). The enumerators emit
     * `CastWithAlternativeCost` (and siblings) rather than `CastSpell`; the auto-pass logic must
     * still treat it as a castable spell so it stops in the window where it's legal.
     */
    fun alternativeCostCastAction(playerId: EntityId, actionType: String = "CastWithAlternativeCost") = LegalActionInfo(
        actionType = actionType,
        description = "Sneak Leonardo, Leader in Blue",
        action = CastSpell(playerId, EntityId.generate(), useAlternativeCost = true),
        requiresTargets = false
    )

    context("Rule 1: Meaningful Action Filter") {
        test("PassPriority is not a meaningful action") {
            // Use a non-main-phase step to test meaningful action filtering
            val state = createMockState(player1, player1, Step.END_COMBAT)
            val actions = listOf(passPriorityAction(player1))

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe true
        }

        test("Mana abilities are not meaningful actions") {
            val state = createMockState(player1, player1, Step.END_COMBAT)
            val actions = listOf(
                passPriorityAction(player1),
                manaAbilityAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe true
        }

        test("Mana abilities with sacrifice cost are meaningful actions") {
            val state = createMockState(player1, player1, Step.DECLARE_BLOCKERS)
            val actions = listOf(
                passPriorityAction(player1),
                sacrificeManaAbilityAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }

        test("Alternative-cost casts (Sneak) stop on my declare blockers step") {
            // Sneak (CR 702.190) is only ever a CastWithAlternativeCost during the declare
            // blockers step. The auto-pass logic must hold priority for it, not speed past.
            val state = createMockState(player1, player1, Step.DECLARE_BLOCKERS, hasAttackers = true)
            val actions = listOf(
                passPriorityAction(player1),
                alternativeCostCastAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }

        test("Alternative-cost casts count as instant-speed responses on opponent's turn") {
            val state = createMockState(player2, player1, Step.END)
            val actions = listOf(
                passPriorityAction(player2),
                alternativeCostCastAction(player2, actionType = "CastWithFlashback")
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe false
        }

        test("Spells with no valid targets are not meaningful") {
            val state = createMockState(player1, player1, Step.END_COMBAT)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1, hasTargets = false) // No valid targets
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe true
        }

        test("Spells with valid targets are meaningful") {
            val state = createMockState(player1, player1, Step.PRECOMBAT_MAIN)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1, hasTargets = true)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }

        test("Non-targeted spells are meaningful") {
            val state = createMockState(player1, player1, Step.PRECOMBAT_MAIN)
            val actions = listOf(
                passPriorityAction(player1),
                nonTargetedSpellAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }

        test("PlayLand is meaningful") {
            val state = createMockState(player1, player1, Step.PRECOMBAT_MAIN)
            val actions = listOf(
                passPriorityAction(player1),
                playLandAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }
    }

    context("Rule 2: Opponent's Turn Compression (Arena-style aggressive passing)") {
        // Arena auto-passes through most of opponent's turn.
        // Only stops at: declare blockers (if you have blockers), end step (if you have instants)

        test("Auto-pass during opponent's upkeep even with instants") {
            val state = createMockState(player2, player1, Step.UPKEEP)
            val actions = listOf(
                passPriorityAction(player2),
                instantSpellAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
        }

        test("Auto-pass during opponent's draw step even with instants") {
            val state = createMockState(player2, player1, Step.DRAW)
            val actions = listOf(
                passPriorityAction(player2),
                instantSpellAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
        }

        test("STOP during opponent's main phase when player has instant-speed responses") {
            val state = createMockState(player2, player1, Step.PRECOMBAT_MAIN)
            val actions = listOf(
                passPriorityAction(player2),
                instantSpellAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe false
        }

        test("Auto-pass during opponent's main phase when no instant-speed responses") {
            val state = createMockState(player2, player1, Step.PRECOMBAT_MAIN)
            val actions = listOf(
                passPriorityAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
        }

        test("Auto-pass during opponent's begin combat even with instants (Arena-style)") {
            val state = createMockState(player2, player1, Step.BEGIN_COMBAT)
            val actions = listOf(
                passPriorityAction(player2),
                instantSpellAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
        }

        test("STOP during opponent's declare attackers when player has instant-speed responses and attackers exist") {
            // After attackers are declared, defending player can cast instants (e.g., kill/tap attackers)
            val state = createMockState(player2, player1, Step.DECLARE_ATTACKERS, hasAttackers = true)
            val actions = listOf(
                passPriorityAction(player2),
                instantSpellAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe false
        }

        test("STOP during opponent's declare attackers when player can crew a Vehicle") {
            // Crew is usable at instant speed (CR 702.122a / 117.1b), so the defending player must
            // get the declare-attackers window even without a castable instant in hand.
            val state = createMockState(player2, player1, Step.DECLARE_ATTACKERS, hasAttackers = true)
            val actions = listOf(
                passPriorityAction(player2),
                crewVehicleAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe false
        }

        test("Auto-pass during opponent's declare attackers when the only crew action is unaffordable") {
            // All potential crewers are tapped → nothing to stop for.
            val state = createMockState(player2, player1, Step.DECLARE_ATTACKERS, hasAttackers = true)
            val actions = listOf(
                passPriorityAction(player2),
                crewVehicleAction(player2, affordable = false)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
        }

        test("STOP during opponent's declare attackers when player can pay for an activated ability") {
            val state = createMockState(player2, player1, Step.DECLARE_ATTACKERS, hasAttackers = true)
            val actions = listOf(
                passPriorityAction(player2),
                pumpAbilityAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe false
        }

        test("Auto-pass during opponent's declare attackers when the only activated ability is unaffordable") {
            // "{2}: +1/+0" with no untapped mana is offered greyed out — nothing to stop for (#3672).
            val state = createMockState(player2, player1, Step.DECLARE_ATTACKERS, hasAttackers = true)
            val actions = listOf(
                passPriorityAction(player2),
                pumpAbilityAction(player2, affordable = false)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
        }

        test("Auto-pass during opponent's declare attackers with no instant-speed responses") {
            val state = createMockState(player2, player1, Step.DECLARE_ATTACKERS, hasAttackers = true)
            val actions = listOf(
                passPriorityAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
        }

        test("Auto-pass during opponent's declare attackers when no attackers even with instant-speed responses") {
            // Opponent passed without attacking — nothing to respond to
            val state = createMockState(player2, player1, Step.DECLARE_ATTACKERS, hasAttackers = false)
            val actions = listOf(
                passPriorityAction(player2),
                instantSpellAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
        }

        test("Stops mode: STOP during opponent's declare attackers when no attackers, even with nothing to do") {
            val state = createMockState(player2, player1, Step.DECLARE_ATTACKERS, hasAttackers = false)
            val actions = listOf(passPriorityAction(player2))

            autoPassManager.shouldAutoPass(state, player2, actions, stopsMode = true) shouldBe false
        }

        test("STOP during declare blockers when instants available even without blockers") {
            val state = createMockState(player2, player1, Step.DECLARE_BLOCKERS)
            val actions = listOf(
                passPriorityAction(player2),
                instantSpellAction(player2) // Has instant but no blockers
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe false
        }

        test("STOP during declare blockers when blockers available") {
            val state = createMockState(player2, player1, Step.DECLARE_BLOCKERS)
            val blockerId = EntityId.generate()
            val attackerId = EntityId.generate()
            val actions = listOf(
                passPriorityAction(player2),
                LegalActionInfo(
                    actionType = "DeclareBlockers",
                    description = "Declare blockers",
                    action = PassPriority(player2), // placeholder - action type is what matters
                    validBlockers = listOf(blockerId),
                    validAttackers = listOf(attackerId)
                )
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe false
        }

        test("Auto-pass during opponent's combat damage even with instants (Arena-style)") {
            val state = createMockState(player2, player1, Step.COMBAT_DAMAGE)
            val actions = listOf(
                passPriorityAction(player2),
                instantSpellAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
        }

        test("STOP during opponent's end combat step with an end-of-combat activated ability (Desert)") {
            // Desert's ping is only legal during END_COMBAT, and its target (a still-attacking
            // creature) disappears when the step ends — so the defender must be stopped here or
            // they can never use it.
            val state = createMockState(player2, player1, Step.END_COMBAT)
            val actions = listOf(
                passPriorityAction(player2),
                endOfCombatPingAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe false
        }

        test("STOP during opponent's end combat step with an instant-speed response") {
            val state = createMockState(player2, player1, Step.END_COMBAT)
            val actions = listOf(
                passPriorityAction(player2),
                instantSpellAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe false
        }

        test("Auto-pass during opponent's end combat step with no responses") {
            val state = createMockState(player2, player1, Step.END_COMBAT)
            val actions = listOf(passPriorityAction(player2))

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
        }

        test("Auto-pass during opponent's end combat step when the end-of-combat ability has no legal target") {
            // No attacking creatures left to target → nothing to stop for.
            val state = createMockState(player2, player1, Step.END_COMBAT)
            val actions = listOf(
                passPriorityAction(player2),
                endOfCombatPingAction(player2, hasTargets = false)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
        }

        test("Stop during opponent's end step when player has instant-speed actions") {
            val state = createMockState(player2, player1, Step.END)
            val actions = listOf(
                passPriorityAction(player2),
                instantSpellAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe false
        }

        test("Auto-pass during opponent's end step when no instant-speed actions") {
            val state = createMockState(player2, player1, Step.END)
            val actions = listOf(
                passPriorityAction(player2),
                manaAbilityAction(player2) // Only mana ability
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
        }
    }

    context("Rule 3: My Turn Optimization (Arena-style aggressive passing)") {
        // Arena only stops at main phases and declare attackers on your own turn.
        // Everything else auto-passes, even if you have instant-speed actions.

        test("Auto-pass during my upkeep even with instants") {
            val state = createMockState(player1, player1, Step.UPKEEP)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe true
        }

        test("STOP during my upkeep for an ability I can use in no other step, while it can be used") {
            val state = createMockState(player1, player1, Step.UPKEEP)
            val pass = passPriorityAction(player1)
            val upkeepOnly = pumpAbilityAction(player1).copy(onlyThisStep = true)

            autoPassManager.shouldAutoPass(state, player1, listOf(pass, upkeepOnly)) shouldBe false
            // Unaffordable, already used (so no longer offered), or an ability for any time: pass.
            autoPassManager.shouldAutoPass(state, player1, listOf(pass, upkeepOnly.copy(isAffordable = false))) shouldBe true
            autoPassManager.shouldAutoPass(state, player1, listOf(pass)) shouldBe true
            autoPassManager.shouldAutoPass(state, player1, listOf(pass, pumpAbilityAction(player1))) shouldBe true
            // Someone else's upkeep comes round again before mine does; that one still passes.
            autoPassManager.shouldAutoPass(
                createMockState(player2, player1, Step.UPKEEP), player2, listOf(passPriorityAction(player2), pumpAbilityAction(player2).copy(onlyThisStep = true))
            ) shouldBe true
        }

        test("STOP during my upkeep with an empty library when holding an instant") {
            // The last window before the draw that loses (CR 704.5b) — a Paradox Shaper activation
            // there is what saves the game.
            val state = createMockState(player1, player1, Step.UPKEEP, emptyLibraries = true)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
            autoPassManager.shouldAutoPass(state, player1, listOf(passPriorityAction(player1))) shouldBe true
        }

        test("Auto-pass during my draw step even with instants") {
            val state = createMockState(player1, player1, Step.DRAW)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe true
        }

        test("STOP during my main phase") {
            val state = createMockState(player1, player1, Step.PRECOMBAT_MAIN)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }

        test("Auto-pass during my declare attackers when already declared (no DeclareAttackers action)") {
            // After attackers are confirmed (no DeclareAttackers action), auto-pass
            val state = createMockState(player1, player1, Step.DECLARE_ATTACKERS)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe true
        }

        test("Stops mode: STOP during my declare attackers when no attackers were declared") {
            // Nothing could attack, so the engine declared no attackers on entering the step
            val state = createMockState(player1, player1, Step.DECLARE_ATTACKERS)
            val actions = listOf(passPriorityAction(player1))

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe true
            autoPassManager.shouldAutoPass(state, player1, actions, stopsMode = true) shouldBe false
        }

        test("Stops mode: auto-pass my declare attackers once creatures attack") {
            val state = createMockState(player1, player1, Step.DECLARE_ATTACKERS, hasAttackers = true)
            val actions = listOf(passPriorityAction(player1))

            autoPassManager.shouldAutoPass(state, player1, actions, stopsMode = true) shouldBe true
        }

        test("STOP during my declare blockers when I have combat tricks") {
            // Attacking player should get a chance to use combat tricks before damage
            val state = createMockState(player1, player1, Step.DECLARE_BLOCKERS)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }

        test("Stop during my first strike damage when I have instant-speed responses") {
            val state = createMockState(player1, player1, Step.FIRST_STRIKE_COMBAT_DAMAGE)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }

        test("Auto-pass during my first strike damage when no instant-speed responses") {
            val state = createMockState(player1, player1, Step.FIRST_STRIKE_COMBAT_DAMAGE)
            val actions = listOf(
                passPriorityAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe true
        }

        test("Auto-pass during my combat damage even with instants (Arena-style)") {
            val state = createMockState(player1, player1, Step.COMBAT_DAMAGE)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe true
        }

        test("Auto-pass during my end combat even with instants (Arena-style)") {
            val state = createMockState(player1, player1, Step.END_COMBAT)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe true
        }

        test("Auto-pass during my end step even with instants (Arena-style)") {
            val state = createMockState(player1, player1, Step.END)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe true
        }
    }

    context("Rule 4: Stack Response - Arena Style") {
        test("AUTO-PASS when own ability is on stack") {
            // player1's ability on stack, player1 has priority → auto-pass to let opponent respond
            val state = createMockState(player1, player1, Step.PRECOMBAT_MAIN, stackEmpty = false, stackControllerId = player1)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe true
        }

        test("STOP when opponent's ability is on stack") {
            // player2's ability on stack, player1 has priority → stop to consider response
            val state = createMockState(player1, player1, Step.PRECOMBAT_MAIN, stackEmpty = false, stackControllerId = player2)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }

        test("STOP when opponent's ability is on stack even during opponent's main") {
            // player1's ability on stack (opponent from player2's perspective), player2 has priority
            val state = createMockState(player2, player1, Step.PRECOMBAT_MAIN, stackEmpty = false, stackControllerId = player1)
            val actions = listOf(
                passPriorityAction(player2),
                instantSpellAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe false
        }

        test("AUTO-PASS when own ability is on stack even with no responses available") {
            // player1's ability on stack, player1 has priority → auto-pass
            val state = createMockState(player1, player1, Step.PRECOMBAT_MAIN, stackEmpty = false, stackControllerId = player1)
            val actions = listOf(
                passPriorityAction(player1),
                manaAbilityAction(player1) // Only mana ability, not a response
            )

            // Auto-pass when own ability is on stack (let opponent respond)
            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe true
        }

        test("STOP when opponent's ability is on stack even with no responses") {
            // player2's ability on stack, player1 has priority but no responses → stop to see it
            val state = createMockState(player1, player1, Step.PRECOMBAT_MAIN, stackEmpty = false, stackControllerId = player2, stackItemType = StackItemType.ABILITY)
            val actions = listOf(
                passPriorityAction(player1),
                manaAbilityAction(player1) // Only mana ability, not a response
            )

            // Always stop for opponent's non-permanent stack items
            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }

        test("STOP when opponent's instant/sorcery is on stack even with no responses") {
            // player2's instant on stack, player1 has priority but no responses → stop to see it
            val state = createMockState(player1, player1, Step.PRECOMBAT_MAIN, stackEmpty = false, stackControllerId = player2, stackItemType = StackItemType.INSTANT_SORCERY)
            val actions = listOf(
                passPriorityAction(player1),
                manaAbilityAction(player1) // Only mana ability, not a response
            )

            // Always stop for opponent's non-permanent stack items
            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }

        test("AUTO-PASS when opponent's permanent spell is on stack with no responses") {
            // player2's creature on stack, player1 has priority but no responses → auto-pass
            val state = createMockState(player1, player1, Step.PRECOMBAT_MAIN, stackEmpty = false, stackControllerId = player2, stackItemType = StackItemType.PERMANENT_SPELL)
            val actions = listOf(
                passPriorityAction(player1),
                manaAbilityAction(player1) // Only mana ability, not a response
            )

            // Permanent spells auto-resolve when opponent has no responses
            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe true
        }

        test("STOP when opponent's permanent spell is on stack and player has responses") {
            // player2's creature on stack, player1 has priority and has a counterspell → stop
            val state = createMockState(player1, player1, Step.PRECOMBAT_MAIN, stackEmpty = false, stackControllerId = player2, stackItemType = StackItemType.PERMANENT_SPELL)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1) // Has a counterspell or instant
            )

            // Stop when player can actually respond to the permanent spell
            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }

        test("STOP when opponent's aura spell is on stack even with no responses") {
            // player2's aura on stack, player1 has priority but no responses → stop to see what it targets
            val state = createMockState(player1, player1, Step.PRECOMBAT_MAIN, stackEmpty = false, stackControllerId = player2, stackItemType = StackItemType.AURA_SPELL)
            val actions = listOf(
                passPriorityAction(player1),
                manaAbilityAction(player1) // Only mana ability, not a response
            )

            // Auras are targeting spells - always stop so opponent can see what's being targeted
            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }

        test("STOP when opponent's Omen/Adventure spell (instant face of a creature) is on stack with no responses") {
            // player2 cast the instant/sorcery face of a split card (e.g. Dirgur Island Dragon //
            // Skimming Strike). The base card is a creature, but the cast face is an instant — the
            // opponent should STOP and see it on the stack, not auto-resolve it like a creature.
            val state = createMockState(
                player1, player1, Step.PRECOMBAT_MAIN,
                stackEmpty = false, stackControllerId = player2,
                stackItemType = StackItemType.OMEN_INSTANT_FACE
            )
            val actions = listOf(
                passPriorityAction(player1),
                manaAbilityAction(player1) // Only mana ability, not a response
            )

            // Cast face is non-permanent → always stop for opponent's instant/sorcery face.
            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }
    }

    context("Rule 4: keeping priority over your own stack objects (Preferences)") {
        fun ownTriggerOnStack() = createMockState(
            player1, player1, Step.PRECOMBAT_MAIN,
            stackEmpty = false, stackControllerId = player1, stackItemType = StackItemType.TRIGGERED_ABILITY
        )

        test("own trigger still auto-passes by default, even holding a response") {
            val actions = listOf(passPriorityAction(player1), instantSpellAction(player1))
            autoPassManager.shouldAutoPass(ownTriggerOnStack(), player1, actions) shouldBe true
        }

        test("STOP on own trigger when the player keeps priority over triggers and can respond") {
            // Jaws of Defeat's trigger waiting, Overkill in hand: the window to shrink the creature.
            val actions = listOf(passPriorityAction(player1), instantSpellAction(player1))
            autoPassManager.shouldAutoPass(
                ownTriggerOnStack(), player1, actions,
                ownStackStops = setOf(OwnStackStop.TRIGGERED_ABILITIES)
            ) shouldBe false
        }

        test("own trigger auto-passes when the player keeps priority over triggers but has no response") {
            val actions = listOf(passPriorityAction(player1), manaAbilityAction(player1))
            autoPassManager.shouldAutoPass(
                ownTriggerOnStack(), player1, actions,
                ownStackStops = setOf(OwnStackStop.TRIGGERED_ABILITIES)
            ) shouldBe true
        }

        test("each kind is its own setting — a triggers stop does not hold an own spell or activated ability") {
            val actions = listOf(passPriorityAction(player1), instantSpellAction(player1))
            val ownSpell = createMockState(
                player1, player1, Step.PRECOMBAT_MAIN,
                stackEmpty = false, stackControllerId = player1, stackItemType = StackItemType.INSTANT_SORCERY
            )
            val ownAbility = createMockState(
                player1, player1, Step.PRECOMBAT_MAIN,
                stackEmpty = false, stackControllerId = player1, stackItemType = StackItemType.ABILITY
            )
            val triggersOnly = setOf(OwnStackStop.TRIGGERED_ABILITIES)
            autoPassManager.shouldAutoPass(ownSpell, player1, actions, ownStackStops = triggersOnly) shouldBe true
            autoPassManager.shouldAutoPass(ownAbility, player1, actions, ownStackStops = triggersOnly) shouldBe true
            autoPassManager.shouldAutoPass(
                ownSpell, player1, actions, ownStackStops = setOf(OwnStackStop.SPELLS)
            ) shouldBe false
            autoPassManager.shouldAutoPass(
                ownAbility, player1, actions, ownStackStops = setOf(OwnStackStop.ACTIVATED_ABILITIES)
            ) shouldBe false
        }
    }

    context("Edge Cases") {
        test("Never auto-pass when there's a pending decision") {
            val state = createMockState(player1, player1, Step.UPKEEP, hasPendingDecision = true)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }

        test("Cannot auto-pass if player doesn't have priority") {
            val state = createMockState(player2, player1, Step.PRECOMBAT_MAIN) // player2 has priority
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }

        test("Auto-pass with only PassPriority available (non-main phase)") {
            val state = createMockState(player1, player1, Step.END_COMBAT)
            val actions = listOf(passPriorityAction(player1))

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe true
        }

        test("Never auto-pass own main phase even with no meaningful actions") {
            val state = createMockState(player1, player1, Step.PRECOMBAT_MAIN)
            val actions = listOf(passPriorityAction(player1))

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }
    }

    context("Declare Blockers Priority Window (combat tricks)") {
        test("STOP during my declare blockers step after blockers declared if I have combat tricks") {
            // After opponent declares blockers, attacking player should get chance to cast Giant Growth
            val state = createMockState(
                priorityPlayerId = player1,
                activePlayerId = player1,
                step = Step.DECLARE_BLOCKERS,
                blockersHaveBeenDeclared = true,
                defendingPlayerId = player2
            )
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)  // Combat trick like Giant Growth
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }

        test("Auto-pass during my declare blockers step after blockers declared if NO instant-speed actions") {
            // If attacker has no combat tricks, auto-pass to damage step
            val state = createMockState(
                priorityPlayerId = player1,
                activePlayerId = player1,
                step = Step.DECLARE_BLOCKERS,
                blockersHaveBeenDeclared = true,
                defendingPlayerId = player2
            )
            val actions = listOf(
                passPriorityAction(player1)
                // No instant-speed actions
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe true
        }

        test("STOP during opponent's declare blockers step after blockers declared if I have combat tricks") {
            // After declaring blockers, defending player should also get a chance to cast instants
            val state = createMockState(
                priorityPlayerId = player2,
                activePlayerId = player1,  // It's player1's turn (attacker)
                step = Step.DECLARE_BLOCKERS,
                blockersHaveBeenDeclared = true,
                defendingPlayerId = player2
            )
            val actions = listOf(
                passPriorityAction(player2),
                instantSpellAction(player2)  // Combat trick
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe false
        }

        test("STOP during my declare blockers step even when defender passed without blocking") {
            // When defender auto-passes (no blockers), attacker should still get
            // a chance to use combat tricks before damage
            val state = createMockState(
                priorityPlayerId = player1,
                activePlayerId = player1,
                step = Step.DECLARE_BLOCKERS,
                blockersHaveBeenDeclared = false  // Defender passed without declaring
            )
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }

        test("STOP during my declare blockers when I have morph to turn face up") {
            // Attacker with a morph creature should be able to turn it face up before damage
            val state = createMockState(
                priorityPlayerId = player1,
                activePlayerId = player1,
                step = Step.DECLARE_BLOCKERS,
                blockersHaveBeenDeclared = true,
                defendingPlayerId = player2
            )
            val actions = listOf(
                passPriorityAction(player1),
                turnFaceUpAction(player1)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe false
        }

        test("STOP during opponent's declare blockers when I have morph to turn face up") {
            // Defender with a morph creature should be able to turn it face up before damage
            val state = createMockState(
                priorityPlayerId = player2,
                activePlayerId = player1,
                step = Step.DECLARE_BLOCKERS,
                blockersHaveBeenDeclared = true,
                defendingPlayerId = player2
            )
            val actions = listOf(
                passPriorityAction(player2),
                turnFaceUpAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe false
        }
    }

    context("getNextStopPoint - multiplayer turn order") {
        val player3 = EntityId.generate()

        /** A three-seat pod in turn order player1 → player2 → player3, [gone] having left the game. */
        fun podState(active: EntityId, priority: EntityId, step: Step, gone: EntityId? = null): GameState {
            val state = mockk<GameState>(relaxed = true)
            val seats = listOf(player1, player2, player3)
            val living = seats.filter { it != gone }
            every { state.priorityPlayerId } returns priority
            every { state.activePlayerId } returns active
            for (seat in seats) {
                every { state.isActiveTurnFor(seat) } returns (seat == active)
                every { state.sharedTurnTeam(seat) } returns listOf(seat)
                every { state.getNextTeam(seat) } returns
                    (1..seats.size).map { seats[(seats.indexOf(seat) + it) % seats.size] }.first { it in living }
            }
            every { state.isActiveSideGone } returns (active == gone)
            every { state.turnOrder } returns seats
            every { state.step } returns step
            every { state.phase } returns step.phase
            every { state.stack } returns emptyList()
            every { state.pendingDecision } returns null
            return state
        }

        test("from my end step the next turn is an opponent's, not mine") {
            // Stopping in player2's turn: the turn after mine is never mine in a pod.
            val state = podState(active = player1, priority = player1, step = Step.END)
            autoPassManager.getNextStopPoint(state, player1, true) shouldBe "To Opponent's Turn"
        }

        test("an opponent's end step leading into another opponent's turn reads 'Pass'") {
            // player2's end step, viewed by player1: next comes player3's turn, not player1's.
            val state = podState(active = player2, priority = player1, step = Step.END)
            autoPassManager.getNextStopPoint(state, player1, true) shouldBe "Pass"
        }

        test("the seat before mine passing into my turn reads 'To My Turn'") {
            val state = podState(active = player3, priority = player1, step = Step.END)
            autoPassManager.getNextStopPoint(state, player1, true) shouldBe "To My Turn"
        }

        test("without stops on opponents' turns the lookahead walks every seat back to my main") {
            val state = podState(active = player1, priority = player1, step = Step.END)
            autoPassManager.getNextStopPoint(state, player1, false) shouldBe "To Main 1"
        }

        test("a departed player's turn skips its main phase but keeps its end step (CR 800.4j)") {
            // player1 left mid-turn; player2 inherits the priority windows of player1's turn.
            val state = podState(active = player1, priority = player2, step = Step.PRECOMBAT_MAIN, gone = player1)
            autoPassManager.getNextStopPoint(state, player2, true) shouldBe "Pass"
            // From that end step the next turn is player2's own.
            val atEnd = podState(active = player1, priority = player2, step = Step.END, gone = player1)
            autoPassManager.getNextStopPoint(atEnd, player2, true) shouldBe "To My Turn"
        }

        test("a departed player's main phase is auto-passed even with responses (CR 800.4j)") {
            val state = podState(active = player1, priority = player2, step = Step.PRECOMBAT_MAIN, gone = player1)
            autoPassManager.shouldAutoPass(state, player2, listOf(passPriorityAction(player2), instantSpellAction(player2))) shouldBe true
            val atEnd = podState(active = player1, priority = player2, step = Step.END, gone = player1)
            autoPassManager.shouldAutoPass(atEnd, player2, listOf(passPriorityAction(player2), instantSpellAction(player2))) shouldBe false
        }
    }

    context("getNextStopPoint - button labels") {
        test("returns Resolve when stack is non-empty") {
            val state = createMockState(player1, player1, Step.PRECOMBAT_MAIN, stackEmpty = false, stackControllerId = player1)
            autoPassManager.getNextStopPoint(state, player1, true) shouldBe "Resolve"
        }

        test("returns 'To Main 2' from declare attackers on my turn") {
            // On my turn at declare attackers with no attackers, next stop is postcombat main
            val state = createMockState(player1, player1, Step.DECLARE_ATTACKERS)
            autoPassManager.getNextStopPoint(state, player1, true) shouldBe "To Main 2"
        }

        test("returns 'End Turn' from postcombat main on my turn") {
            val state = createMockState(player1, player1, Step.POSTCOMBAT_MAIN)
            autoPassManager.getNextStopPoint(state, player1, true) shouldBe "End Turn"
        }

        test("returns 'To My Turn' from opponent's end step with meaningful actions") {
            // We already stopped at end step (due to having responses), so next stop is my turn
            val state = createMockState(player1, player2, Step.END)
            autoPassManager.getNextStopPoint(state, player1, true) shouldBe "To My Turn"
        }

        test("returns 'To Main 1' from my end step without meaningful actions") {
            // Without meaningful actions, skips through opponent's entire turn back to my main phase
            val state = createMockState(player1, player1, Step.END)
            autoPassManager.getNextStopPoint(state, player1, false) shouldBe "To Main 1"
        }

        test("returns 'Pass' from declare attackers on opponent's turn with no attackers and meaningful actions") {
            // On opponent's turn, uses neutral "Pass" label instead of destination labels
            val state = createMockState(player1, player2, Step.DECLARE_ATTACKERS)
            autoPassManager.getNextStopPoint(state, player1, true) shouldBe "Pass"
        }

        test("returns 'Pass' from opponent's combat with meaningful actions") {
            // On opponent's turn, uses neutral "Pass" label instead of destination labels
            val state = createMockState(player1, player2, Step.COMBAT_DAMAGE)
            autoPassManager.getNextStopPoint(state, player1, true) shouldBe "Pass"
        }
    }

    context("getNextStopPoint - combat damage labels") {
        fun createCombatState(
            step: Step,
            attackerIds: List<EntityId>,
            blockerIds: List<EntityId> = emptyList(),
            firstStrikeEntityIds: Set<EntityId> = emptySet(),
            doubleStrikeEntityIds: Set<EntityId> = emptySet()
        ): GameState {
            val state = mockk<GameState>(relaxed = true)
            every { state.priorityPlayerId } returns player1
            every { state.activePlayerId } returns player1
            // 2-player mock: turn ownership reduces to equality with the active player (player1).
            every { state.isActiveTurnFor(player1) } returns true
            every { state.isActiveTurnFor(player2) } returns false
            every { state.step } returns step
            every { state.phase } returns step.phase
            every { state.stack } returns emptyList()
            every { state.pendingDecision } returns null
            every { state.turnOrder } returns listOf(player1, player2)

            // Set up battlefield with attackers and blockers
            val allEntities = attackerIds + blockerIds
            every { state.getBattlefield() } returns allEntities

            for (attackerId in attackerIds) {
                val entity = mockk<com.wingedsheep.engine.state.ComponentContainer>(relaxed = true)
                every { entity.get<AttackingComponent>() } returns AttackingComponent(player2)
                every { entity.get<BlockingComponent>() } returns null
                every { state.getEntity(attackerId) } returns entity
            }

            for (blockerId in blockerIds) {
                val entity = mockk<com.wingedsheep.engine.state.ComponentContainer>(relaxed = true)
                every { entity.get<AttackingComponent>() } returns null
                every { entity.get<BlockingComponent>() } returns BlockingComponent(attackerIds)
                every { state.getEntity(blockerId) } returns entity
            }

            // Set up projected state mock
            val projected = mockk<ProjectedState>()
            every { state.projectedState } returns projected

            for (entityId in allEntities) {
                every { projected.hasKeyword(entityId, Keyword.FIRST_STRIKE) } returns (entityId in firstStrikeEntityIds)
                every { projected.hasKeyword(entityId, Keyword.DOUBLE_STRIKE) } returns (entityId in doubleStrikeEntityIds)
            }

            return state
        }

        test("at DECLARE_ATTACKERS on my turn with attackers returns 'To Blockers'") {
            val attacker = EntityId.generate()
            val state = createCombatState(
                step = Step.DECLARE_ATTACKERS,
                attackerIds = listOf(attacker)
            )
            autoPassManager.getNextStopPoint(state, player1, true) shouldBe "To Blockers"
        }

        test("at DECLARE_BLOCKERS with attackers and no first strike returns 'To Damage'") {
            val attacker = EntityId.generate()
            val state = createCombatState(
                step = Step.DECLARE_BLOCKERS,
                attackerIds = listOf(attacker)
            )
            autoPassManager.getNextStopPoint(state, player1, true) shouldBe "To Damage"
        }

        test("at DECLARE_BLOCKERS with first strike attacker returns 'To First Strike'") {
            val attacker = EntityId.generate()
            val state = createCombatState(
                step = Step.DECLARE_BLOCKERS,
                attackerIds = listOf(attacker),
                firstStrikeEntityIds = setOf(attacker)
            )
            autoPassManager.getNextStopPoint(state, player1, true) shouldBe "To First Strike"
        }

        test("at DECLARE_BLOCKERS with double strike blocker returns 'To First Strike'") {
            val attacker = EntityId.generate()
            val blocker = EntityId.generate()
            val state = createCombatState(
                step = Step.DECLARE_BLOCKERS,
                attackerIds = listOf(attacker),
                blockerIds = listOf(blocker),
                doubleStrikeEntityIds = setOf(blocker)
            )
            autoPassManager.getNextStopPoint(state, player1, true) shouldBe "To First Strike"
        }

        test("at FIRST_STRIKE_COMBAT_DAMAGE with attackers returns 'To Damage'") {
            val attacker = EntityId.generate()
            val state = createCombatState(
                step = Step.FIRST_STRIKE_COMBAT_DAMAGE,
                attackerIds = listOf(attacker)
            )
            autoPassManager.getNextStopPoint(state, player1, true) shouldBe "To Damage"
        }

        test("at DECLARE_BLOCKERS with no attackers falls through to normal logic") {
            // No attackers on battlefield - should not return combat label
            val state = createMockState(player1, player1, Step.DECLARE_BLOCKERS)
            val result = autoPassManager.getNextStopPoint(state, player1, true)
            result shouldBe "To Main 2"
        }

        test("at DECLARE_BLOCKERS with first strike detected via projectedState") {
            val attacker = EntityId.generate()
            val state = createCombatState(
                step = Step.DECLARE_BLOCKERS,
                attackerIds = listOf(attacker),
                firstStrikeEntityIds = setOf(attacker)
            )
            // projectedState always available now, so first strike is correctly detected
            autoPassManager.getNextStopPoint(state, player1, true) shouldBe "To First Strike"
        }
    }

    context("Cycling Affordability") {
        test("Affordable cycling stops auto-pass at opponent's end step") {
            val state = createMockState(player2, player1, Step.END)
            val actions = listOf(
                passPriorityAction(player2),
                cycleAction(player2, affordable = true)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe false
        }

        test("Unaffordable cycling does NOT stop auto-pass at opponent's end step") {
            val state = createMockState(player2, player1, Step.END)
            val actions = listOf(
                passPriorityAction(player2),
                cycleAction(player2, affordable = false)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
        }

        test("Unaffordable cycling does NOT stop auto-pass at declare blockers") {
            val state = createMockState(player2, player1, Step.DECLARE_BLOCKERS)
            val actions = listOf(
                passPriorityAction(player2),
                cycleAction(player2, affordable = false)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
        }

        test("Unaffordable cycling does NOT stop auto-pass on my declare blockers step") {
            val state = createMockState(player1, player1, Step.DECLARE_BLOCKERS)
            val actions = listOf(
                passPriorityAction(player1),
                cycleAction(player1, affordable = false)
            )

            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe true
        }

        test("Unaffordable cycling with unaffordable companion cast does NOT stop auto-pass") {
            // When a cycling card also has an unaffordable cast action, neither should block auto-pass
            val state = createMockState(player2, player1, Step.END)
            val actions = listOf(
                passPriorityAction(player2),
                cycleAction(player2, affordable = false),
                unaffordableCastAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
        }
    }

    context("Morph/CastFaceDown Affordability") {
        test("Unaffordable CastFaceDown does NOT stop auto-pass") {
            // A morph card you can't afford to cast face-down shouldn't block auto-pass
            val state = createMockState(player2, player1, Step.END)
            val actions = listOf(
                passPriorityAction(player2),
                castFaceDownAction(player2, affordable = false)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
        }

        test("Unaffordable CastFaceDown with unaffordable companion cast does NOT stop auto-pass") {
            // A morph card where both face-down and normal cast are unaffordable
            val state = createMockState(player2, player1, Step.END)
            val actions = listOf(
                passPriorityAction(player2),
                castFaceDownAction(player2, affordable = false),
                unaffordableCastAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
        }

        test("Unaffordable CastSpell does NOT stop auto-pass at opponent's end step") {
            // An unaffordable spell (companion action for morph/cycling) shouldn't block auto-pass
            val state = createMockState(player2, player1, Step.END)
            val actions = listOf(
                passPriorityAction(player2),
                unaffordableCastAction(player2)
            )

            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
        }
    }

    context("Per-Step Stop Overrides") {
        test("Stop override forces stop at normally auto-passed step (my upkeep)") {
            val state = createMockState(player1, player1, Step.UPKEEP)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)
            )
            // Without override: auto-pass
            autoPassManager.shouldAutoPass(state, player1, actions) shouldBe true
            // With my-turn override on UPKEEP: stop
            autoPassManager.shouldAutoPass(state, player1, actions, myTurnStops = setOf(Step.UPKEEP)) shouldBe false
        }

        test("Stop override forces stop at opponent's upkeep") {
            val state = createMockState(player2, player1, Step.UPKEEP)
            val actions = listOf(
                passPriorityAction(player2),
                instantSpellAction(player2)
            )
            // Without override: auto-pass
            autoPassManager.shouldAutoPass(state, player2, actions) shouldBe true
            // With opponent-turn override on UPKEEP: stop
            autoPassManager.shouldAutoPass(state, player2, actions, opponentTurnStops = setOf(Step.UPKEEP)) shouldBe false
        }

        test("Fast honors a marked step even over an explicitly yielded ability") {
            val state = createMockState(
                player1, player2, Step.PRECOMBAT_MAIN, stackEmpty = false, stackControllerId = player2,
                stackItemType = StackItemType.ABILITY,
                stackAbilityIdentity = AbilityIdentity("Test", AbilityId("ability")),
                priorityPlayerYieldsToStack = true,
            )
            val actions = listOf(passPriorityAction(player1))
            autoPassManager.shouldAutoPass(state, player1, actions, fastMode = true) shouldBe true
            autoPassManager.shouldAutoPass(
                state, player1, actions, opponentTurnStops = setOf(Step.PRECOMBAT_MAIN), fastMode = true,
            ) shouldBe false
        }

        test("Fast labels a marked end step after main two") {
            val state = createMockState(player1, player1, Step.POSTCOMBAT_MAIN)
            autoPassManager.getNextStopPoint(state, player1, true, fastMode = true) shouldBe "End Turn"
            autoPassManager.getNextStopPoint(
                state, player1, true, myTurnStops = setOf(Step.END), fastMode = true,
            ) shouldBe "To End Step"
        }

        test("Stop override does not apply when stack is non-empty") {
            // When stack is non-empty, Rule 4 takes precedence (own spell on stack → auto-pass)
            val state = createMockState(player1, player1, Step.UPKEEP, stackEmpty = false, stackControllerId = player1)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)
            )
            // Own spell on stack → auto-pass even with override
            autoPassManager.shouldAutoPass(state, player1, actions, myTurnStops = setOf(Step.UPKEEP)) shouldBe true
        }

        test("My-turn stop override does not affect opponent's turn") {
            val state = createMockState(player2, player1, Step.UPKEEP)
            val actions = listOf(
                passPriorityAction(player2),
                instantSpellAction(player2)
            )
            // My-turn override on UPKEEP should not affect when it's opponent's turn
            autoPassManager.shouldAutoPass(state, player2, actions, myTurnStops = setOf(Step.UPKEEP)) shouldBe true
        }

        test("Opponent-turn stop override does not affect my turn") {
            val state = createMockState(player1, player1, Step.UPKEEP)
            val actions = listOf(
                passPriorityAction(player1),
                instantSpellAction(player1)
            )
            // Opponent-turn override on UPKEEP should not affect when it's my turn
            autoPassManager.shouldAutoPass(state, player1, actions, opponentTurnStops = setOf(Step.UPKEEP)) shouldBe true
        }

        test("getNextStopPoint returns overridden step") {
            // On my turn at end step, normally passes to next main phase
            val state = createMockState(player1, player1, Step.END)
            // Without override and no meaningful actions → skips to next main
            autoPassManager.getNextStopPoint(state, player1, false) shouldBe "To Main 1"
            // With my-turn override on END from COMBAT_DAMAGE → POSTCOMBAT_MAIN stops first
            // (main phases always stop on my turn)
            val combatState = createMockState(player1, player1, Step.COMBAT_DAMAGE)
            autoPassManager.getNextStopPoint(combatState, player1, false, myTurnStops = setOf(Step.END)) shouldBe "To Main 2"
        }

        test("Opponent-turn stop override in getNextStopPoint") {
            // On opponent's turn at main phase, next stop is normally declare attackers or end step
            val state = createMockState(player1, player2, Step.PRECOMBAT_MAIN)
            // With opponent-turn override on BEGIN_COMBAT → stops there, but uses neutral "Pass" on opponent's turn
            autoPassManager.getNextStopPoint(state, player1, false, opponentTurnStops = setOf(Step.BEGIN_COMBAT)) shouldBe "Pass"
        }
    }

    context("Persistent yields (backlog §C)") {
        test("auto-pass on an opponent's ability the player has yielded to") {
            val state = createMockState(
                priorityPlayerId = player1,
                activePlayerId = player2,
                step = Step.PRECOMBAT_MAIN,
                stackEmpty = false,
                stackControllerId = player2,
                stackItemType = StackItemType.ABILITY,
                stackAbilityIdentity = AbilityIdentity("Yielded Card", AbilityId("y")),
                priorityPlayerYieldsToStack = true
            )
            autoPassManager.shouldAutoPass(state, player1, listOf(passPriorityAction(player1))) shouldBe true
        }

        test("without a yield, an opponent's ability on the stack still stops") {
            val state = createMockState(
                priorityPlayerId = player1,
                activePlayerId = player2,
                step = Step.PRECOMBAT_MAIN,
                stackEmpty = false,
                stackControllerId = player2,
                stackItemType = StackItemType.ABILITY,
                stackAbilityIdentity = AbilityIdentity("Yielded Card", AbilityId("y")),
                priorityPlayerYieldsToStack = false
            )
            autoPassManager.shouldAutoPass(state, player1, listOf(passPriorityAction(player1))) shouldBe false
        }
    }
})
