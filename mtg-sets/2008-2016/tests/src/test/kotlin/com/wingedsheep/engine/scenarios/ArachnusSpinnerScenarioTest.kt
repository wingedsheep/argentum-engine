package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Arachnus Spinner (M12 #162) — "Tap an untapped Spider you control: Search your graveyard and/or
 * library for a card named Arachnus Web and put it onto the battlefield attached to target creature.
 * If you search your library this way, shuffle."
 *
 * Pins that the Spinner can tap itself to pay, that a non-Spider can't, that a Web from either zone
 * enters attached to the *targeted* creature, and that a graveyard-only search leaves the library
 * unsearched (only graveyard Webs offered).
 */
class ArachnusSpinnerScenarioTest : ScenarioTestBase() {

    private val bothZones = "Search your graveyard and library"
    private val graveyardOnly = "Search your graveyard"

    private val abilityId by lazy {
        cardRegistry.getCard("Arachnus Spinner")!!.script.activatedAbilities.single().id
    }

    private fun board() = scenario()
        .withPlayers("Alice", "Bob")
        .withCardOnBattlefield(1, "Arachnus Spinner")
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardOnBattlefield(2, "Hill Giant")
        .withCardInGraveyard(1, "Arachnus Web")
        .withCardInLibrary(1, "Arachnus Web")
        .apply { repeat(4) { withCardInLibrary(1, "Forest") } }
        .withActivePlayer(1)
        .withPriorityPlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.activate(tapped: EntityId, target: EntityId) =
        execute(
            ActivateAbility(
                player1Id, findPermanent("Arachnus Spinner")!!, abilityId, listOf(ChosenTarget.Permanent(target)),
                costPayment = AdditionalCostPayment(tappedPermanents = listOf(tapped)),
            )
        )

    private fun TestGame.choose(option: String) {
        val choice = getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
        submitDecision(OptionChosenResponse(choice.id, choice.options.indexOf(option))).error shouldBe null
    }

    init {
        context("Arachnus Spinner") {

            test("tapping itself, it puts the graveyard Web onto the battlefield attached to the target creature") {
                val game = board()
                val spinner = game.findPermanent("Arachnus Spinner")!!
                val giant = game.findPermanent("Hill Giant")!!
                val graveyardWeb = game.findCardsInGraveyard(1, "Arachnus Web").single()

                game.activate(spinner, giant).error shouldBe null
                game.state.getEntity(spinner)?.has<TappedComponent>() shouldBe true
                game.resolveStack()
                game.choose(graveyardOnly)

                val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
                withClue("a graveyard-only search doesn't reach the library's Web") {
                    decision.options shouldContainExactly listOf(graveyardWeb)
                }
                game.selectCards(listOf(graveyardWeb)).error shouldBe null
                game.resolveStack()

                val web = game.findPermanent("Arachnus Web")!!
                game.state.getEntity(web)!!.get<AttachedToComponent>()?.targetId shouldBe giant
                game.findCardsInGraveyard(1, "Arachnus Web").size shouldBe 0
                game.findCardsInLibrary(1, "Arachnus Web").size shouldBe 1
            }

            test("searching the library too finds the library Web and attaches it to the target") {
                val game = board()
                val bears = game.findPermanent("Grizzly Bears")!!
                val giant = game.findPermanent("Hill Giant")!!
                val libraryWeb = game.findCardsInLibrary(1, "Arachnus Web").single()

                game.activate(game.findPermanent("Arachnus Spinner")!!, giant).error shouldBe null
                game.resolveStack()
                game.choose(bothZones)
                game.selectCards(listOf(libraryWeb)).error shouldBe null
                game.resolveStack()

                game.state.getEntity(libraryWeb)!!.get<AttachedToComponent>()?.targetId shouldBe giant
                game.findCardsInLibrary(1, "Arachnus Web").size shouldBe 0
                game.findCardsInGraveyard(1, "Arachnus Web").size shouldBe 1
                game.state.getEntity(bears)?.has<TappedComponent>() shouldBe false
            }

            test("a non-Spider can't pay the cost") {
                val game = board()
                val bears = game.findPermanent("Grizzly Bears")!!
                val giant = game.findPermanent("Hill Giant")!!

                game.activate(bears, giant).error shouldNotBe null
            }
        }
    }
}
