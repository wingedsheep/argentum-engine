package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.evaluation.BoardPresence
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.puzzles.advanceToDeclaration
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.PlayerTriggerSubject
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "At the beginning of combat on each opponent's turn, they may pay {2}. If they don't, creatures they
 * control can't attack Jaces you control this turn" (Jace, Multiverse Architect). The AI prices its own
 * planeswalkers by what the next attack leaves of them ([PlaneswalkerThreat.valueFacingNextAttack]);
 * that attack used to be counted as certain, so a taxed Jace facing a big enough creature was worth
 * nothing even to an opponent with no mana to pay.
 */
class TaxedWalkerAttackAiTest : ScenarioTestBase() {

    private val architect = "Jace, Multiverse Architect"
    private val garruk = "Garruk, Veiled Butcher"

    /**
     * The AI (seat 1) with [walkers] at [loyalty], [ours] and three lands; the opponent has [theirs],
     * [theirHand] and [lands] Forests.
     */
    private fun board(
        lands: Int,
        walkers: List<String>,
        ours: List<String> = emptyList(),
        theirs: List<String> = listOf("Craw Wurm"),
        hand: List<String> = emptyList(),
        theirHand: List<String> = emptyList(),
        loyalty: Int = 3,
    ): TestGame {
        val game = scenario().withPlayers()
            .apply { (walkers + ours).forEach { withCardOnBattlefield(1, it) } }
            .withLandsOnBattlefield(1, "Island", 2)
            .withLandsOnBattlefield(1, "Forest", 1)
            .apply { hand.forEach { withCardInHand(1, it) } }
            .apply { theirs.forEach { withCardOnBattlefield(2, it) } }
            .apply { theirHand.forEach { withCardInHand(2, it) } }
            .withLandsOnBattlefield(2, "Forest", lands)
            .apply { repeat(8) { withCardInLibrary(1, if (it % 2 == 0) "Island" else "Hill Giant") } }
            .apply { repeat(8) { withCardInLibrary(2, "Forest") } }
            .build()
        walkers.forEach { name ->
            game.state = game.state.updateEntity(game.findPermanent(name)!!) { c ->
                c.with((c.get<CountersComponent>() ?: CountersComponent()).withCounters(CounterType.LOYALTY, loyalty))
            }
        }
        return game.advanceToPriority(1, Step.PRECOMBAT_MAIN)
    }

    private fun TestGame.valueOf(name: String): Double {
        val id = findPermanent(name)!!
        return BoardPresence.permanentValue(
            state, state.projectedState, id, state.getEntity(id)!!.get<CardComponent>()!!,
            IntentCatalog.of(cardRegistry),
            // The planeswalker switches [AIPlayer] adds from the live profile's own flags.
            AiProfile.LIVE.creatureValuation.copy(
                walkersFaceTheNextAttack = AiProfile.LIVE.defendPlaneswalkers,
                walkersAsEngines = AiProfile.LIVE.walkersPricedAsEngines,
            ),
        )
    }

    private fun TestGame.taxOn(name: String): Int = PlaneswalkerThreat.attackTax(
        state, state.projectedState, findPermanent(name)!!, player1Id, IntentCatalog.of(cardRegistry),
    )

    private fun TestGame.change(name: String, transform: (ComponentContainer) -> ComponentContainer): TestGame = apply {
        state = state.updateEntity(findPermanent(name)!!, transform)
    }

