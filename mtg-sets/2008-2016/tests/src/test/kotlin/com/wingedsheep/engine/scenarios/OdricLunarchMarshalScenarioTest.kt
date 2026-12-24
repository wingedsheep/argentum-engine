package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.dom.cards.KnightOfMalice
import com.wingedsheep.mtg.sets.definitions.emn.cards.VampireCutthroat
import com.wingedsheep.mtg.sets.definitions.soi.cards.OdricLunarchMarshal
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Odric, Lunarch Marshal (SOI #31, {3}{W}, 3/3).
 *
 *   At the beginning of each combat, creatures you control gain first strike until end of turn if a
 *   creature you control has first strike. The same is true for flying, deathtouch, double strike,
 *   haste, hexproof, indestructible, lifelink, menace, reach, skulk, trample, and vigilance.
 *
 * The card is thirteen independent `if you control a creature with K, grant K to creatures you
 * control` clauses, so the things that can silently go wrong are all about the *gate*, not the
 * grant:
 *
 *  - a keyword nobody has must not be handed out (the condition has to actually gate);
 *  - a keyword somebody has must reach every creature you control, including Odric himself;
 *  - and the grant must be a resolution-time snapshot, not a continuously re-evaluated condition —
 *    the printed ruling says the granted abilities "won't change even if every creature that
 *    normally had the abilities leaves the battlefield". Wiring this through `GrantKeyword`'s
 *    `condition` parameter instead of a `Effects.If` would pass the first two tests and fail
 *    the third, which is why the third one exists.
 *
 * Also pinned: the trigger is "each combat", so it fires on the opponent's turn too.
 */
class OdricLunarchMarshalScenarioTest : ScenarioTestBase() {

    init {
        cardRegistry.register(listOf(OdricLunarchMarshal, KnightOfMalice, VampireCutthroat))

        context("sharing a keyword someone has") {

            test("first strike spreads to every creature you control, Odric included") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Odric, Lunarch Marshal")
                    .withCardOnBattlefield(1, "First Strike Knight")
                    .withCardOnBattlefield(1, "Savannah Lions")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val odric = game.findPermanent("Odric, Lunarch Marshal")!!
                val lions = game.findPermanent("Savannah Lions")!!

                withClue("the Lions start without first strike") {
                    game.state.projectedState.hasKeyword(lions, Keyword.FIRST_STRIKE) shouldBe false
                }

                game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
                game.resolveStack()

                val projected = game.state.projectedState
                withClue("the vanilla creature picked up first strike") {
                    projected.hasKeyword(lions, Keyword.FIRST_STRIKE) shouldBe true
                }
                withClue("Odric shares with himself too — he is a creature you control") {
                    projected.hasKeyword(odric, Keyword.FIRST_STRIKE) shouldBe true
                }
            }

            test("an opponent's creature is not affected") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Odric, Lunarch Marshal")
                    .withCardOnBattlefield(1, "First Strike Knight")
                    .withCardOnBattlefield(2, "Savannah Lions")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val theirLions = game.findPermanent("Savannah Lions")!!

                game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
                game.resolveStack()

                withClue("\"creatures you control\" excludes the opponent's board") {
                    game.state.projectedState
                        .hasKeyword(theirLions, Keyword.FIRST_STRIKE) shouldBe false
                }
            }
        }

        context("skulk") {

            test("skulk spreads from a creature that has it") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Odric, Lunarch Marshal")
                    .withCardOnBattlefield(1, "Vampire Cutthroat")
                    .withCardOnBattlefield(1, "Savannah Lions")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val lions = game.findPermanent("Savannah Lions")!!
                val odric = game.findPermanent("Odric, Lunarch Marshal")!!

                game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
                game.resolveStack()

                val projected = game.state.projectedState
                withClue("Vampire Cutthroat has skulk, so Savannah Lions gains it") {
                    projected.hasKeyword(lions, Keyword.SKULK) shouldBe true
                }
                withClue("Odric gains skulk too") {
                    projected.hasKeyword(odric, Keyword.SKULK) shouldBe true
                }
            }
        }

        context("the gate") {

            test("a keyword no creature you control has is not granted") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Odric, Lunarch Marshal")
                    .withCardOnBattlefield(1, "First Strike Knight")
                    .withCardOnBattlefield(1, "Savannah Lions")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val lions = game.findPermanent("Savannah Lions")!!

                game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
                game.resolveStack()

                val projected = game.state.projectedState
                withClue("nobody has trample, so nobody gains trample") {
                    projected.hasKeyword(lions, Keyword.TRAMPLE) shouldBe false
                }
                withClue("nobody has deathtouch, so nobody gains deathtouch") {
                    projected.hasKeyword(lions, Keyword.DEATHTOUCH) shouldBe false
                }
                withClue("nobody has flying, so nobody gains flying") {
                    projected.hasKeyword(lions, Keyword.FLYING) shouldBe false
                }
                withClue("nobody has skulk, so nobody gains skulk") {
                    projected.hasKeyword(lions, Keyword.SKULK) shouldBe false
                }
            }

            test("with no first striker on board, first strike is not granted") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Odric, Lunarch Marshal")
                    .withCardOnBattlefield(1, "Savannah Lions")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val lions = game.findPermanent("Savannah Lions")!!

                game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
                game.resolveStack()

                withClue("the intervening condition really gates the grant") {
                    game.state.projectedState
                        .hasKeyword(lions, Keyword.FIRST_STRIKE) shouldBe false
                }
            }
        }

        context("the grant is a snapshot, not a live condition") {

            test("keeps first strike after the only first striker leaves the battlefield") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Odric, Lunarch Marshal")
                    .withCardOnBattlefield(1, "First Strike Knight")
                    .withCardOnBattlefield(1, "Savannah Lions")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val knight = game.findPermanent("First Strike Knight")!!
                val lions = game.findPermanent("Savannah Lions")!!

                game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
                game.resolveStack()

                withClue("granted while the knight was around") {
                    game.state.projectedState.hasKeyword(lions, Keyword.FIRST_STRIKE) shouldBe true
                }

                // The creature that supplied first strike dies.
                game.state = zones.moveToZone(game.state, knight, Zone.GRAVEYARD).state

                withClue("the granted keyword survives — it is not re-checked each projection") {
                    game.state.projectedState.hasKeyword(lions, Keyword.FIRST_STRIKE) shouldBe true
                }
            }
        }

        context("\"each combat\", not \"your combat\"") {

            test("fires on the opponent's turn as well") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Odric, Lunarch Marshal")
                    .withCardOnBattlefield(1, "First Strike Knight")
                    .withCardOnBattlefield(1, "Savannah Lions")
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val lions = game.findPermanent("Savannah Lions")!!

                game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
                game.resolveStack()

                withClue("blocking matters too, so the trigger must fire on their combat") {
                    game.state.projectedState.hasKeyword(lions, Keyword.FIRST_STRIKE) shouldBe true
                }
            }
        }

        context("hexproof variants (2020-01-24 ruling)") {

            test("plain hexproof and hexproof from white spread independently") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Odric, Lunarch Marshal")
                    .withCardOnBattlefield(1, "Knight of Malice")
                    .withCardOnBattlefield(1, "Gladecover Scout")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
                game.resolveStack()

                val odric = game.findPermanent("Odric, Lunarch Marshal")!!
                val projected = game.state.projectedState
                projected.hasKeyword(odric, Keyword.HEXPROOF) shouldBe true
                projected.hasKeyword(odric, "HEXPROOF_FROM_WHITE") shouldBe true
            }

            test("hexproof from white spreads as that variant, not as plain hexproof") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Odric, Lunarch Marshal")
                    .withCardOnBattlefield(1, "Knight of Malice")
                    .withCardOnBattlefield(1, "Savannah Lions")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val lions = game.findPermanent("Savannah Lions")!!
                val odric = game.findPermanent("Odric, Lunarch Marshal")!!

                game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
                game.resolveStack()

                val projected = game.state.projectedState
                withClue("the Lions gained the Knight's hexproof from white") {
                    projected.getKeywords(lions).contains("HEXPROOF_FROM_WHITE") shouldBe true
                }
                withClue("Odric gained it too") {
                    projected.getKeywords(odric).contains("HEXPROOF_FROM_WHITE") shouldBe true
                }
                withClue("hexproof from white is not hexproof, so plain hexproof is not handed out") {
                    projected.hasKeyword(lions, Keyword.HEXPROOF) shouldBe false
                }
                withClue("the Knight's first strike still spreads alongside") {
                    projected.hasKeyword(lions, Keyword.FIRST_STRIKE) shouldBe true
                }
            }
        }
    }
}
