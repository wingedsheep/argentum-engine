package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Retether (PLC #13) — {3}{W} Sorcery.
 *
 * "Return each Aura card from your graveyard to the battlefield. Only creatures can be enchanted
 *  this way. (Aura cards that can't enchant a creature on the battlefield remain in your graveyard.)"
 */
class RetetherScenarioTest : ScenarioTestBase() {

    private fun retether() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardInHand(1, "Retether")
        .withLandsOnBattlefield(1, "Plains", 4)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    private fun TestGame.castRetether() {
        castSpell(1, "Retether").error shouldBe null
        resolveStack()
    }

    /**
     * Answer one host question per entry of [hosts] (Aura name to the host to pick), in whatever
     * order the Auras are asked about, checking each offers exactly [offered]. Nothing may have
     * returned while a question is still open.
     */
    private fun TestGame.chooseHosts(
        hosts: Map<String, EntityId>,
        offered: Map<String, List<EntityId>>,
    ): ExecutionResult {
        val asked = mutableListOf<String>()
        lateinit var last: ExecutionResult
        repeat(hosts.size) {
            val decision = getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            decision.playerId shouldBe player1Id
            val aura = state.getEntity(decision.context.sourceId!!)!!.get<CardComponent>()!!.name
            withClue("every host is chosen before any Aura returns") {
                hosts.keys.none { isOnBattlefield(it) } shouldBe true
            }
            withClue("hosts offered for $aura") {
                decision.legalTargets[0]!! shouldContainExactlyInAnyOrder offered.getValue(aura)
            }
            asked += aura
            last = selectTargets(listOf(hosts.getValue(aura)))
            last.error shouldBe null
        }
        asked shouldContainExactlyInAnyOrder hosts.keys.toList()
        hasPendingDecision() shouldBe false
        return last
    }

    private fun TestGame.hostOf(aura: String): EntityId? =
        state.getEntity(findPermanent(aura)!!)?.get<AttachedToComponent>()?.targetId

    init {
        context("Retether") {

            test("each Aura is offered only the creatures it can enchant, whoever controls them") {
                val game = retether()
                    .withCardInGraveyard(1, "Confiscate")
                    .withCardInGraveyard(1, "Psychic Venom")
                    .withCardInGraveyard(1, "Holy Strength")
                    .withCardInGraveyard(1, "Hill Giant")
                    .withCardInGraveyard(1, "Glorious Anthem")
                    .withCardInGraveyard(2, "Pacifism")
                    .withCardOnBattlefield(1, "Dryad Arbor")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Ornithopter")
                    .build()
                val arbor = game.findPermanent("Dryad Arbor")!!
                val bears = game.findPermanent("Grizzly Bears")!!
                val thopter = game.findPermanent("Ornithopter")!!
                game.castRetether()

                game.chooseHosts(
                    hosts = mapOf("Confiscate" to bears, "Psychic Venom" to arbor, "Holy Strength" to thopter),
                    offered = mapOf(
                        // Enchant permanent: the Plains are legal for it, but not this way.
                        "Confiscate" to listOf(arbor, bears, thopter),
                        // Enchant land: only the land that is also a creature (ruling).
                        "Psychic Venom" to listOf(arbor),
                        "Holy Strength" to listOf(arbor, bears, thopter),
                    ),
                )
                game.resolveStack()

                game.hostOf("Confiscate") shouldBe bears
                game.hostOf("Psychic Venom") shouldBe arbor
                game.hostOf("Holy Strength") shouldBe thopter
                withClue("Confiscate returned under your control") {
                    game.state.projectedState.getController(bears) shouldBe game.player1Id
                }
                withClue("non-Aura cards and the opponent's graveyard are untouched") {
                    game.isInGraveyard(1, "Hill Giant") shouldBe true
                    game.isInGraveyard(1, "Glorious Anthem") shouldBe true
                    game.isInGraveyard(2, "Pacifism") shouldBe true
                }
            }

            test("an Aura that can enchant only noncreature permanents stays while the others return") {
                val game = retether()
                    .withCardInGraveyard(1, "Psychic Venom")
                    .withCardInGraveyard(1, "Holy Strength")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .build()
                val bears = game.findPermanent("Grizzly Bears")!!
                game.castRetether()

                game.chooseHosts(mapOf("Holy Strength" to bears), mapOf("Holy Strength" to listOf(bears)))

                game.hostOf("Holy Strength") shouldBe bears
                withClue("the Plains are legal for 'enchant land', but aren't creatures") {
                    game.isInGraveyard(1, "Psychic Venom") shouldBe true
                    game.isOnBattlefield("Psychic Venom") shouldBe false
                }
            }

            test("with no creature on the battlefield every Aura stays in the graveyard") {
                val game = retether()
                    .withCardInGraveyard(1, "Confiscate")
                    .withCardInGraveyard(1, "Holy Strength")
                    .build()
                game.castRetether()

                game.hasPendingDecision() shouldBe false
                game.isInGraveyard(1, "Confiscate") shouldBe true
                game.isInGraveyard(1, "Holy Strength") shouldBe true
                game.isInGraveyard(1, "Retether") shouldBe true
            }

            test("legality ignores the Auras returning alongside: both return, then one falls off") {
                // The Tattoo Ward ruling, with White Ward's protection from white against Holy Strength.
                val game = retether()
                    .withCardInGraveyard(1, "White Ward")
                    .withCardInGraveyard(1, "Holy Strength")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .build()
                val bears = game.findPermanent("Grizzly Bears")!!
                game.castRetether()

                val result = game.chooseHosts(
                    hosts = mapOf("White Ward" to bears, "Holy Strength" to bears),
                    offered = mapOf("White Ward" to listOf(bears), "Holy Strength" to listOf(bears)),
                )

                withClue("both Auras entered the battlefield") {
                    result.events.filterIsInstance<ZoneChangeEvent>()
                        .filter { it.toZone == Zone.BATTLEFIELD }
                        .map { it.entityName } shouldContainExactlyInAnyOrder listOf("White Ward", "Holy Strength")
                }
                withClue("state-based actions then put Holy Strength into the graveyard") {
                    game.hostOf("White Ward") shouldBe bears
                    game.isOnBattlefield("Holy Strength") shouldBe false
                    game.isInGraveyard(1, "Holy Strength") shouldBe true
                }
            }
        }
    }
}
