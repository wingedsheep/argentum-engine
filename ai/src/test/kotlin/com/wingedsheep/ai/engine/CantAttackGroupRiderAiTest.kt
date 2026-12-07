package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.HoldPolicy
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TimingVerdict
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Intimidation Bolt ("deals 3 damage to target creature. Other creatures can't attack this turn"):
 * the can't-attack rider binds our creatures too. Cast in our own precombat main it killed the
 * opponent's Hill Giant and kept our Craw Wurm home — the board score saw the removal, not the six
 * damage it cost. After our attack, or with nothing of ours able to attack, the rider is free.
 */
class CantAttackGroupRiderAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    private fun TestGame.choice(): GameAction =
        AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE).chooseAction(state)

    private fun TestGame.bolt() = CastSpell(
        player1Id,
        state.getZone(player1Id, Zone.HAND).first { state.getEntity(it)?.get<CardComponent>()?.name == "Intimidation Bolt" },
        targets = listOf(ChosenTarget.Permanent(findPermanent("Hill Giant")!!)),
    )

    private fun TestGame.boltVerdict(): TimingVerdict =
        HoldPolicy(intents, refuseWastedPayoffs = true).verdictFor(state, player1Id, "Intimidation Bolt", cast = bolt())

    private fun position(ourCreature: String) = scenario()
        .withPlayers()
        .withTurnNumber(8)
        .withActivePlayer(1)
        .withLandsOnBattlefield(1, "Mountain", 2)
        .withLandsOnBattlefield(1, "Plains", 2)
        .withCardInHand(1, "Intimidation Bolt")
        .withCardOnBattlefield(1, ourCreature)
        .withCardOnBattlefield(2, "Hill Giant")
        .withLandsOnBattlefield(2, "Forest", 4)
        .build()
        .advanceToPriority(1, Step.PRECOMBAT_MAIN)

    init {
        test("before our attack, the bolt waits rather than keep our own attacker home") {
            val game = position("Craw Wurm")

            game.boltVerdict() shouldBe TimingVerdict.NoWindow
            (game.choice() as? CastSpell)?.cardId shouldNotBe game.bolt().cardId
        }

        test("with nothing of ours able to attack, the rider costs nothing and the bolt is free to go") {
            position("Wall of Stone").boltVerdict() shouldNotBe TimingVerdict.NoWindow
        }
    }
}
