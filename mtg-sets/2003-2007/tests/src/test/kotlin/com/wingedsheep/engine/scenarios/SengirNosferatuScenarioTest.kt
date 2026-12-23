package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.tsp.cards.SengirNosferatu
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CreateTokenEffect
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Sengir Nosferatu (TSP #128): it exiles itself for a Bat, and the Bat brings back any exiled card
 * named Sengir Nosferatu, whoever owns it, under its owner's control.
 */
class SengirNosferatuScenarioTest : ScenarioTestBase() {

    private val nosferatuName = "Sengir Nosferatu"
    private val exileAbility = SengirNosferatu.activatedAbilities.single()
    private val batAbility = (exileAbility.effect as CreateTokenEffect).activatedAbilities.single()

    private fun board() = scenario()
        .withPlayers("Alice", "Bob")
        .withLandsOnBattlefield(1, "Swamp", 4)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    /** Exile [nosferatu] for its Bat and return the Bat. */
    private fun TestGame.makeBat(nosferatu: EntityId): EntityId {
        execute(ActivateAbility(player1Id, nosferatu, exileAbility.id)).error shouldBe null
        withClue("exiling it is a cost, paid before the ability resolves") {
            state.getBattlefield().contains(nosferatu) shouldBe false
            findPermanent("Bat Token") shouldBe null
        }
        resolveStack()
        return findPermanent("Bat Token")!!
    }

    private fun TestGame.sacrificeBat(bat: EntityId) {
        execute(ActivateAbility(player1Id, bat, batAbility.id)).error shouldBe null
        withClue("the Bat is sacrificed as a cost") { isOnBattlefield("Bat Token") shouldBe false }
        resolveStack()
    }

    init {
        test("it becomes a 1/2 flying Bat, which brings it back") {
            val game = board().withCardOnBattlefield(1, nosferatuName).build()

            val bat = game.makeBat(game.findPermanent(nosferatuName)!!)
            game.isInExile(1, nosferatuName) shouldBe true
            game.state.projectedState.getPower(bat) shouldBe 1
            game.state.projectedState.getToughness(bat) shouldBe 2
            game.state.projectedState.hasKeyword(bat, Keyword.FLYING) shouldBe true

            game.sacrificeBat(bat)
            game.isInExile(1, nosferatuName) shouldBe false
            game.state.projectedState.getController(game.findPermanent(nosferatuName)!!) shouldBe game.player1Id
        }

        test("with one exiled for each player, the Bat's controller chooses, and it returns to its owner") {
            val game = board()
                .withCardOnBattlefield(1, nosferatuName)
                .withCardInExile(2, nosferatuName)
                .build()
            val mine = game.findPermanent(nosferatuName)!!
            val theirs = game.state.getExile(game.player2Id).single()

            game.sacrificeBat(game.makeBat(mine))

            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            decision.playerId shouldBe game.player1Id
            decision.options shouldContainExactlyInAnyOrder listOf(mine, theirs)
            decision.minSelections shouldBe 1
            decision.maxSelections shouldBe 1
            game.selectCards(listOf(theirs)).error shouldBe null

            game.state.getBattlefield().contains(theirs) shouldBe true
            game.state.projectedState.getController(theirs) shouldBe game.player2Id
            game.isInExile(1, nosferatuName) shouldBe true
        }

        test("nothing returns if no card of that name is in exile any more") {
            val game = board()
                .withCardOnBattlefield(1, nosferatuName)
                .withCardInExile(1, "Grizzly Bears")
                .withCardInHand(1, "Pull from Eternity")
                .withLandsOnBattlefield(1, "Plains", 2)
                .build()
            val nosferatu = game.findPermanent(nosferatuName)!!
            val bat = game.makeBat(nosferatu)
            game.execute(
                CastSpell(
                    game.player1Id,
                    game.findCardsInHand(1, "Pull from Eternity").single(),
                    listOf(ChosenTarget.Card(nosferatu, game.player1Id, Zone.EXILE)),
                )
            ).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, nosferatuName) shouldBe true

            game.sacrificeBat(bat)
            game.hasPendingDecision() shouldBe false
            game.isOnBattlefield(nosferatuName) shouldBe false
            game.isInExile(1, "Grizzly Bears") shouldBe true
        }

        test("a face-down exiled card has no name, so it can't be returned") {
            val game = board().withCardOnBattlefield(1, nosferatuName).build()
            val nosferatu = game.findPermanent(nosferatuName)!!
            val bat = game.makeBat(nosferatu)
            game.state = game.state.updateEntity(nosferatu) { it.with(FaceDownComponent) }

            game.sacrificeBat(bat)
            withClue("asked with nothing to pick, so the face-down card isn't given away") {
                game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>().options shouldBe emptyList()
            }
            game.skipSelection().error shouldBe null
            game.hasPendingDecision() shouldBe false
            game.isOnBattlefield(nosferatuName) shouldBe false
        }

        test("a Clone exiled as Sengir Nosferatu is just Clone in exile, so it can't return") {
            val game = board()
                .withCardOnBattlefield(1, nosferatuName)
                .withCardInHand(1, "Clone")
                .withLandsOnBattlefield(1, "Island", 4)
                .withLandsOnBattlefield(1, "Swamp", 2)
                .build()
            val original = game.findPermanent(nosferatuName)!!
            game.castSpell(1, "Clone").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(original)).error shouldBe null
            val clone = game.findPermanents(nosferatuName).single { it != original }

            game.sacrificeBat(game.makeBat(clone))
            game.hasPendingDecision() shouldBe false
            game.isInExile(1, "Clone") shouldBe true
            game.findPermanents(nosferatuName) shouldBe listOf(original)
        }
    }
}
