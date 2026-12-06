package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.som.cards.VulshokReplica
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Geosurge — "Add seven {R}. Spend this mana only to cast artifact or creature spells." */
class GeosurgeScenarioTest : FunSpec({

    fun GameTestDriver.pool(): ManaPoolComponent =
        state.getEntity(player1)?.get<ManaPoolComponent>() ?: ManaPoolComponent()

    /** Player 1 has resolved Geosurge and has no other mana source. */
    fun afterGeosurge() = GameTestDriver().apply {
        registerCards(TestCards.all)
        initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
        giveMana(player1, Color.RED, 4)
        castSpell(player1, putCardInHand(player1, "Geosurge")).error shouldBe null
        bothPass()
    }

    fun GameTestDriver.activateReplica(source: EntityId): ExecutionResult = submit(
        ActivateAbility(
            playerId = player1,
            sourceId = source,
            abilityId = VulshokReplica.activatedAbilities.single().id,
            targets = listOf(ChosenTarget.Player(player2))
        )
    )

    test("adds seven red mana, all of it restricted") {
        val d = afterGeosurge()

        d.pool().red shouldBe 0
        d.pool().restrictedMana.map { it.color } shouldBe List(7) { Color.RED }
    }

    test("pays for an artifact spell, a creature spell and an artifact creature spell") {
        val d = afterGeosurge()

        d.castSpell(d.player1, d.putCardInHand(d.player1, "Torpor Orb")).error shouldBe null
        d.pool().restrictedMana.size shouldBe 5
        d.bothPass()
        d.castSpell(d.player1, d.putCardInHand(d.player1, "Test Goblin Scout")).error shouldBe null
        d.pool().restrictedMana.size shouldBe 4
        d.bothPass()
        d.castSpell(d.player1, d.putCardInHand(d.player1, "Artifact Creature")).error shouldBe null
        d.pool().restrictedMana.size shouldBe 2
        d.bothPass()

        d.findPermanent(d.player1, "Torpor Orb") shouldNotBe null
        d.findPermanent(d.player1, "Test Goblin Scout") shouldNotBe null
        d.findPermanent(d.player1, "Artifact Creature") shouldNotBe null
    }

    test("can't pay for an instant spell") {
        val d = afterGeosurge()
        val bolt = d.putCardInHand(d.player1, "Lightning Bolt")

        d.castSpell(d.player1, bolt, listOf(d.player2)).error shouldNotBe null

        d.giveMana(d.player1, Color.RED, 1)
        d.castSpell(d.player1, bolt, listOf(d.player2)).error shouldBe null
        d.pool().restrictedMana.size shouldBe 7
    }

    test("can't pay to activate an ability, even an artifact creature's") {
        val d = afterGeosurge()
        val replica = d.putCreatureOnBattlefield(d.player1, "Vulshok Replica")

        d.activateReplica(replica).error shouldNotBe null
        d.findPermanent(d.player1, "Vulshok Replica") shouldBe replica

        d.giveMana(d.player1, Color.RED, 2)
        d.activateReplica(replica).error shouldBe null
        d.pool().restrictedMana.size shouldBe 7
        d.bothPass()
        d.assertLifeTotal(d.player2, 17)
    }
})
