package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.CreatureTypeSynergy
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.core.DeclareBlockers
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "This creature can block Dragons as though it had reach" (Dragon Hunter): the AI reads the
 * permission as more blocks open to the creature, not as an ask for Dragons, and its combat math
 * lets the creature block a flying Dragon — so facing lethal from one, it walls it.
 *
 * "Can block creatures with shadow as though they didn't have shadow" (Aetherflame Wall): the same
 * reading, and its combat math lets the Wall block a shadow creature through the engine's helper —
 * while a shadow creature still can't block one without shadow (CR 702.28b).
 *
 * "Can block creatures with landwalk abilities as though they didn't have those abilities" (Street
 * Savvy): the enchanted creature can block a landwalker, a snow landwalker (Zombie Musher) included,
 * and no other creature can.
 */
class BlockAsThoughAiTest : ScenarioTestBase() {

    init {
        test("Aetherflame Wall reads as extra blocking and asks for no tribe") {
            val wall = cardRegistry.requireCard("Aetherflame Wall")
            CardIntentAnalyzer.analyze(wall).tags shouldContain IntentTag.EXTRA_BLOCKING
            CreatureTypeSynergy.rewarded(wall) shouldBe emptySet()
        }

        test("the shadow-block permission is a term in Aetherflame Wall's pick heuristic") {
            val terms = LimitedCardRater.explain(cardRegistry.requireCard("Aetherflame Wall")).heuristic
            terms.map { it.part } shouldContain "Static ability 1"
        }

        test("combat math lets Aetherflame Wall block a shadow creature, and keeps shadow two-sided") {
            val game = scenario()
                .withPlayers("Attacker", "AI")
                .withCardOnBattlefield(1, "Dauthi Slayer")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Aetherflame Wall")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Dauthi Horror")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val projected = game.state.projectedState
            val slayer = game.findPermanent("Dauthi Slayer")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            CombatMath.canBeBlockedBy(game.state, projected, slayer, game.findPermanent("Aetherflame Wall")!!, cardRegistry) shouldBe true
            CombatMath.canBeBlockedBy(game.state, projected, slayer, game.findPermanent("Hill Giant")!!, cardRegistry) shouldBe false
            withClue("a shadow creature can't block a creature without shadow") {
                CombatMath.canBeBlockedBy(game.state, projected, bears, game.findPermanent("Dauthi Horror")!!, cardRegistry) shouldBe false
            }
        }

        test("combat math lets only the creature with Street Savvy block a landwalker") {
            val game = scenario()
                .withPlayers("Attacker", "AI")
                .withCardOnBattlefield(1, "Bog Wraith")
                .withCardOnBattlefield(1, "Zombie Musher")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardAttachedTo(2, "Street Savvy", "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Snow-Covered Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val projected = game.state.projectedState
            val giant = game.findPermanent("Hill Giant")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            for (walker in listOf("Bog Wraith", "Zombie Musher")) {
                withClue(walker) {
                    val attacker = game.findPermanent(walker)!!
                    CombatMath.canBeBlockedBy(game.state, projected, attacker, giant, cardRegistry) shouldBe true
                    CombatMath.canBeBlockedBy(game.state, projected, attacker, bears, cardRegistry) shouldBe false
                }
            }
        }

        test("Dragon Hunter reads as extra blocking and asks for no tribe") {
            val hunter = cardRegistry.requireCard("Dragon Hunter")
            CardIntentAnalyzer.analyze(hunter).tags shouldContain IntentTag.EXTRA_BLOCKING
            CreatureTypeSynergy.rewarded(hunter) shouldBe emptySet()
        }

        test("combat math lets it block a flying Dragon but not another flyer") {
            val game = scenario()
                .withPlayers("Attacker", "AI")
                .withCardOnBattlefield(1, "Shivan Dragon")
                .withCardOnBattlefield(1, "Wind Drake")
                .withCardOnBattlefield(2, "Dragon Hunter")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val hunter = game.findPermanent("Dragon Hunter")!!
            val projected = game.state.projectedState
            CombatMath.canBeBlockedBy(game.state, projected, game.findPermanent("Shivan Dragon")!!, hunter, cardRegistry) shouldBe true
            CombatMath.canBeBlockedBy(game.state, projected, game.findPermanent("Wind Drake")!!, hunter, cardRegistry) shouldBe false
        }

        test("the attack-side estimate sees Dragon Hunter wall the Dragon, not the other flyer") {
            val game = scenario()
                .withPlayers("Attacker", "AI")
                .withCardOnBattlefield(1, "Shivan Dragon")
                .withCardOnBattlefield(1, "Wind Drake")
                .withCardOnBattlefield(2, "Dragon Hunter")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val projected = game.state.projectedState
            val hunter = listOf(game.findPermanent("Dragon Hunter")!!)
            val dragon = game.findPermanent("Shivan Dragon")!!
            val drake = game.findPermanent("Wind Drake")!!
            CombatMath.isEvasive(game.state, projected, dragon, hunter, cardRegistry) shouldBe false
            CombatMath.isEvasive(game.state, projected, drake, hunter, cardRegistry) shouldBe true
            withClue("the Hunter blocks the 5/5 Dragon, so only the Drake's 2 gets through") {
                CombatMath.calculateDamageThroughOptimalBlocking(
                    game.state, projected, listOf(dragon, drake), hunter, cardRegistry = cardRegistry
                ) shouldBe 2
            }
        }

        test("facing lethal from a flying Dragon, the defending AI blocks it with Dragon Hunter") {
            val game = scenario()
                .withPlayers("Attacker", "AI")
                .withCardOnBattlefield(1, "Shivan Dragon")
                .withCardOnBattlefield(2, "Dragon Hunter")
                .withLifeTotal(2, 4)
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Plains")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Shivan Dragon" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)

            val hunter = game.findPermanent("Dragon Hunter")!!
            val dragon = game.findPermanent("Shivan Dragon")!!
            val action = AIPlayer.create(cardRegistry, game.player2Id, AiProfile.LIVE).chooseAction(game.state)
            val blocks = action.shouldBeInstanceOf<DeclareBlockers>().blockers
            withClue("blocks: $blocks") { blocks[hunter] shouldBe listOf(dragon) }
            game.execute(action).error shouldBe null
        }
    }
}
