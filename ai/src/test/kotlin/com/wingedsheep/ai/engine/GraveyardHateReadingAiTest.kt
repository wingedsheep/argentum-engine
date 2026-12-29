package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntent
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Taking cards out of a graveyard — "exile target card from a graveyard" (Scavenging Ooze,
 * Carrion Locust, Mourner's Shield's imprint), "exile target player's graveyard" (Tormod's Crypt,
 * Bojuka Bog), "put target card from a graveyard on the bottom of its owner's library"
 * (Junktroller) — reads as [IntentTag.GRAVEYARD_HATE].
 *
 * Before, the single-card exile read as exile *removal*: Scavenging Ooze was priced as a creature
 * with repeatable removal and Mourner's Shield as a 4-point removal engine; the graveyard-exile
 * pipeline and the tuck read as nothing at all, and Junktroller tucked its own controller's
 * cheapest card rather than the opponent's best.
 */
class GraveyardHateReadingAiTest : ScenarioTestBase() {

    private fun intent(name: String) = CardIntentAnalyzer.analyze(cardRegistry.getCard(name)!!)
    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    init {
        test("exiling or tucking a card from any graveyard reads as graveyard hate, not removal") {
            listOf(
                "Scavenging Ooze", "Carrion Locust", "Ashnod's Harvester", "Mourner's Shield",
                "Tormod's Crypt", "Bojuka Bog", "Junktroller",
            ).forEach { name ->
                withClue(name) {
                    val tags = intent(name).tags
                    tags shouldContain IntentTag.GRAVEYARD_HATE
                    tags shouldNotContain IntentTag.REMOVAL
                    tags shouldNotContain IntentTag.EXILE_REMOVAL
                }
            }
        }

        test("a dying creature's card exiled by a trigger to be copied later is recursion, not removal") {
            // Mimic Vat: "whenever a nontoken creature dies, you may exile that card" names the
            // card through the trigger (fromZone = GRAVEYARD), with no target slot — it took no
            // permanent off the board; the Vat's tokens of it are the card used again.
            val tags = intent("Mimic Vat").tags
            tags shouldContain IntentTag.RECURSION
            tags shouldNotContain IntentTag.REMOVAL
            tags shouldNotContain IntentTag.EXILE_REMOVAL
        }

        test("a graveyard card exiled to be copied or cast is recursion, not hate") {
            listOf("The Scarab God", "Dimir Doppelganger", "Daring Waverider").forEach { name ->
                withClue(name) {
                    val tags = intent(name).tags
                    tags shouldContain IntentTag.RECURSION
                    tags shouldNotContain IntentTag.GRAVEYARD_HATE
                }
            }
            withClue("The Scarab God copies the best creature card in any graveyard") {
                val ability = cardRegistry.getCard("The Scarab God")!!.script.activatedAbilities
                    .first { it.targetRequirements.isNotEmpty() }
                intents.effectTargetPolarities(ability.effect, ability.targetRequirements) shouldBe listOf(TargetPolarity.BENEFICIAL)
            }
        }

        test("our own graveyard put back on our library stays recursion") {
            val tags = intent("Mortuary Mire").tags
            tags shouldContain IntentTag.RECURSION
            tags shouldNotContain IntentTag.GRAVEYARD_HATE
        }

        test("a graveyard exiled is aimed at the opponent") {
            withClue("Tormod's Crypt: exile target player's graveyard") {
                val ability = cardRegistry.getCard("Tormod's Crypt")!!.script.activatedAbilities.single()
                intents.effectTargetPolarities(ability.effect, ability.targetRequirements) shouldBe listOf(TargetPolarity.HARMFUL)
            }
        }

        test("each player's graveyard shuffled into their library is graveyard hate; one's own is a refill") {
            val survive = cardRegistry.getCard("Struggle // Survive")!!.cardFaces.first { it.name == "Survive" }
            CardIntentAnalyzer.analyzeEffect(survive.script.spellEffect!!, survive.script.targetRequirements).tags shouldContain
                IntentTag.GRAVEYARD_HATE
            withClue("Feldon's Cane shuffles only its controller's graveyard back: a refill, not hate") {
                intent("Feldon's Cane").tags shouldNotContain IntentTag.GRAVEYARD_HATE
            }
        }

        test("a target player's graveyard shuffled into their library is a refill aimed at ourselves") {
            listOf("Learn from the Past", "Clear the Mind").forEach { name ->
                withClue(name) {
                    val card = cardRegistry.getCard(name)!!
                    intents.effectTargetPolarities(card.script.spellEffect!!, card.script.targetRequirements) shouldBe
                        listOf(TargetPolarity.BENEFICIAL)
                    AiReadingAudit.read(card).readFully shouldBe true
                }
            }
        }

        test("a target player's whole graveyard shuffled into their library reads as hate and recursion") {
            // Quest for Ancient Secrets has no draw beside the shuffle: before, the pipeline read
            // as nothing at all. Named on an opponent it empties their graveyard; on us, a refill.
            listOf("Quest for Ancient Secrets", "Cranial Archive").forEach { name ->
                withClue(name) {
                    val card = cardRegistry.getCard(name)!!
                    val tags = intent(name).tags
                    tags shouldContain IntentTag.GRAVEYARD_HATE
                    tags shouldContain IntentTag.RECURSION
                    tags shouldNotContain IntentTag.REMOVAL
                    val ability = card.script.activatedAbilities.single { it.targetRequirements.isNotEmpty() }
                    intents.effectTargetPolarities(ability.effect, ability.targetRequirements) shouldBe
                        listOf(TargetPolarity.BENEFICIAL)
                    AiReadingAudit.read(card).readFully shouldBe true
                }
            }
        }

        test("target cards shuffled from target player's graveyard into their library read either way") {
            val journey = cardRegistry.getCard("Memory's Journey")!!
            val effect = journey.script.spellEffect!!
            val reqs = journey.script.targetRequirements
            withClue("our graveyard recycled or theirs emptied: the player and the cards are one choice") {
                intents.effectTargetPolarities(effect, reqs) shouldBe listOf(TargetPolarity.FLEXIBLE, TargetPolarity.FLEXIBLE)
            }
            val tags = CardIntentAnalyzer.analyzeEffect(effect, reqs).tags
            tags shouldContain IntentTag.GRAVEYARD_HATE
            tags shouldContain IntentTag.RECURSION
            tags shouldNotContain IntentTag.REMOVAL
            listOf("Memory's Journey", "Loaming Shaman").forEach { name ->
                withClue(name) { AiReadingAudit.read(cardRegistry.getCard(name)!!).readFully shouldBe true }
            }
        }

        test("cards chosen from target player's graveyard as the spell resolves read either way too") {
            val rite = cardRegistry.getCard("Rite of Renewal")!!
            intents.effectTargetPolarities(rite.script.spellEffect!!, rite.script.targetRequirements) shouldBe
                listOf(TargetPolarity.BENEFICIAL, TargetPolarity.FLEXIBLE)
            AiReadingAudit.read(rite).readFully shouldBe true
        }

        test("Learn from the Past shuffles our own milled graveyard back, not the opponent's") {
            val game = scenario()
                .withPlayers()
                .withActivePlayer(1)
                .withCardInHand(1, "Learn from the Past")
                .withLandsOnBattlefield(1, "Island", 4)
                .withCardInGraveyard(1, "Serra Angel")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(2, "Raging Goblin")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .build()
                .advanceToPriority(1, Step.PRECOMBAT_MAIN)
            val spell = game.state.getHand(game.player1Id).single()
            val cast = GameSimulator(cardRegistry).getLegalActions(game.state, game.player1Id)
                .first { (it.action as? CastSpell)?.cardId == spell }

            val filled = TargetSelection.fillHeuristically(
                game.state, cast, game.player1Id, fillPartialRequirements = true,
                intents = intents, polarityFromEffect = true,
            ) as CastSpell

            (filled.targets.single() as ChosenTarget.Player).playerId shouldBe game.player1Id
        }

        test("our own graveyard's creature cards exiled to become token copies are recursion, aimed at our best") {
            val hour = cardRegistry.getCard("Hour of Eternity")!!
            intent("Hour of Eternity").tags shouldContain IntentTag.RECURSION
            intent("Hour of Eternity").tags shouldNotContain IntentTag.GRAVEYARD_HATE
            intents.effectTargetPolarities(hour.script.spellEffect!!, hour.script.targetRequirements) shouldBe
                listOf(TargetPolarity.BENEFICIAL)
        }

        test("graveyard hate is priced well below removal") {
            withClue("Mourner's Shield no longer prices as a repeatable removal engine") {
                intent("Mourner's Shield").staticPriorValue shouldBeLessThan 4.0
            }
            withClue("Tormod's Crypt is a one-shot answer waiting on the board, above an unreadable permanent") {
                intent("Tormod's Crypt").staticPriorValue shouldBeGreaterThan CardIntent.UNKNOWN.staticPriorValue
            }
            val ooze = intent("Scavenging Ooze").staticPriorValue - CardIntent.UNKNOWN.staticPriorValue
            withClue("Scavenging Ooze keeps a term for its repeatable hate, below repeatable removal's 1.5") {
                ooze shouldBeGreaterThan 0.0
                ooze shouldBeLessThan 1.5
            }
        }

        test("damage from an exiled graveyard card to the source earns only the graveyard hate bonus") {
            val card = cardRegistry.requireCard("Selfless Exorcist")
            val ability = card.script.activatedAbilities.single()
            AiReadingAudit.read(card).readFully shouldBe true
            intents.effectTargetPolarities(ability.effect, ability.targetRequirements) shouldBe listOf(TargetPolarity.HARMFUL)
            CardIntentAnalyzer.analyzeEffect(ability.effect, ability.targetRequirements).tags shouldBe setOf(IntentTag.GRAVEYARD_HATE)
            val term = LimitedCardRater.explain(card).heuristic.single { it.part == "Activated ability 1" }
            term.value shouldBeGreaterThan 0.0
            term.value shouldBeLessThan 0.2
        }

        test("at their end step the AI exiles the card giving their creatures flying and survives the hit") {
            val game = scenario().withPlayers().withActivePlayer(2)
                .withCardOnBattlefield(1, "Selfless Exorcist")
                .withCardOnBattlefield(2, "Island")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInGraveyard(1, "Raging Goblin")
                .withCardInGraveyard(2, "Serra Angel")
                .withCardInGraveyard(2, "Wonder")
                .build().advanceToPriority(1, Step.END)
            val source = game.findPermanent("Selfless Exorcist")!!
            val wonder = game.findCardsInGraveyard(2, "Wonder").single()
            val action = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE)
                .chooseAction(game.state).shouldBeInstanceOf<ActivateAbility>()
            action.sourceId shouldBe source
            action.targets.single().toEntityId() shouldBe wonder
            game.execute(action).error shouldBe null
            game.resolveStack()
            game.findPermanent("Selfless Exorcist") shouldBe source
            game.state.getZone(game.player2Id, Zone.EXILE) shouldContain wonder
        }

        test("Junktroller tucks the opponent's best graveyard card, not our cheapest") {
            val game = scenario()
                .withPlayers()
                .withActivePlayer(1)
                .withCardOnBattlefield(1, "Junktroller")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(2, "Raging Goblin")
                .withCardInGraveyard(2, "Serra Angel")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .build()
                .advanceToPriority(1, Step.PRECOMBAT_MAIN)
            val junktroller = game.findPermanent("Junktroller")!!
            val activate = GameSimulator(cardRegistry).getLegalActions(game.state, game.player1Id)
                .first { (it.action as? ActivateAbility)?.sourceId == junktroller }

            val filled = TargetSelection.fillHeuristically(
                game.state, activate, game.player1Id, fillPartialRequirements = true,
                intents = intents, polarityFromEffect = true,
            ) as ActivateAbility

            val target = filled.targets.single().toEntityId()
            withClue("the tuck is graveyard hate: the opponent's Serra Angel, not their Raging Goblin or our Grizzly Bears") {
                game.state.getEntity(target)?.get<CardComponent>()?.name shouldBe "Serra Angel"
                game.state.getZone(game.player2Id, Zone.GRAVEYARD) shouldContain target
            }
        }
    }
}
