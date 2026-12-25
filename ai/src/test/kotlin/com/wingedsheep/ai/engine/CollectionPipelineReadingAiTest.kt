package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.HoldPolicy
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.ai.engine.knowledge.TimingVerdict
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

class CollectionPipelineReadingAiTest : ScenarioTestBase() {
    private fun tags(name: String) = CardIntentAnalyzer.analyze(cardRegistry.requireCard(name)).tags

    private fun TestGame.chooseForFirstPlayer(): CardsSelectedResponse {
        val decision = state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        decision.playerId shouldBe player1Id
        val response = AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE)
            .respondToDecision(state, decision).shouldBeInstanceOf<CardsSelectedResponse>()
        submitDecision(response).error shouldBe null
        return response
    }

    init {
        test("a search leaves the only Plains for its second pick even when the dual supplies a missing color") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardOnBattlefield(1, "Krosan Verge")
                .withCardInHand(1, "Suntail Hawk")
                .withCardInLibrary(1, "Savannah")
                .withCardInLibrary(1, "Forest")
                .build()
            val verge = game.findPermanent("Krosan Verge")!!
            val search = cardRegistry.requireCard("Krosan Verge").script.activatedAbilities.single { !it.isManaAbility }
            val forest = game.findCardsInLibrary(1, "Forest")
            val dual = game.findCardsInLibrary(1, "Savannah")
            game.execute(ActivateAbility(game.player1Id, verge, search.id)).error shouldBe null
            game.resolveStack()
            game.chooseForFirstPlayer().selectedCards shouldBe forest
            game.chooseForFirstPlayer().selectedCards shouldBe dual
            game.findPermanent("Savannah") shouldNotBe null
            game.findPermanent("Forest") shouldNotBe null
        }

        for ((name, cost) in mapOf("Wormfang Newt" to 2, "Wormfang Turtle" to 3)) {
            test("$name exiles the tapped land and keeps the untapped one") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Plains")
                    .withCardOnBattlefield(1, "Island", tapped = true)
                    .withCardInHand(1, name)
                    .build()
                game.state = game.state.updateEntity(game.player1Id) { it.with(ManaPoolComponent(blue = cost)) }
                val tapped = game.findPermanent("Island")!!
                game.castSpell(1, name).error shouldBe null
                game.resolveStack()
                game.chooseForFirstPlayer().selectedCards shouldBe listOf(tapped)
                game.findPermanent("Plains") shouldNotBe null
            }
        }

        test("a returning Aura can give a surviving attacker lethal power") {
            val name = "Infectious Rage"
            AiReadingAudit.audit(cardRegistry.requireCard(name)).shouldBeEmpty()
            tags(name) shouldContain IntentTag.RECURSION
            val result = PuzzleRunner(cardRegistry) { scenario() }.run(
                AiPuzzle(
                    id = "returning-aura-lethal", category = PuzzleCategory.LAST_CHANCE,
                    expectation = "Give the Bears enough power for lethal", aiSeat = 1,
                    position = { s ->
                        s.withPlayers()
                            .withLifeTotal(2, 4)
                            .withLandsOnBattlefield(1, "Mountain", 2)
                            .withCardInHand(1, name)
                            .withCardOnBattlefield(1, "Grizzly Bears")
                            .build()
                    },
                    check = {
                        shouldCast(name)
                        shouldTarget("Grizzly Bears")
                    },
                ),
                AiProfile.LIVE,
            )
            result.passed shouldBe true
        }

        test("the attacker pays from the graveyard while keeping the ability that lets it fly") {
            AiReadingAudit.audit(cardRegistry.requireCard("Web of Inertia")).shouldBeEmpty()
            tags("Web of Inertia") shouldContain IntentTag.GRAVEYARD_HATE
            tags("Web of Inertia") shouldContain IntentTag.PROTECTION
            val game = scenario().withPlayers()
                .withLifeTotal(2, 3)
                .withCardOnBattlefield(1, "Island")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Web of Inertia")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInGraveyard(1, "Wonder")
                .withCardInGraveyard(1, "Forest")
                .build()
            val spare = game.findCardsInGraveyard(1, "Forest")
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.resolveStack()
            game.chooseForFirstPlayer().selectedCards shouldBe spare
            game.findCardsInGraveyard(1, "Wonder").size shouldBe 1
        }

        test("a flashback search stocks our own graveyard even when the opponent also has cards to find") {
            val name = "Quiet Speculation"
            val card = cardRegistry.requireCard(name)
            AiReadingAudit.audit(card).shouldBeEmpty()
            tags(name) shouldContain IntentTag.TUTOR
            SynergyAxes.of(card).feeds shouldContain SynergyAxis.GRAVEYARD
            SynergyAxes.of(card).rewards shouldNotContain SynergyAxis.GRAVEYARD
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInHand(1, name)
                .withCardInLibrary(1, "Battle Screech")
                .withCardInLibrary(2, "Battle Screech")
                .build()
            val cast = GameSimulator(cardRegistry).getLegalActions(game.state, game.player1Id)
                .first { it.action is CastSpell }
            val filled = TargetSelection.fillHeuristically(
                game.state, cast, game.player1Id, fillPartialRequirements = true,
                intents = IntentCatalog.of(cardRegistry), polarityFromEffect = true,
            ) as CastSpell
            filled.targets shouldBe listOf(ChosenTarget.Player(game.player1Id))
        }

        test("the last chooser exiles a graveyard card to survive the loss for each card left") {
            val name = "Grave Consequences"
            SynergyAxes.of(cardRegistry.requireCard(name)).rewards shouldNotContain SynergyAxis.GRAVEYARD
            val game = scenario().withPlayers()
                .withActivePlayer(1)
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInHand(1, name)
                .withCardInLibrary(1, "Swamp")
                .withLifeTotal(2, 1)
                .withCardInGraveyard(2, "Forest")
                .build()
            game.castSpell(1, name).error shouldBe null
            game.resolveStack()
            val decision = game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            decision.playerId shouldBe game.player2Id
            val response = AIPlayer.create(cardRegistry, game.player2Id, AiProfile.LIVE)
                .respondToDecision(game.state, decision).shouldBeInstanceOf<CardsSelectedResponse>()
            response.selectedCards shouldBe game.findCardsInGraveyard(2, "Forest")
            game.submitDecision(response).error shouldBe null
            game.getLifeTotal(2) shouldBe 1
            game.graveyardSize(2) shouldBe 0
        }

        test("a player choosing from the caster's revealed cards preserves their library origin") {
            tags("Manifold Insights") shouldContain IntentTag.DRAW
        }

        test("a card can be brought back from another player's graveyard or a shared selection") {
            tags("Dredge the Mire") shouldContain IntentTag.RECURSION
            tags("Tariel, Reckoner of Souls") shouldContain IntentTag.RECURSION
            tags("Grave Sifter") shouldContain IntentTag.RECURSION
            tags("Nahiri, the Lithomancer") shouldContain IntentTag.RECURSION
            tags("Sproutback Trudge") shouldContain IntentTag.RECURSION
        }

        test("a manifested creature depends on who gets it, and a face-down land is no creature") {
            tags("Scroll of Fate") shouldContain IntentTag.TOKEN_MAKER
            tags("Thieving Amalgam") shouldContain IntentTag.TOKEN_MAKER
            tags("Reality Shift") shouldNotContain IntentTag.TOKEN_MAKER
            tags("Yedora, Grave Gardener") shouldContain IntentTag.RAMP
            tags("Yedora, Grave Gardener") shouldNotContain IntentTag.TOKEN_MAKER
        }

        test("a play permission follows the exiled card and its expiry") {
            tags("Author of Shadows") shouldContain IntentTag.DRAW
            val mist = cardRegistry.requireCard("Primordial Mist").script.activatedAbilities.single()
            CardIntentAnalyzer.analyzeEffect(mist.effect).tags shouldContain IntentTag.IMPULSE
        }

        test("a collection can supply an attachment, keyword counters, or the size of a pump") {
            tags("Heavenly Blademaster") shouldContain IntentTag.EQUIPMENT_RELOCATION
            tags("Kathril, Aspect Warper") shouldContain IntentTag.EVASION_GRANT
            tags("Pako, Arcane Retriever") shouldContain IntentTag.PUMP
        }

        test("a source's recorded object is unavailable if its entry had no creature to return") {
            val name = "Diabolic Servitude"
            val policy = HoldPolicy(IntentCatalog.of(cardRegistry), refuseWastedPayoffs = true)
            fun verdict(buried: String): TimingVerdict {
                val game = scenario().withPlayers().withTurnNumber(5)
                    .withLandsOnBattlefield(1, "Swamp", 4)
                    .withCardInHand(1, name)
                    .withCardInGraveyard(1, buried)
                    .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)
                val player = game.player1Id
                val card = game.state.getZone(player, Zone.HAND).first {
                    game.state.getEntity(it)?.get<CardComponent>()?.name == name
                }
                return policy.verdictFor(game.state, player, name, cast = CastSpell(player, card))
            }
            verdict("Swamp") shouldBe TimingVerdict.NoWindow
            verdict("Craw Wurm") shouldNotBe TimingVerdict.NoWindow
            tags(name) shouldNotContain IntentTag.REMOVAL
            AiReadingAudit.audit(cardRegistry.requireCard(name)).shouldBeEmpty()
        }
    }
}
