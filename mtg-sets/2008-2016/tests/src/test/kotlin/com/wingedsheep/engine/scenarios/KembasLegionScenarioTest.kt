package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mbs.cards.KembasLegion
import com.wingedsheep.mtg.sets.definitions.mrd.cards.Bonesplitter
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Kemba's Legion (MBS #9) — "This creature can block an additional creature each combat for each
 * Equipment attached to this creature."
 *
 * The first card on `CanBlockAdditionalForCreatureGroup.dynamicCount`: the cap is one block plus
 * one per Equipment, read off the live attachments. Unequipped it blocks exactly one attacker;
 * with two Equipment it blocks three and is refused a fourth.
 */
class KembasLegionScenarioTest : FunSpec({

    fun GameTestDriver.attachEquipment(playerId: EntityId, cardName: String, creatureId: EntityId) {
        val equipmentId = putPermanentOnBattlefield(playerId, cardName)
        var newState = state.updateEntity(equipmentId) { c -> c.with(AttachedToComponent(creatureId)) }
        val existing = newState.getEntity(creatureId)?.get<AttachmentsComponent>()?.attachedIds ?: emptyList()
        newState = newState.updateEntity(creatureId) { c -> c.with(AttachmentsComponent(existing + equipmentId)) }
        replaceState(newState)
    }

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(KembasLegion, Bonesplitter))
        d.initMirrorMatch(deck = Deck.of("Forest" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.attackers(count: Int): List<EntityId> =
        (1..count).map {
            putCreatureOnBattlefield(player1, "Grizzly Bears").also { id -> removeSummoningSickness(id) }
        }

    fun GameTestDriver.declareBlock(attackerCount: Int, equipment: Int): String? {
        val p2 = getOpponent(player1)
        val bears = attackers(attackerCount)
        val legion = putCreatureOnBattlefield(p2, "Kemba's Legion")
        repeat(equipment) { attachEquipment(p2, "Bonesplitter", legion) }
        state.projectedState.getAdditionalBlockCount(legion) shouldBe equipment

        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player1, bears, p2).outcome shouldBe Outcome.Done
        bothPass()
        return declareBlockers(p2, mapOf(legion to bears)).error
    }

    test("unequipped, it can't block two attackers") {
        withClue("no Equipment means no additional block") {
            driver().declareBlock(attackerCount = 2, equipment = 0) shouldNotBe null
        }
    }

    test("with two Equipment it blocks three attackers") {
        withClue("one block plus one per Equipment") {
            driver().declareBlock(attackerCount = 3, equipment = 2) shouldBe null
        }
    }

    test("with two Equipment it can't block a fourth attacker") {
        withClue("four blocks exceeds 1 + 2") {
            driver().declareBlock(attackerCount = 4, equipment = 2) shouldNotBe null
        }
    }
})
