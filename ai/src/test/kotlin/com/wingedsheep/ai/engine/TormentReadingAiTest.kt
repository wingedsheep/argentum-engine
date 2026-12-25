package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.HoldPolicy
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.engine.knowledge.TimingVerdict
import com.wingedsheep.ai.puzzles.advanceToDeclaration
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.ai.puzzles.advanceToStackResponse
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.core.DeclareBlockers
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/** Effect shapes first met on Torment cards, and the decisions reading them changes. */
class TormentReadingAiTest : ScenarioTestBase() {

    private val policy by lazy {
        HoldPolicy(
            IntentCatalog.of(cardRegistry), holdExpiringGrantsForCombat = true, refuseUnspendableGrants = true,
            lifelinkWaitsForBlocks = true,
        )
    }

    private fun TestGame.choice(seat: Int = 1): GameAction =
        AIPlayer.create(cardRegistry, if (seat == 1) player1Id else player2Id, AiProfile.LIVE).chooseAction(state)

    private fun TestGame.verdict(source: String, target: String? = null): TimingVerdict = policy.verdictFor(
        state, player1Id, source,
        activation = ActivateAbility(
            player1Id, findPermanent(source)!!,
            cardRegistry.requireCard(source).script.activatedAbilities.first { !it.isManaAbility }.id,
            targets = listOfNotNull(target?.let { ChosenTarget.Permanent(findPermanent(it)!!) }),
        ),
    )

    private fun TestGame.attack(seat: Int, attacker: String) = advanceToDeclaration(seat, Step.DECLARE_ATTACKERS)
        .also { it.declareAttackers(mapOf(attacker to 3 - seat)).error shouldBe null }

    private fun TestGame.block(seat: Int, blocker: String?, attacker: String) =
        advanceToDeclaration(seat, Step.DECLARE_BLOCKERS).also { game ->
            game.declareBlockers(blocker?.let { mapOf(it to listOf(attacker)) } ?: emptyMap()).error shouldBe null
        }

    init {
        test("every Torment shape reads fully") {
            for (name in listOf(
                "Carrion Rats", "Carrion Wurm", "Cephalid Illusionist", "Coral Net", "Crazed Firecat",
                "Equal Treatment", "Floating Shield", "Gurzigost",
            )) withClue(name) { AiReadingAudit.read(cardRegistry.requireCard(name)).readFully shouldBe true }
        }

        test("a drawback any player may impose reads the same bare or wrapped in a one-step pipeline") {
            val grant = Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, EffectTarget.Self)
            val shapes: Map<String, Effect> = mapOf("bare" to grant, "wrapped" to Effects.Pipeline { run(grant) })
            for ((shape, then) in shapes) withClue(shape) {
                val beast = card("Test $shape Drawback") {
                    manaCost = "{3}{B}"
                    typeLine = "Creature — Beast"
                    power = 4
                    toughness = 4
                    triggeredAbility {
                        trigger = Triggers.self.attacks()
                        effect = Effects.ForEachPlayer(
                            Player.ActivePlayerFirst,
                            Effects.May(Effects.IfYouDo(action = Effects.LoseLife(1, EffectTarget.Controller), then = then)),
                        )
                    }
                }
                AiReadingAudit.read(beast).readFully shouldBe true
            }
        }

