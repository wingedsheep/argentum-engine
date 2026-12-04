package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Geth, Lord of the Vault (SOM #64) — "{X}{B}: Put target artifact or creature card with mana
 * value X from an opponent's graveyard onto the battlefield tapped under your control. Then that
 * player mills X cards."
 *
 * Covers what depends on execution rather than the script: the X chosen at activation gates the
 * target's mana value, the stolen card enters tapped under Geth's controller while the *owner*
 * (the opponent) is the one who mills X, and a card in your own graveyard isn't a legal target.
 */
class GethLordOfTheVaultScenarioTest : ScenarioTestBase() {

    private val abilityId
        get() = cardRegistry.getCard("Geth, Lord of the Vault")!!.script.activatedAbilities[0].id

    private fun board() = scenario()
        .withPlayers("Alice", "Bob")
        .withCardOnBattlefield(1, "Geth, Lord of the Vault")
        .withLandsOnBattlefield(1, "Swamp", 4)
        .withCardInGraveyard(2, "Grizzly Bears")
        .withCardInGraveyard(1, "Centaur Courser")
        .withCardInLibrary(1, "Swamp")
        .withCardInLibrary(2, "Swamp")
        .withCardInLibrary(2, "Swamp")
        .withCardInLibrary(2, "Swamp")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.activate(target: EntityId, x: Int) = execute(
        ActivateAbility(
            playerId = player1Id,
            sourceId = findPermanent("Geth, Lord of the Vault")!!,
            abilityId = abilityId,
            targets = listOf(entityIdToChosenTarget(state, target)),
            xValue = x,
        )
    )

    init {
        test("X=2 takes the opponent's 2-drop tapped under your control and its owner mills 2") {
            val game = board()
            val bears = game.findCardsInGraveyard(2, "Grizzly Bears").single()

            game.activate(bears, 2).error shouldBe null
            game.resolveStack()

            val stolen = game.findPermanent("Grizzly Bears")
            withClue("Grizzly Bears is on the battlefield") { stolen shouldNotBe null }
            withClue("under Geth's controller") {
                game.state.projectedState.getController(stolen!!) shouldBe game.player1Id
            }
            withClue("tapped") { game.state.getEntity(stolen!!)?.has<TappedComponent>() shouldBe true }
            withClue("the opponent (the card's owner) mills X = 2") {
                game.librarySize(2) shouldBe 1
                game.graveyardSize(2) shouldBe 2
            }
            withClue("Geth's controller mills nothing") { game.librarySize(1) shouldBe 1 }
        }

        test("the target must have mana value exactly X") {
            val game = board()
            val bears = game.findCardsInGraveyard(2, "Grizzly Bears").single()

            withClue("X=3 can't target a mana-value-2 card") {
                game.activate(bears, 3).error shouldNotBe null
            }
            withClue("X=1 can't either") {
                game.activate(bears, 1).error shouldNotBe null
            }
        }

        test("a creature card in your own graveyard isn't a legal target") {
            val game = board()
            val courser = game.findCardsInGraveyard(1, "Centaur Courser").single()

            game.activate(courser, 3).error shouldNotBe null
        }
    }
}
