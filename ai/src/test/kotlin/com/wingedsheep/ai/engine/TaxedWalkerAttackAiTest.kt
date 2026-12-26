package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.evaluation.BoardPresence
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.puzzles.advanceToDeclaration
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggerSpec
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
     * no hand and [lands] Forests.
     */
    private fun board(
        lands: Int,
        walkers: List<String>,
        ours: List<String> = emptyList(),
        theirs: List<String> = listOf("Craw Wurm"),
        hand: List<String> = emptyList(),
        loyalty: Int = 3,
    ): TestGame {
        val game = scenario().withPlayers()
            .apply { (walkers + ours).forEach { withCardOnBattlefield(1, it) } }
            .withLandsOnBattlefield(1, "Island", 2)
            .withLandsOnBattlefield(1, "Forest", 1)
            .apply { hand.forEach { withCardInHand(1, it) } }
            .apply { theirs.forEach { withCardOnBattlefield(2, it) } }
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

    private val activePlayersCreatures = GroupFilter(GameObjectFilter.Creature.controlledByActivePlayer())

    /** An artifact with Jace, Multiverse Architect's {2} tax, granting [shield] when it goes unpaid. */
    private fun attackTaxer(
        name: String,
        shield: CantAttackYou,
        charged: TriggerSpec = Triggers.anOpponent.beginningOf(Step.BEGIN_COMBAT),
    ) = card(name) {
        manaCost = "{3}"
        typeLine = "Artifact"
        triggeredAbility {
            trigger = charged
            effect = Effects.MayPay(
                cost = Effects.PayDynamicMana(DynamicAmounts.fixed(2), Player.ActivePlayer),
                then = Effects.Nothing,
                otherwise = Effects.GrantStaticAbility(shield, EffectTarget.Controller),
                decisionMaker = EffectTarget.PlayerRef(Player.ActivePlayer),
            )
        }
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

    private fun TestGame.doomed(name: String): Boolean =
        PlaneswalkerThreat.doomed(state, state.projectedState, findPermanent(name)!!, IntentCatalog.of(cardRegistry))

    init {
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

        test("a tax the opponent can just afford deters them without making Jace safe") {
            val (broke, exact, stretched) = listOf(1, 2, 4).map { board(it, listOf(architect)) }
            broke.valueOf(architect) shouldBeGreaterThan exact.valueOf(architect)
            exact.valueOf(architect) shouldBeGreaterThan stretched.valueOf(architect)
        }

        test("a tax on attacking the player protects their planeswalkers only when it says so") {
            // Same trigger and price as Jace's, with no "if", so only what it shields differs.
            cardRegistry.register(attackTaxer("Player Taxer", CantAttackYou(activePlayersCreatures)))
            cardRegistry.register(
                attackTaxer("Player and Walker Taxer", CantAttackYou(activePlayersCreatures, coversPlaneswalkers = true))
            )
            fun taxOnGarruk(taxer: String): Int {
                val game = board(1, listOf(garruk), ours = listOf(taxer))
                return PlaneswalkerThreat.attackTax(
                    game.state, game.state.projectedState, game.findPermanent(garruk)!!, game.player1Id,
                    IntentCatalog.of(cardRegistry),
                )
            }
            taxOnGarruk("Player Taxer") shouldBe 0
            taxOnGarruk("Player and Walker Taxer") shouldBe 2

            // Charged once, as it entered: nothing taxes the next attack.
            cardRegistry.register(
                attackTaxer("Entering Taxer", CantAttackYou(activePlayersCreatures, coversPlaneswalkers = true), Triggers.self.enters())
            )
            taxOnGarruk("Entering Taxer") shouldBe 0
        }

        test("uses Jace before casting a blocker when the opponent can't pay to attack him") {
            fun choice(lands: Int): GameAction {
                val game = board(
                    lands, listOf(architect), theirs = listOf("Hill Giant"), hand = listOf("Grizzly Bears", "Divination"), loyalty = 2,
                )
                return AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE).chooseAction(game.state)
            }
            withClue("Jace is safe: his cards first, the blocker can wait") { choice(1).shouldBeInstanceOf<ActivateAbility>() }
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