    /** "At the beginning of combat on [whose] turn, they may pay {2}. If they don't, they can't attack you." */
    private fun toll(name: String, planeswalkersToo: Boolean, whose: PlayerTriggerSubject = Triggers.anOpponent) = card(name) {
        manaCost = "{2}{W}"
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = whose.beginningOf(Step.BEGIN_COMBAT)
            effect = Effects.MayPay(
                cost = Effects.PayDynamicMana(DynamicAmounts.fixed(2), Player.ActivePlayer),
                decisionMaker = EffectTarget.PlayerRef(Player.ActivePlayer),
                then = Effects.Nothing,
                otherwise = Effects.GrantStaticAbility(
                    CantAttackYou(
                        GroupFilter(GameObjectFilter.Creature.controlledByActivePlayer()),
                        coversPlaneswalkers = planeswalkersToo,
                    ),
                    EffectTarget.Controller,
                ),
            )
        }
    }

    private fun TestGame.doomed(name: String): Boolean =
        PlaneswalkerThreat.doomed(state, state.projectedState, findPermanent(name)!!, IntentCatalog.of(cardRegistry))

    init {
        cardRegistry.register(
            listOf(
                toll("Player Toll", planeswalkersToo = false),
                toll("Full Toll", planeswalkersToo = true),
                toll("Own Turn Toll", planeswalkersToo = true, whose = Triggers.you),
            )
        )

        test("the more of their turn the tax eats, the more a threatened Jace is worth") {
            val (broke, stretched, rich) = listOf(1, 4, 10).map { board(it, listOf(architect)) }
            broke.valueOf(architect) shouldBeGreaterThan stretched.valueOf(architect)
            stretched.valueOf(architect) shouldBeGreaterThan rich.valueOf(architect)
            rich.valueOf(architect) shouldBeGreaterThan 0.0

            broke.doomed(architect) shouldBe false
            rich.doomed(architect) shouldBe true
        }

        test("the tax covers Jaces, not every planeswalker beside one") {
            val game = board(1, listOf(architect, garruk))
            game.valueOf(garruk) shouldBe 0.0
            game.doomed(garruk) shouldBe true
        }

        test("an opponent who can just afford the tax may well pay it") {
            val broke = board(1, listOf(architect))
            val exact = board(2, listOf(architect))
            broke.valueOf(architect) shouldBeGreaterThan exact.valueOf(architect)
            withClue("nothing else to spend it on") { exact.doomed(architect) shouldBe true }
        }

        test("an opponent with cards to cast is likelier to let the attack go") {
            // Four mana next turn either way: the card in hand could be the fourth land.
            val withHand = board(3, listOf(architect), theirHand = listOf("Hill Giant"))
            val emptyHanded = board(4, listOf(architect))
            withHand.valueOf(architect) shouldBeGreaterThan emptyHanded.valueOf(architect)
        }

        test("their mana is what they will have next turn, not a count of permanents") {
            fun value(lands: Int, vararg others: String) =
                board(lands, listOf(architect), theirs = listOf("Craw Wurm") + others).valueOf(architect)

            withClue("Sol Ring makes two") { value(1, "Sol Ring") shouldBe value(3) }
            withClue("a tapped land untaps for it, and a summoning-sick Elf wakes up") {
                board(2, listOf(architect), theirs = listOf("Craw Wurm", "Llanowar Elves"))
                    .change("Forest") { it.with(TappedComponent) }
                    .change("Llanowar Elves") { it.with(SummoningSicknessComponent) }
                    .valueOf(architect) shouldBe value(3)
            }
            withClue("a face-down permanent's mana ability is not known") {
                board(1, listOf(architect), theirs = listOf("Craw Wurm", "Sol Ring"))
                    .change("Sol Ring") { it.with(FaceDownComponent) }
                    .valueOf(architect) shouldBe value(1)
            }
        }

        test("a tax on attacking the player leaves the planeswalker as exposed as before") {
            board(1, listOf(garruk), ours = listOf("Full Toll")).let { it.taxOn(garruk) shouldBe 2; it.doomed(garruk) shouldBe false }
            board(1, listOf(garruk), ours = listOf("Player Toll")).let { it.taxOn(garruk) shouldBe 0; it.doomed(garruk) shouldBe true }
        }

        test("every tax has to be paid, and only one asked on the opponent's turn counts") {
            board(3, listOf(architect), ours = listOf("Full Toll")).taxOn(architect) shouldBe 4
            board(3, listOf(garruk), ours = listOf("Own Turn Toll")).taxOn(garruk) shouldBe 0
        }

        test("uses Jace before casting a blocker when the opponent can't pay to attack him") {
            fun choice(lands: Int): GameAction {
                val game = board(
                    lands, listOf(architect), theirs = listOf("Hill Giant"), hand = listOf("Grizzly Bears", "Divination"), loyalty = 2,
                )
                return AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE).chooseAction(game.state)
            }
            withClue("Jace is safe: his cards first, the blocker can wait") { choice(1).shouldBeInstanceOf<ActivateAbility>() }
            withClue("two lands are enough to pay") { choice(2).shouldBeInstanceOf<CastSpell>() }
            withClue("Jace is in danger: the blocker first") { choice(10).shouldBeInstanceOf<CastSpell>() }
        }

        test("doesn't throw a creature into a double block to save a Jace who isn't in danger") {
            // Two Bears blocking together kill the Craw Wurm. That was only worth it to clear the way
            // for a Jace the AI wrongly counted as lost.
            fun attackers(walkers: List<String>): Int {
                val game = board(
                    1, walkers, ours = listOf("Craw Wurm"), theirs = listOf("Grizzly Bears", "Grizzly Bears"), loyalty = 2,
                )
                game.advanceToDeclaration(1, Step.DECLARE_ATTACKERS)
                val action = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE).chooseAction(game.state)
                return (action as DeclareAttackers).attackers.size
            }
            withClue("the attack is bad on its own") { attackers(emptyList()) shouldBe 0 }
            withClue("and a safe Jace doesn't change that") { attackers(listOf(architect)) shouldBe 0 }
        }
    }
}