        test("Carrion Wurm's controller does not pay to stop its own Wurm, and an opponent does") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Carrion Wurm")
                .withCardOnBattlefield(2, "Hill Giant")
                .apply { repeat(4) { withCardInGraveyard(1, "Forest"); withCardInGraveyard(2, "Forest") } }
                .build().attack(1, "Carrion Wurm")
            fun answer(): YesNoResponse {
                var passes = 0
                while (game.state.pendingDecision == null && passes++ < 10) {
                    game.execute(PassPriority(game.state.priorityPlayerId!!))
                }
                val decision = game.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
                return AIPlayer.create(cardRegistry, decision.playerId, AiProfile.LIVE)
                    .respondToDecision(game.state, decision).shouldBeInstanceOf<YesNoResponse>()
            }
            val ours = answer()
            withClue("the Wurm's controller") { ours.choice shouldBe false }
            game.submitDecision(ours)
            game.state.pendingDecision!!.playerId shouldBe game.player2Id
            withClue("the player being attacked") { answer().choice shouldBe true }
        }

        test("Coral Net curses its host, so it is not cast on our only creature") {
            TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard("Coral Net")) shouldBe listOf(TargetPolarity.HARMFUL)
            fun board(owner: Int) = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardInHand(1, "Coral Net")
                .withCardOnBattlefield(owner, "Grizzly Bears")
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)
            board(owner = 1).choice().shouldBeInstanceOf<PassPriority>()
            board(owner = 2).choice().shouldBeInstanceOf<CastSpell>()
        }

        test("Transcendence at 3 life: no creature is thrown away to stay above 0") {
            val game = scenario().withPlayers().withActivePlayer(2).withLifeTotal(1, 3)
                .withCardOnBattlefield(1, "Transcendence")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Craw Wurm")
                .build().attack(2, "Craw Wurm")
                .advanceToDeclaration(1, Step.DECLARE_BLOCKERS)
            game.choice().shouldBeInstanceOf<DeclareBlockers>().blockers shouldBe emptyMap()
        }

        test("Transcendence at 17 life: the block that keeps us under 20 is still made") {
            val game = scenario().withPlayers().withActivePlayer(2).withLifeTotal(1, 17)
                .withCardOnBattlefield(1, "Transcendence")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Craw Wurm")
                .build().attack(2, "Craw Wurm")
                .advanceToDeclaration(1, Step.DECLARE_BLOCKERS)
            game.choice().shouldBeInstanceOf<DeclareBlockers>().blockers.size shouldBe 1
        }

        test("Transcendence at 17 life: either of two hits reaches 20, so both are blocked") {
            val game = scenario().withPlayers().withActivePlayer(2).withLifeTotal(1, 17)
                .withCardOnBattlefield(1, "Transcendence")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Raging Goblin")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Centaur Courser")
                .build().advanceToDeclaration(2, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 1, "Centaur Courser" to 1)).error shouldBe null
            game.advanceToDeclaration(1, Step.DECLARE_BLOCKERS)
            game.choice().shouldBeInstanceOf<DeclareBlockers>().blockers.values.flatten().toSet().size shouldBe 2
        }

        test("Phyrexian Unlife at 0 life: two chumps are made against lethal poison") {
            for (name in listOf("Unlife Brute", "Unlife Ogre")) {
                cardRegistry.register(card(name) { manaCost = "{4}{R}"; typeLine = "Creature — Ogre"; power = 5; toughness = 5 })
            }
            val game = scenario().withPlayers().withActivePlayer(2).withLifeTotal(1, 0)
                .withCardOnBattlefield(1, "Phyrexian Unlife")
                .withCardOnBattlefield(1, "Raging Goblin")
                .withCardOnBattlefield(1, "Mons's Goblin Raiders")
                .withCardOnBattlefield(2, "Unlife Brute")
                .withCardOnBattlefield(2, "Unlife Ogre")
                .build()
            game.state = game.state.updateEntity(game.player1Id) {
                it.with(CountersComponent().withAdded(CounterType.POISON, 5))
            }
            game.advanceToDeclaration(2, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Unlife Brute" to 1, "Unlife Ogre" to 1)).error shouldBe null
            game.advanceToDeclaration(1, Step.DECLARE_BLOCKERS)
            game.choice().shouldBeInstanceOf<DeclareBlockers>().blockers.values.flatten().toSet().size shouldBe 2
        }

        for ((shield, setup) in listOf<Pair<String, TestGame.() -> Unit>>(
            "Phyrexian Unlife" to { state = state.updateEntity(player2Id) { it.with(CountersComponent().withAdded(CounterType.POISON, 5)) } },
            "Transcendence" to {},
            "Lich" to {},
            "Marina Vendrell's Grimoire" to {},
        )) {
            // What the AI expects a defender to do, with no simulation: [hits] 5-power attackers at [life].
            fun forecast(life: Int, hits: Int = 2, forests: Int = 0, given: TestGame.() -> Unit = setup): Int {
                for (name in listOf("Unlife Brute", "Unlife Ogre")) {
                    cardRegistry.register(card(name) { manaCost = "{4}{R}"; typeLine = "Creature — Ogre"; power = 5; toughness = 5 })
                }
                val attackers = listOf("Unlife Brute", "Unlife Ogre").take(hits)
                val game = scenario().withPlayers().withActivePlayer(1).withLifeTotal(2, life)
                    .withCardOnBattlefield(2, shield)
                    .withCardOnBattlefield(2, "Raging Goblin")
                    .withCardOnBattlefield(2, "Mons's Goblin Raiders")
                    .withLandsOnBattlefield(2, "Forest", forests)
                    .apply { attackers.forEach { withCardOnBattlefield(1, it) } }
                    .build().apply(given)
                game.advanceToDeclaration(1, Step.DECLARE_ATTACKERS)
                game.declareAttackers(attackers.associateWith { 2 }).error shouldBe null
                game.advanceToDeclaration(2, Step.DECLARE_BLOCKERS)
                val simulator = GameSimulator(cardRegistry)
                val offer = simulator.getLegalActions(game.state, game.player2Id).single { it.actionType == "DeclareBlockers" }
                val blocks = CombatAdvisor(simulator, AIPlayer.defaultEvaluator(), cardRegistry)
                    .chooseBlockers(game.state, offer, game.player2Id, useSimulation = false) as DeclareBlockers
                return blocks.blockers.values.flatten().toSet().size
            }

            test("an opponent with $shield is expected to chump only damage that would still kill it") {
                when (shield) {
                    "Phyrexian Unlife" -> {
                        forecast(life = 0) shouldBe 2
                        withClue("no poison yet, so one hit is survived") { forecast(life = 0, hits = 1) { } shouldBe 0 }
                        withClue("life left, so nothing is poison yet") { forecast(life = 3) shouldBe 0 }
                    }
                    // Each point lost comes back twice, and 20 life loses.
                    "Transcendence" -> {
                        forecast(life = 15) shouldBe 2
                        forecast(life = 3) shouldBe 0
                    }
                    // Lich and the two goblins are the only permanents to sacrifice.
                    "Lich" -> {
                        forecast(life = 0) shouldBe 2
                        // Five for five damage, Lich among them, and losing Lich loses the game.
                        withClue("Lich is one of the five") { forecast(life = 0, hits = 1, forests = 2) shouldBe 1 }
                        withClue("Lich is spared") { forecast(life = 0, hits = 1, forests = 3) shouldBe 0 }
                    }
                    // No hand to discard.
                    else -> forecast(life = 3) shouldBe 2
                }
            }
        }

        test("an opponent's Transcendence at 3 life: 0 isn't a kill, so nothing swings into a bad block") {
            fun swings(shield: Boolean) = scenario().withPlayers().withLifeTotal(2, 3)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Balduvian Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Craw Wurm")
                .let { if (shield) it.withCardOnBattlefield(2, "Transcendence") else it }
                .build().advanceToDeclaration(1, Step.DECLARE_ATTACKERS)
                .choice().let { (it as? DeclareAttackers)?.attackers.orEmpty().size }
            swings(shield = false) shouldBe 3
            swings(shield = true) shouldBe 0
        }

        test("Floating Shield waits for a threat, then saves the creature that is targeted") {
            val card = cardRegistry.requireCard("Floating Shield")
            TargetPolarityAnalyzer.forAbility(card, card.script.activatedAbilities.single()) shouldBe listOf(TargetPolarity.BENEFICIAL)
            val game = scenario().withPlayers().withActivePlayer(2)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Serra Angel")
                .withCardAttachedTo(1, "Floating Shield", "Grizzly Bears")
                .withLandsOnBattlefield(2, "Mountain", 4)
                .withCardInHand(2, "Flame Lash")
                .build()
            val shield = game.findPermanent("Floating Shield")!!
            game.state = game.state.updateEntity(shield) {
                it.with(CastChoicesComponent(chosen = mapOf(ChoiceSlot.COLOR to ChoiceValue.ColorChoice(Color.RED))))
            }
            game.advanceToPriority(2, Step.PRECOMBAT_MAIN)
            game.verdict("Floating Shield", "Serra Angel") shouldBe TimingVerdict.NoWindow
            val angel = game.findPermanent("Serra Angel")!!
            game.castSpell(2, "Flame Lash", angel).error shouldBe null
            game.advanceToStackResponse(1)
            game.verdict("Floating Shield", "Serra Angel") shouldBe TimingVerdict.Neutral
            game.choice().shouldBeInstanceOf<ActivateAbility>().targets shouldBe listOf(ChosenTarget.Permanent(angel))
        }

        test("Gurzigost's damage through blockers waits until it is blocked") {
            fun board() = scenario().withPlayers().withLifeTotal(2, 6)
                .withCardOnBattlefield(1, "Gurzigost")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInHand(1, "Craw Wurm")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            board().advanceToPriority(1, Step.PRECOMBAT_MAIN).verdict("Gurzigost") shouldBe TimingVerdict.NoWindow
            board().attack(1, "Gurzigost").advanceToPriority(1, Step.DECLARE_ATTACKERS)
                .verdict("Gurzigost") shouldBe TimingVerdict.NoWindow
            board().attack(1, "Gurzigost").block(2, null, "Gurzigost").advanceToPriority(1, Step.DECLARE_BLOCKERS)
                .verdict("Gurzigost") shouldBe TimingVerdict.NoWindow
            val blocked = board().attack(1, "Gurzigost").block(2, "Grizzly Bears", "Gurzigost")
                .advanceToPriority(1, Step.DECLARE_BLOCKERS)
            blocked.verdict("Gurzigost") shouldBe TimingVerdict.Neutral
            blocked.choice().shouldBeInstanceOf<ActivateAbility>()
        }

        test("Cephalid Illusionist takes a creature out of combat only once blocks are in") {
            fun board() = scenario().withPlayers()
                .withCardOnBattlefield(1, "Cephalid Illusionist")
                .withCardOnBattlefield(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardOnBattlefield(2, "Craw Wurm")
                .build()
            fun TestGame.hold() = verdict("Cephalid Illusionist", "Hill Giant")
            board().advanceToPriority(1, Step.PRECOMBAT_MAIN).hold() shouldBe TimingVerdict.NoWindow
            board().attack(1, "Hill Giant").advanceToPriority(1, Step.DECLARE_ATTACKERS).hold() shouldBe TimingVerdict.NoWindow
            val blocked = board().attack(1, "Hill Giant").block(2, "Craw Wurm", "Hill Giant")
                .advanceToPriority(1, Step.DECLARE_BLOCKERS)
            blocked.hold() shouldBe TimingVerdict.Neutral
            blocked.choice().shouldBeInstanceOf<ActivateAbility>()
            board().advanceToPriority(1, Step.POSTCOMBAT_MAIN).hold() shouldBe TimingVerdict.NoWindow
        }

        test("drawbacks cost a rating instead of adding to it") {
            fun terms(name: String) = LimitedCardRater.explain(cardRegistry.requireCard(name)).heuristic
            for (name in listOf("Gurzigost", "Anurid Scavenger")) withClue(name) {
                terms(name).single { it.part == "Upkeep cost" }.value shouldBeLessThan 0.0
            }
            for (name in listOf("Carrion Wurm", "Carrion Rats")) withClue(name) {
                terms(name).first { it.part == "Triggered ability 1" }.value shouldBeLessThan 0.0
            }
        }
    }
}
