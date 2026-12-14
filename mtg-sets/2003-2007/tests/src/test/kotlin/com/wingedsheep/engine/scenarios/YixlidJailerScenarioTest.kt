package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.CycleCard
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.GameObjectFilter
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Yixlid Jailer (FUT #93) — "Cards in graveyards lose all abilities."
 *
 * Each ability that functions in a graveyard is checked with and without the Jailer, followed by
 * one test per Gatherer ruling, the things it must leave alone, and the ways it stops or is outlived.
 */
class YixlidJailerScenarioTest : ScenarioTestBase() {
    init {
        fun board(jailer: Boolean, controller: Int = 1) = scenario().withPlayers("P1", "P2")
            .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .apply { if (jailer) withCardOnBattlefield(controller, "Yixlid Jailer") }

        fun ScenarioBuilder.mana(count: Int = 6) = apply {
            listOf("Plains", "Island", "Swamp", "Mountain", "Forest").forEach { withLandsOnBattlefield(1, it, count) }
        }

        fun TestGame.usesOf(card: EntityId): Int = getLegalActions(1).filter { it.isAffordable }.count { info ->
            when (val action = info.action) {
                is CastSpell -> action.cardId == card
                is ActivateAbility -> action.sourceId == card
                is PlayLand -> action.cardId == card
                else -> false
            }
        }

        context("a card's own permission to be used from its graveyard is gone") {
            // Flashback, escape, disturb, aftermath, a self-cast permission, embalm and an
            // activated return: one card per way to use a card from a graveyard.
            listOf(
                "Think Twice", "Uro, Titan of Nature's Wrath", "Lunarch Veteran", "Start // Finish",
                "Skaab Ruinator", "Sacred Cat", "Reassembling Skeleton", "Jack-o'-Lantern",
            ).forEach { name ->
                test(name) {
                    fun uses(jailer: Boolean): Int {
                        val game = board(jailer, controller = 2).mana().withCardInGraveyard(1, name).apply {
                            repeat(6) { withCardInGraveyard(1, "Grizzly Bears") }
                        }.withCardOnBattlefield(1, "Savannah Lions").withCardInLibrary(1, "Island").build()
                        return game.usesOf(game.findCardsInGraveyard(1, name).single())
                    }
                    withClue("usable without the Jailer") { uses(jailer = false) shouldNotBe 0 }
                    withClue("not with it") { uses(jailer = true) shouldBe 0 }
                }
            }
        }

        test("the cast and the activation are refused, not just left out of the menu") {
            val game = board(jailer = true).mana().withCardInGraveyard(1, "Think Twice")
                .withCardInGraveyard(1, "Reassembling Skeleton").withCardInLibrary(1, "Island").build()
            val think = game.findCardsInGraveyard(1, "Think Twice").single()
            game.execute(CastSpell(game.player1Id, think, useAlternativeCost = true)).error shouldNotBe null
            val skeleton = game.findCardsInGraveyard(1, "Reassembling Skeleton").single()
            val ability = cardRegistry.getCard("Reassembling Skeleton")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, skeleton, ability.id)).error shouldNotBe null
        }

        test("dredge can't replace a draw") {
            val game = board(jailer = true).withCardInGraveyard(1, "Stinkweed Imp")
                .withCardInHand(1, "Inspiration").withLandsOnBattlefield(1, "Island", 4)
                .apply { repeat(8) { withCardInLibrary(1, "Forest") } }.build()
            game.castSpellTargetingPlayer(1, "Inspiration", 1).error shouldBe null
            game.resolveStack()
            game.hasPendingDecision() shouldBe false
            game.isInGraveyard(1, "Stinkweed Imp") shouldBe true
            game.handSize(1) shouldBe 2
        }

        test("Anger's static ability stops working from the graveyard") {
            fun haste(jailer: Boolean): Boolean {
                val game = board(jailer).withCardInGraveyard(1, "Anger").withLandsOnBattlefield(1, "Mountain", 1)
                    .withCardOnBattlefield(1, "Grizzly Bears").build()
                return game.state.projectedState.hasKeyword(game.findPermanent("Grizzly Bears")!!, Keyword.HASTE)
            }
            haste(jailer = false) shouldBe true
            haste(jailer = true) shouldBe false
        }

        test("Cairn Wanderer finds no keywords and Necrotic Ooze no activated abilities") {
            val game = board(jailer = true).withCardInGraveyard(2, "Serra Angel")
                .withCardInGraveyard(1, "Reassembling Skeleton").withCardInGraveyard(1, "Prodigal Sorcerer")
                .withCardOnBattlefield(1, "Cairn Wanderer").withCardOnBattlefield(1, "Necrotic Ooze").build()
            game.state.projectedState.hasKeyword(game.findPermanent("Cairn Wanderer")!!, Keyword.FLYING) shouldBe false
            game.usesOf(game.findPermanent("Necrotic Ooze")!!) shouldBe 0
        }

        context("triggers") {
            test("a dies trigger still works: it triggers from the battlefield") {
                val game = board(jailer = true).withCardOnBattlefield(1, "Festering Goblin")
                    .withCardOnBattlefield(2, "Savannah Lions").withCardInHand(1, "Shock")
                    .withLandsOnBattlefield(1, "Mountain", 1).build()
                game.castSpell(1, "Shock", game.findPermanent("Festering Goblin")!!).error shouldBe null
                game.resolveStack()
                game.selectTargets(listOf(game.findPermanent("Savannah Lions")!!)).error shouldBe null
                game.resolveStack()
                game.isInGraveyard(2, "Savannah Lions") shouldBe true
            }

            test("Narcomoeba milled over stays in the graveyard") {
                val game = board(jailer = true).withCardInLibrary(1, "Narcomoeba").withCardInLibrary(1, "Island")
                    .withCardInHand(1, "Thought Scour").withLandsOnBattlefield(1, "Island", 1)
                    .withCardInLibrary(1, "Island").build()
                game.castSpellTargetingPlayer(1, "Thought Scour", 1).error shouldBe null
                game.resolveStack()
                game.hasPendingDecision() shouldBe false
                game.isOnBattlefield("Narcomoeba") shouldBe false
            }

            test("a \"from anywhere\" trigger is stopped even for a card that was on the battlefield") {
                fun dreadStays(jailer: Boolean): Boolean {
                    val game = board(jailer).withCardOnBattlefield(2, "Dread").withCardInHand(1, "Path of Peace")
                        .withLandsOnBattlefield(1, "Plains", 4).build()
                    game.castSpell(1, "Path of Peace", game.findPermanent("Dread")!!).error shouldBe null
                    game.resolveStack()
                    return game.isInGraveyard(2, "Dread")
                }
                dreadStays(jailer = false) shouldBe false
                dreadStays(jailer = true) shouldBe true
            }

            test("a cycling trigger resolved from the graveyard never triggers") {
                val game = board(jailer = true).withCardInHand(1, "Krosan Tusker")
                    .withLandsOnBattlefield(1, "Forest", 3).withCardInLibrary(1, "Forest")
                    .withCardInLibrary(1, "Forest").build()
                val tusker = game.findCardsInHand(1, "Krosan Tusker").single()
                game.execute(CycleCard(game.player1Id, tusker)).error shouldBe null
                game.resolveStack()
                game.hasPendingDecision() shouldBe false
                withClue("only the cycling draw") { game.handSize(1) shouldBe 1 }
            }

            test("an upkeep trigger of a graveyard card doesn't trigger") {
                fun asksForSquee(jailer: Boolean): Boolean {
                    val game = board(jailer).withCardInGraveyard(2, "Squee, Goblin Nabob")
                        .withCardInLibrary(1, "Island").withCardInLibrary(2, "Island").build()
                    game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                    game.state.activePlayerId shouldBe game.player2Id
                    game.resolveStack()
                    return game.hasPendingDecision()
                }
                asksForSquee(jailer = false) shouldBe true
                asksForSquee(jailer = true) shouldBe false
            }

            test("a trigger watching creatures die looks back: the dying Jailer had stripped it") {
                fun traitorAsks(dying: String, spell: String): Boolean {
                    val game = board(jailer = false).withCardOnBattlefield(1, dying)
                        .withCardOnBattlefield(1, "Grizzly Bears").withCardInGraveyard(1, "Nether Traitor")
                        .withCardInHand(1, spell).mana().build()
                    val cast = if (spell == "Shock") game.castSpell(1, spell, game.findPermanent(dying)!!)
                        else game.castSpell(1, spell)
                    cast.error shouldBe null
                    game.resolveStack()
                    game.isInGraveyard(1, dying) shouldBe true
                    return game.hasPendingDecision()
                }
                traitorAsks("Savannah Lions", "Shock") shouldBe true
                traitorAsks("Yixlid Jailer", "Shock") shouldBe false
                traitorAsks("Savannah Lions", "Damnation") shouldBe true
                withClue("another creature dying with the Jailer") {
                    traitorAsks("Yixlid Jailer", "Damnation") shouldBe false
                }
            }

            test("combat damage that also kills the Jailer doesn't trigger Vengeful Pharaoh") {
                fun pharaohAsks(attacker: String): Boolean {
                    val game = board(jailer = false).withCardOnBattlefield(1, attacker)
                        .withCardOnBattlefield(1, "Grizzly Bears").withCardOnBattlefield(2, "Hill Giant")
                        .withCardInGraveyard(2, "Vengeful Pharaoh").build()
                    game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                    game.declareAttackers(mapOf(attacker to 2, "Grizzly Bears" to 2)).error shouldBe null
                    game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                    game.declareBlockers(mapOf("Hill Giant" to listOf(attacker))).error shouldBe null
                    game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
                    game.isInGraveyard(1, attacker) shouldBe true
                    game.getLifeTotal(2) shouldBe 18
                    return game.hasPendingDecision()
                }
                pharaohAsks("Savannah Lions") shouldBe true
                pharaohAsks("Yixlid Jailer") shouldBe false
            }

            test("a mass return to hand looks back the same way") {
                fun life(jailer: Boolean): Int {
                    val game = board(jailer).withCardOnBattlefield(1, "Golgari Brownscale").mana()
                        .withCardInHand(1, "Murder").withCardInHand(1, "Garna, the Bloodflame").build()
                    game.castSpell(1, "Murder", game.findPermanent("Golgari Brownscale")!!).error shouldBe null
                    game.resolveStack()
                    game.castSpell(1, "Garna, the Bloodflame").error shouldBe null
                    game.resolveStack()
                    game.isInHand(1, "Golgari Brownscale") shouldBe true
                    return game.getLifeTotal(1)
                }
                life(jailer = false) shouldBe 22
                life(jailer = true) shouldBe 20
            }

            test("a graveyard-to-hand trigger looks back and finds no ability") {
                val game = board(jailer = true).withCardInGraveyard(1, "Golgari Brownscale")
                    .withCardInHand(1, "Raise Dead").withLandsOnBattlefield(1, "Swamp", 1).build()
                game.castSpellTargetingGraveyardCard(1, "Raise Dead", 1, "Golgari Brownscale").error shouldBe null
                game.resolveStack()
                game.isInHand(1, "Golgari Brownscale") shouldBe true
                game.getLifeTotal(1) shouldBe 20
            }
        }

        test("a replacement that keeps the card out of the graveyard is unaffected") {
            val game = board(jailer = true).withCardInLibrary(1, "Darksteel Colossus").withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Island").withCardInHand(1, "Thought Scour")
                .withLandsOnBattlefield(1, "Island", 1).build()
            game.castSpellTargetingPlayer(1, "Thought Scour", 1).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Darksteel Colossus") shouldBe false
        }

        test("a reanimated creature still enters with its counters") {
            val game = board(jailer = true).withCardInGraveyard(1, "Triskelion").withCardInHand(1, "Zombify")
                .withLandsOnBattlefield(1, "Swamp", 4).build()
            game.castSpellTargetingGraveyardCard(1, "Zombify", 1, "Triskelion").error shouldBe null
            game.resolveStack()
            val triskelion = game.findPermanent("Triskelion")!!
            game.state.projectedState.getPower(triskelion) shouldBe 4
            withClue("and has its abilities on the battlefield") { game.usesOf(triskelion) shouldNotBe 0 }
        }

        fun TestGame.matches(card: EntityId, filter: GameObjectFilter): Boolean =
            services.predicateEvaluator.matches(
                state, state.projectedState, card, filter,
                com.wingedsheep.engine.handlers.PredicateContext(controllerId = player1Id)
            )

        test("a changeling keeps every creature type but not the keyword's companions") {
            val game = board(jailer = true).withCardInGraveyard(1, "Avian Changeling").build()
            val changeling = game.findCardsInGraveyard(1, "Avian Changeling").single()
            game.matches(changeling, GameObjectFilter.Creature.withSubtype(Subtype("Goblin"))) shouldBe true
            game.matches(changeling, GameObjectFilter.Creature.withKeyword(Keyword.FLYING)) shouldBe false
        }

        test("Tarmogoyf in a graveyard is 0/1") {
            fun stats(jailer: Boolean): Pair<Int?, Int?> {
                val game = board(jailer).withCardInGraveyard(1, "Tarmogoyf").withCardInGraveyard(1, "Shock").build()
                val goyf = game.findCardsInGraveyard(1, "Tarmogoyf").single()
                val amounts = services.predicateEvaluator.amounts
                return amounts.offBattlefieldStat(game.state, goyf, isPower = true) to
                    amounts.offBattlefieldStat(game.state, goyf, isPower = false)
            }
            stats(jailer = false) shouldBe (2 to 3)
            stats(jailer = true) shouldBe (0 to 1)
        }

        test("another permanent's permission still casts a card, at its timing without flash") {
            val game = board(jailer = true).mana().withCardOnBattlefield(1, "Muldrotha, the Gravetide")
                .withCardInGraveyard(1, "Grizzly Bears").withCardInGraveyard(1, "Snapcaster Mage").build()
            val bears = game.findCardsInGraveyard(1, "Grizzly Bears").single()
            val snapcaster = game.findCardsInGraveyard(1, "Snapcaster Mage").single()
            game.usesOf(bears) shouldNotBe 0
            game.usesOf(snapcaster) shouldNotBe 0
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            withClue("flash is an ability of the card in the graveyard") { game.usesOf(snapcaster) shouldBe 0 }
        }

        test("an additional cost still applies to a card another permanent lets you cast") {
            val game = board(jailer = true).mana().withCardOnBattlefield(1, "Muldrotha, the Gravetide")
                .withCardInGraveyard(1, "Baloth Gorger").build()
            val gorger = game.findCardsInGraveyard(1, "Baloth Gorger").single()
            val kicked = game.getLegalActions(1).filter { it.isAffordable }.map { it.action }
                .filterIsInstance<CastSpell>().single { it.cardId == gorger && it.declaredCostSlot == ChoiceSlot.KICKED }
            game.execute(kicked).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Baloth Gorger")!!) shouldBe 7
        }

        test("a morph card can be cast from there face up but not face down") {
            fun faceDown(jailer: Boolean): String? {
                val game = board(jailer).mana().withCardOnBattlefield(1, "Muldrotha, the Gravetide")
                    .withCardInGraveyard(1, "Battering Craghorn").build()
                val craghorn = game.findCardsInGraveyard(1, "Battering Craghorn").single()
                return game.execute(CastSpell(game.player1Id, craghorn, castFaceDown = true)).error
            }
            faceDown(jailer = false) shouldBe null
            faceDown(jailer = true) shouldNotBe null
        }

        context("timestamps and losing the ability") {
            fun snapcasterBoard(jailerInHand: Boolean) = scenario().withPlayers("P1", "P2")
                .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).mana()
                .withCardInGraveyard(1, "Shock").withCardInHand(1, "Snapcaster Mage")
                .apply { if (jailerInHand) withCardInHand(1, "Yixlid Jailer") }.build()

            fun TestGame.castJailer() {
                castSpell(1, "Yixlid Jailer").error shouldBe null
                resolveStack()
            }

            fun TestGame.snapShock() {
                castSpell(1, "Snapcaster Mage").error shouldBe null
                resolveStack()
                if (hasPendingDecision()) selectTargets(findCardsInGraveyard(1, "Shock")).error shouldBe null
                resolveStack()
            }

            test("flashback granted after the Jailer arrived is kept") {
                val game = snapcasterBoard(jailerInHand = true)
                game.castJailer()
                game.snapShock()
                game.usesOf(game.findCardsInGraveyard(1, "Shock").single()) shouldNotBe 0
            }

            test("granted flashback doesn't charge the lost printed flashback's extra cost") {
                val game = board(jailer = true).mana().withCardInGraveyard(1, "Lava Dart")
                    .withCardInHand(1, "Snapcaster Mage").build()
                game.castSpell(1, "Snapcaster Mage").error shouldBe null
                game.resolveStack()
                val dart = game.findCardsInGraveyard(1, "Lava Dart").single()
                if (game.hasPendingDecision()) game.selectTargets(listOf(dart)).error shouldBe null
                game.resolveStack()
                game.execute(
                    CastSpell(
                        game.player1Id, dart, targets = listOf(ChosenTarget.Player(game.player2Id)),
                        useAlternativeCost = true,
                    )
                ).error shouldBe null
                game.resolveStack()
                game.getLifeTotal(2) shouldBe 19
                withClue("no Mountain was sacrificed") { game.isInGraveyard(1, "Mountain") shouldBe false }
            }

            test("flashback granted before it arrived is lost") {
                val game = snapcasterBoard(jailerInHand = true)
                game.snapShock()
                val shock = game.findCardsInGraveyard(1, "Shock").single()
                game.usesOf(shock) shouldNotBe 0
                game.castJailer()
                game.usesOf(shock) shouldBe 0
            }

            test("escape from an Underworld Breach older than the Jailer is lost, a newer one's works") {
                fun uses(breachFirst: Boolean): Int {
                    val game = scenario().withPlayers("P1", "P2").withActivePlayer(1)
                        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).mana()
                        .withCardInHand(1, "Yixlid Jailer").withCardInHand(1, "Underworld Breach")
                        .withCardInGraveyard(1, "Shock")
                        .apply { repeat(4) { withCardInGraveyard(1, "Mountain") } }.build()
                    val order = listOf("Underworld Breach", "Yixlid Jailer").let { if (breachFirst) it else it.reversed() }
                    for (name in order) {
                        game.castSpell(1, name).error shouldBe null
                        game.resolveStack()
                    }
                    return game.usesOf(game.findCardsInGraveyard(1, "Shock").single())
                }
                uses(breachFirst = true) shouldBe 0
                uses(breachFirst = false) shouldNotBe 0
            }

            test("a Jailer that lost its own ability does nothing") {
                val game = board(jailer = true).mana().withCardInGraveyard(1, "Think Twice")
                    .withCardInHand(1, "Turn to Frog").withCardInLibrary(1, "Island").build()
                val think = game.findCardsInGraveyard(1, "Think Twice").single()
                game.usesOf(think) shouldBe 0
                game.castSpell(1, "Turn to Frog", game.findPermanent("Yixlid Jailer")!!).error shouldBe null
                game.resolveStack()
                game.usesOf(think) shouldNotBe 0
            }

            test("the abilities come back as the Jailer dies, with itself among them") {
                val game = board(jailer = true).mana().withCardInGraveyard(1, "Think Twice")
                    .withCardInHand(1, "Shock").withCardInLibrary(1, "Island").build()
                val think = game.findCardsInGraveyard(1, "Think Twice").single()
                game.castSpell(1, "Shock", game.findPermanent("Yixlid Jailer")!!).error shouldBe null
                game.resolveStack()
                game.isInGraveyard(1, "Yixlid Jailer") shouldBe true
                game.usesOf(think) shouldNotBe 0
            }
        }

        test("the affected cards are badged, vanilla ones and other zones are not") {
            val game = board(jailer = true).withCardInGraveyard(2, "Think Twice")
                .withCardInGraveyard(1, "Serra Angel").withCardInGraveyard(1, "Grizzly Bears")
                .withCardInHand(1, "Think Twice").build()
            val cards = game.getClientState(1).cards
            fun badged(id: EntityId) = cards[id]!!.activeEffects.any { it.effectId == "lost_all_abilities" }
            badged(game.findCardsInGraveyard(2, "Think Twice").single()) shouldBe true
            val angel = game.findCardsInGraveyard(1, "Serra Angel").single()
            badged(angel) shouldBe true
            cards[angel]!!.keywords.contains(Keyword.FLYING) shouldBe false
            badged(game.findCardsInGraveyard(1, "Grizzly Bears").single()) shouldBe false
            badged(game.findCardsInHand(1, "Think Twice").single()) shouldBe false
        }
    }
}
