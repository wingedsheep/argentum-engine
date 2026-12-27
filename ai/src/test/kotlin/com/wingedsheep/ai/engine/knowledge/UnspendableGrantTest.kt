package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.puzzles.advanceToDeclaration
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Zone

/**
 * [com.wingedsheep.ai.engine.AiProfile.refuseUnspendableGrants], measured on the policy rather than
 * through an evaluator: each position is a misplay from the 2026-10-09 log review (or its
 * control), and the claim is the verdict [HoldPolicy] hands the Strategist for it.
 *
 * Three policies are compared, matching the three profiles the flag is measured on:
 * [expiring] is `production-candidate-expiring` as it shipped (the deferral floor, nothing else),
 * [noop] is `production-noop` (the new floors alone) and [both] is `production-candidate-noop`.
 * `PuzzleSuiteTest` measures what the AI then does with the verdict.
 */
class UnspendableGrantTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    private val expiring by lazy { HoldPolicy(intents, holdExpiringGrantsForCombat = true) }
    private val noop by lazy { HoldPolicy(intents, refuseUnspendableGrants = true) }
    private val both by lazy {
        HoldPolicy(intents, holdExpiringGrantsForCombat = true, refuseUnspendableGrants = true)
    }

    /** The live floors: unspendable grants and wasted payoffs (shrinks, strips) both read. */
    private val wasted by lazy { HoldPolicy(intents, refuseUnspendableGrants = true, refuseWastedPayoffs = true) }

    /** Seat 1 activating the first non-mana ability of its [cardName], aimed at [targets]. */
    private fun TestGame.activation(cardName: String, vararg targets: String): ActivateAbility {
        val ability = cardRegistry.getCard(cardName)!!.script.activatedAbilities
            .first { !it.isManaAbility }
        return ActivateAbility(
            player1Id,
            findPermanent(cardName)!!,
            ability.id,
            targets = targets.map { ChosenTarget.Permanent(findPermanent(it)!!) },
        )
    }

    private fun TestGame.verdict(policy: HoldPolicy, cardName: String, vararg targets: String) =
        policy.verdictFor(state, player1Id, cardName, activation = activation(cardName, *targets))

    /**
     * Pass priority until the stack is empty again — resolving whatever the test put there, with
     * neither seat responding.
     */
    private fun TestGame.resolveStack() {
        while (state.stack.isNotEmpty()) {
            execute(PassPriority(state.priorityPlayerId!!))
        }
    }

    init {

        test("a temporary base reset only helps a member of the affected group") {
            val name = "Allosaurus Shepherd"
            AiReadingAudit.read(cardRegistry.requireCard(name)).readFully shouldBe true
            fun board(companion: String) = scenario().withPlayers()
                .withCardOnBattlefield(1, name, tapped = true)
                .withCardOnBattlefield(1, companion)
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Forest", 6)
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)
            board("Grizzly Bears").verdict(noop, name) shouldBe TimingVerdict.NoWindow
            board("Llanowar Elves").verdict(noop, name) shouldNotBe TimingVerdict.NoWindow
        }

        test("a pure must-be-blocked requirement needs an attacker and an open block window") {
            val name = "Mortipede"
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, name)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 3)
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)
            game.verdict(wasted, name) shouldNotBe TimingVerdict.NoWindow
            game.advanceToPriority(1, Step.POSTCOMBAT_MAIN)
            game.verdict(wasted, name) shouldBe TimingVerdict.NoWindow
            for (card in listOf(name, "Anzrag, the Quake-Mole", "Bloodscent", "Loathsome Catoblepas", "Satyr Piper", "Vengeant Earth")) {
                val flags = AiReadingAudit.read(cardRegistry.requireCard(card)).flags
                flags.none { "MustBeBlockedEffect" in it.key } shouldBe true
            }
        }

        // ── Poison Dart Frog: `{2}: gains deathtouch until end of turn` ──

        test("turn 24, our precombat main: the deferral holds the deathtouch for combat") {
            // g11 turn 24, four activations in one main phase on a turn the Frogs never attacked.
            // `Patience`'s long-game release had switched the deferral off from turn 14 on.
            val game = scenario().withPlayers()
                .withTurnNumber(24)
                .withCardOnBattlefield(1, "Poison Dart Frog")
                .withLandsOnBattlefield(1, "Forest", 5)
                .withCardOnBattlefield(2, "Hill Giant")
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)

            game.verdict(expiring, "Poison Dart Frog") shouldBe TimingVerdict.Neutral
            game.verdict(both, "Poison Dart Frog") shouldBe TimingVerdict.NoWindow
            // The Frog can still attack, so on its own the new floor leaves it to the leaf.
            game.verdict(noop, "Poison Dart Frog") shouldBe TimingVerdict.Neutral
        }

        test("their attack is in and the Frog can block: the deathtouch is worth buying") {
            val game = scenario().withPlayers()
                .withActivePlayer(2)
                .withCardOnBattlefield(1, "Poison Dart Frog")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
                .advanceToDeclaration(2, Step.DECLARE_ATTACKERS)
                .also { it.declareAttackers(mapOf("Hill Giant" to 1)) }
                .advanceToPriority(1, Step.DECLARE_ATTACKERS)

            game.verdict(both, "Poison Dart Frog") shouldBe TimingVerdict.Neutral
            game.verdict(noop, "Poison Dart Frog") shouldBe TimingVerdict.Neutral
        }

        test("a second deathtouch grant buys nothing — pending on the stack, or already in force") {
            val game = scenario().withPlayers()
                .withActivePlayer(2)
                .withCardOnBattlefield(1, "Poison Dart Frog")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
                .advanceToDeclaration(2, Step.DECLARE_ATTACKERS)
                .also { it.declareAttackers(mapOf("Hill Giant" to 1)) }
                .advanceToPriority(1, Step.DECLARE_ATTACKERS)

            game.execute(game.activation("Poison Dart Frog")).error shouldBe null
            game.state.stack.size shouldBe 1
            game.verdict(noop, "Poison Dart Frog") shouldBe TimingVerdict.NoWindow

            game.resolveStack()
            game.verdict(noop, "Poison Dart Frog") shouldBe TimingVerdict.NoWindow
        }

        // ── Esquire of the King: `{4}{W}, {T}: Creatures you control get +1/+1 until end of turn` ──

        test("our precombat main: the team pump is held for combat, whatever the turn") {
            // g21 turns 13–23: activated in the precombat main every time, then no attack declared.
            val game = scenario().withPlayers()
                .withTurnNumber(13)
                .withCardOnBattlefield(1, "Esquire of the King")
                .withCardOnBattlefield(1, "Mushroom Watchdogs")
                .withLandsOnBattlefield(1, "Plains", 6)
                .withCardOnBattlefield(2, "Regal Unicorn")
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)

            // The shipped deferral cannot read a group pump at all.
            game.verdict(expiring, "Esquire of the King") shouldBe TimingVerdict.Neutral
            game.verdict(both, "Esquire of the King") shouldBe TimingVerdict.NoWindow
        }

        test("our postcombat main: no fight is left to spend the pump in") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Esquire of the King")
                .withCardOnBattlefield(1, "Mushroom Watchdogs")
                .withLandsOnBattlefield(1, "Plains", 6)
                .build().advanceToPriority(1, Step.POSTCOMBAT_MAIN)

            game.verdict(noop, "Esquire of the King") shouldBe TimingVerdict.NoWindow
        }

        test("our declare-blockers step: the pump lands on a creature that is attacking") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Esquire of the King")
                .withCardOnBattlefield(1, "Mushroom Watchdogs")
                .withLandsOnBattlefield(1, "Plains", 6)
                .withCardOnBattlefield(2, "Regal Unicorn")
                .build()
                .advanceToDeclaration(1, Step.DECLARE_ATTACKERS)
                .also { it.declareAttackers(mapOf("Mushroom Watchdogs" to 2)) }
                .advanceToPriority(1, Step.DECLARE_BLOCKERS)

            game.verdict(noop, "Esquire of the King") shouldBe TimingVerdict.Neutral
            game.verdict(both, "Esquire of the King") shouldBe TimingVerdict.Neutral
        }

        // ── Bonds of Mortality: `{G}: Creatures your opponents control lose hexproof and
        //    indestructible until end of turn` ──

        test("a strip of keywords no opposing creature has changes nothing") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Bonds of Mortality")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardOnBattlefield(2, "Hill Giant")
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)

            game.verdict(wasted, "Bonds of Mortality") shouldBe TimingVerdict.NoWindow
        }

        test("an indestructible opposing creature: the strip is the leaf's call") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Bonds of Mortality")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardOnBattlefield(2, "Darksteel Myr")
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)

            game.verdict(wasted, "Bonds of Mortality") shouldBe TimingVerdict.Neutral
        }

        // ── Elemental Uprising: `Target land you control becomes a 4/4 Elemental creature with
        //    haste until end of turn. It must be blocked this turn if able.` ──

        test("an animated land is a precombat play: after combat it is a creature for nothing") {
            fun TestGame.uprising() = wasted.verdictFor(
                state, player1Id, "Elemental Uprising",
                cast = CastSpell(
                    player1Id,
                    state.getZone(player1Id, Zone.HAND).first { state.getEntity(it)?.get<CardComponent>()?.name == "Elemental Uprising" },
                    targets = listOf(ChosenTarget.Permanent(state.getBattlefield(player1Id).first {
                        state.getEntity(it)?.get<CardComponent>()?.name == "Forest" && !state.getEntity(it)!!.has<TappedComponent>()
                    })),
                ),
            )
            fun board() = scenario().withPlayers()
                .withCardInHand(1, "Elemental Uprising")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardOnBattlefield(2, "Hill Giant")
                .build()

            board().advanceToPriority(1, Step.PRECOMBAT_MAIN).uprising() shouldNotBe TimingVerdict.NoWindow
            board().advanceToPriority(1, Step.POSTCOMBAT_MAIN).uprising() shouldBe TimingVerdict.NoWindow
        }

        // ── Fractalize: `Until end of turn, target creature becomes a green and blue Fractal with
        //    base power and toughness each equal to X plus 1.` ──

        test("an animation aimed at an opposing attacker reshapes their fight: the leaf's call") {
            val game = scenario().withPlayers()
                .withActivePlayer(2)
                .withCardInHand(1, "Fractalize")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
                .advanceToDeclaration(2, Step.DECLARE_ATTACKERS)
                .also { it.declareAttackers(mapOf("Hill Giant" to 1)) }
                .advanceToPriority(1, Step.DECLARE_BLOCKERS)

            val verdict = wasted.verdictFor(
                game.state, game.player1Id, "Fractalize",
                cast = CastSpell(
                    game.player1Id,
                    game.state.getZone(game.player1Id, Zone.HAND)
                        .first { game.state.getEntity(it)?.get<CardComponent>()?.name == "Fractalize" },
                    targets = listOf(ChosenTarget.Permanent(game.findPermanent("Hill Giant")!!)),
                    xValue = 0,
                ),
            )
            verdict shouldNotBe TimingVerdict.NoWindow
        }

        // ── Nightcreep: `Until end of turn, all creatures become black and all lands become Swamps.` ──

        test("colors and land types rewritten for the turn need a fight or a land they still change") {
            fun TestGame.nightcreep() = wasted.verdictFor(
                state, player1Id, "Nightcreep", cast = CastSpell(player1Id, findCardsInHand(1, "Nightcreep").first()),
            )
            fun board(active: Int) = scenario().withPlayers()
                .withActivePlayer(active)
                .withCardInHand(1, "Nightcreep")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(2, "Mountain", 3)
                .build()

            // Our Swamps stay Swamps, their Mountains pay for nothing until their own turn.
            board(1).advanceToPriority(1, Step.POSTCOMBAT_MAIN).nightcreep() shouldBe TimingVerdict.NoWindow
            // Before our attack the colors can still change the fight; on their turn the Mountains lose their red.
            board(1).advanceToPriority(1, Step.PRECOMBAT_MAIN).nightcreep() shouldNotBe TimingVerdict.NoWindow
            board(2).advanceToPriority(1, Step.POSTCOMBAT_MAIN).nightcreep() shouldNotBe TimingVerdict.NoWindow
        }

        // ── Terraformer: `{1}: Choose a basic land type. Each land you control becomes that type until EOT` ──

        test("a land type chosen on resolution changes an untapped land that has no basic type") {
            fun board(tapped: Boolean) = scenario().withPlayers()
                .withCardOnBattlefield(1, "Terraformer")
                .withCardOnBattlefield(1, "Dismal Backwater", tapped = tapped)
                .withCardOnBattlefield(1, "Dismal Backwater", tapped = tapped)
                .build().advanceToPriority(1, Step.POSTCOMBAT_MAIN)

            board(tapped = false).verdict(wasted, "Terraformer") shouldNotBe TimingVerdict.NoWindow
            // Tapped lands give no mana this turn, whatever their type.
            board(tapped = true).verdict(wasted, "Terraformer") shouldBe TimingVerdict.NoWindow
        }

        // ── Dream Thrush: `{T}: Target land becomes the basic land type of your choice until EOT` ──

        test("our own turn, an opponent's land: nothing walks through it and no mana is denied") {
            // g03 turns 13, 21 and 23. Turn 21 left the Thrush tapped through their attack at 4
            // life, and it fell to 1.
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dream Thrush")
                .withLandsOnBattlefield(1, "Island", 3)
                .withLandsOnBattlefield(2, "Dismal Backwater", 1)
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)

            game.verdict(noop, "Dream Thrush", "Dismal Backwater") shouldBe TimingVerdict.NoWindow
        }

        test("a swampwalker of ours can attack through it: the land type is the attack") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dream Thrush")
                .withCardOnBattlefield(1, "Plague Beetle")
                .withLandsOnBattlefield(1, "Island", 3)
                .withLandsOnBattlefield(2, "Dismal Backwater", 1)
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)

            game.verdict(noop, "Dream Thrush", "Dismal Backwater") shouldBe TimingVerdict.Neutral
        }

        test("their main phase, their untapped land: denying the mana is a real play") {
            val game = scenario().withPlayers()
                .withActivePlayer(2)
                .withCardOnBattlefield(1, "Dream Thrush")
                .withLandsOnBattlefield(1, "Island", 3)
                .withLandsOnBattlefield(2, "Dismal Backwater", 1)
                .withCardInHand(2, "Hill Giant")
                .build()
            game.state = game.state.copy(priorityPlayerId = game.player1Id)

            game.verdict(noop, "Dream Thrush", "Dismal Backwater") shouldBe TimingVerdict.Neutral
        }

        // ── Vanguard of the Rose: `{1}, Sacrifice another creature or artifact: indestructible
        //    until end of turn. Tap it.` ──

        test("our precombat main: it taps itself, so nothing is left to fight with") {
            // g11 turns 28 and 32: a creature sacrificed for indestructible with nothing
            // threatening, on a turn the Vanguard then could not attack.
            val game = scenario().withPlayers()
                .withTurnNumber(32)
                .withCardOnBattlefield(1, "Vanguard of the Rose")
                .withCardOnBattlefield(1, "Poison Dart Frog")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardOnBattlefield(2, "Hill Giant")
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)

            game.verdict(expiring, "Vanguard of the Rose") shouldBe TimingVerdict.Neutral
            game.verdict(noop, "Vanguard of the Rose") shouldBe TimingVerdict.NoWindow
        }

        test("blocking: indestructible keeps the blocker alive, and tapping it does not unblock it") {
            val game = scenario().withPlayers()
                .withActivePlayer(2)
                .withCardOnBattlefield(1, "Vanguard of the Rose")
                .withCardOnBattlefield(1, "Poison Dart Frog")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
                .advanceToDeclaration(2, Step.DECLARE_ATTACKERS)
                .also { it.declareAttackers(mapOf("Hill Giant" to 1)) }
                .advanceToDeclaration(1, Step.DECLARE_BLOCKERS)
                .also { it.declareBlockers(mapOf("Vanguard of the Rose" to listOf("Hill Giant"))) }
                .advanceToPriority(1, Step.DECLARE_BLOCKERS)

            game.verdict(noop, "Vanguard of the Rose") shouldBe TimingVerdict.Neutral
        }

        // ── Deserter's Disciple: `{T}: Another target creature you control with power 2 or less
        //    can't be blocked this turn` ──

        test("our own spell aimed at our own creature is not a threat that releases the floor") {
            // TLA self-play: our Rocky Rebuke on the stack, aimed at our own attacker, read as a
            // threat; the Disciple then made a creature that was not attacking unblockable.
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Deserter's Disciple")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInHand(1, "Rocky Rebuke")
                .withCardOnBattlefield(2, "Regal Unicorn")
                .build()
                .advanceToDeclaration(1, Step.DECLARE_ATTACKERS)
                .also { it.declareAttackers(mapOf("Hill Giant" to 2)) }
                .advanceToPriority(1, Step.DECLARE_ATTACKERS)

            val rebuke = CastSpell(
                game.player1Id,
                game.findCardsInHand(1, "Rocky Rebuke").single(),
                listOf(
                    ChosenTarget.Permanent(game.findPermanent("Hill Giant")!!),
                    ChosenTarget.Permanent(game.findPermanent("Regal Unicorn")!!),
                ),
            )
            game.execute(rebuke).error shouldBe null
            game.state.stack.size shouldBe 1

            game.verdict(noop, "Deserter's Disciple", "Grizzly Bears") shouldBe TimingVerdict.NoWindow
        }

        // ── Leonardo, Leader in Blue: `{1}{W}: gains first strike until end of turn` ──

        test("attacking with every opposing creature tapped: first strike has no blocker to beat") {
            // TMT self-play: {1}{W} paid for first strike in the declare-attackers step with the
            // defender's creatures all tapped — the mana for a removal spell.
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Leonardo, Leader in Blue")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardOnBattlefield(2, "Hill Giant", tapped = true)
                .build()
                .advanceToDeclaration(1, Step.DECLARE_ATTACKERS)
                .also { it.declareAttackers(mapOf("Leonardo, Leader in Blue" to 2)) }
                .advanceToPriority(1, Step.DECLARE_ATTACKERS)

            game.verdict(noop, "Leonardo, Leader in Blue") shouldBe TimingVerdict.NoWindow
        }

        test("attacking into an untapped blocker: first strike can still win the fight") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Leonardo, Leader in Blue")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
                .advanceToDeclaration(1, Step.DECLARE_ATTACKERS)
                .also { it.declareAttackers(mapOf("Leonardo, Leader in Blue" to 2)) }
                .advanceToPriority(1, Step.DECLARE_ATTACKERS)

            game.verdict(noop, "Leonardo, Leader in Blue") shouldBe TimingVerdict.Neutral
        }

        test("blockers declared and the attacker unblocked: first strike changes nothing") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Leonardo, Leader in Blue")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
                .advanceToDeclaration(1, Step.DECLARE_ATTACKERS)
                .also { it.declareAttackers(mapOf("Leonardo, Leader in Blue" to 2)) }
                .advanceToPriority(1, Step.DECLARE_BLOCKERS)

            game.verdict(noop, "Leonardo, Leader in Blue") shouldBe TimingVerdict.NoWindow
        }
    }
}
