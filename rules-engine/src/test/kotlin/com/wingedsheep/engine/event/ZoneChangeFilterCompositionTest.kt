package com.wingedsheep.engine.event

import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggerBinding
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ZoneChangeFilterCompositionTest : FunSpec({
    val you = EntityId.of("you")
    val opponent = EntityId.of("opponent")
    val id = EntityId.of("departed")
    val predicates = PredicateEvaluator(cardRegistry = null)
    val matcher = TriggerMatcher(predicates, predicates.conditions)

    fun matches(
        filter: GameObjectFilter,
        type: String,
        tapped: Boolean = false,
        controller: EntityId = you,
        token: Boolean = false,
    ): Boolean {
        val event = ZoneChangeEvent(
            id, "Object", Zone.BATTLEFIELD, Zone.GRAVEYARD, opponent,
            lastKnown = EntitySnapshot(
                entityId = id, controllerId = controller, typeLine = TypeLine.parse(type),
                wasTapped = tapped, wasToken = token,
            ),
        )
        val triggered = matcher.matchesZoneChangeTrigger(
            EventPattern.ZoneChangeEvent(filter, from = Zone.BATTLEFIELD),
            TriggerBinding.OTHER, event, EntityId.of("observer"), you, GameState(),
        )
        val snapshotMatch = predicates.matchesSnapshot(
            GameState(), requireNotNull(event.lastKnown), filter, PredicateContext(controllerId = you)
        )
        snapshotMatch shouldBe triggered
        return triggered
    }

    val objects = GameObjectFilter.Artifact or GameObjectFilter.Creature.tapped()

    test("shared control uses the last controller while tapped applies only to creatures") {
        val filter = objects.youControl()
        matches(filter, "Artifact") shouldBe true
        matches(filter, "Creature") shouldBe false
        matches(filter, "Creature", tapped = true) shouldBe true
        matches(filter, "Artifact", controller = opponent) shouldBe false
        matches(filter, "Creature", tapped = true, controller = opponent) shouldBe false
    }

    test("each union must match, including shared restrictions and nested branch predicates") {
        val qualifications = GameObjectFilter.Any.tapped() or GameObjectFilter.Any.token()
        for (filter in listOf(objects and qualifications, qualifications and objects)) {
            val gated = filter.nontoken().youControl()
            matches(gated, "Artifact", tapped = true) shouldBe true
            matches(gated, "Artifact") shouldBe false
            matches(gated, "Land", tapped = true) shouldBe false
            matches(gated, "Artifact", token = true) shouldBe false
            matches(filter, "Artifact", token = true) shouldBe true
            matches(filter.tapped(), "Artifact", token = true) shouldBe false
        }
    }
})
