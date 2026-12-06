package com.wingedsheep.engine.mechanics.combat

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.RemoveKeywordStatic
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * "Can't be blocked this turn" set by a resolved spell is a rules effect, not a granted ability.
 *
 * Distortion Strike's ruling (2010-06-15): it "doesn't grant an ability to the targeted creature.
 * Rather, it affects the game rules … The creature can't be blocked even if it loses all
 * abilities." So whichever of the two effects is newer, a "loses all abilities" effect leaves the
 * evasion in place — for the targeted form (`GrantKeyword(CANT_BE_BLOCKED)`) and the group form
 * (`CantBeBlockedGroup`) alike. A creature's own printed "can't be blocked" *is* an ability, and
 * losing all abilities still takes it away.
 */
class CantBeBlockedRuleEffectTest : ScenarioTestBase() {

    private val slip = card("Test Slip Through") {
        manaCost = "{U}"
        typeLine = "Instant"
        oracleText = "Target creature can't be blocked this turn."
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, creature)
        }
    }

    private val massSlip = card("Test Mass Slip") {
        manaCost = "{U}"
        typeLine = "Instant"
        oracleText = "Creatures you control can't be blocked this turn."
        spell {
            effect = Effects.CantBeBlockedGroup(GroupFilter.AllCreaturesYouControl)
        }
    }

    private val blank = card("Test Blank") {
        manaCost = "{U}"
        typeLine = "Instant"
        oracleText = "Target creature loses all abilities until end of turn."
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.RemoveAllAbilities(creature)
        }
    }

    private val grounding = card("Test Grounding Field") {
        manaCost = "{2}{W}"
        typeLine = "Enchantment"
        oracleText = "Creatures lose \"can't be blocked\" and can't have or gain it."
        staticAbility {
            ability = RemoveKeywordStatic(AbilityFlag.CANT_BE_BLOCKED.name, GroupFilter.AllCreatures, cantHaveOrGain = true)
        }
    }

    private val bruiser = card("Test Bruiser") {
        manaCost = "{1}{G}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
    }

    private val phantom = card("Test Phantom") {
        manaCost = "{1}{U}"
        typeLine = "Creature — Spirit"
        power = 1
        toughness = 1
        oracleText = "This creature can't be blocked."
        flags(AbilityFlag.CANT_BE_BLOCKED)
    }

    private val guard = card("Test Guard") {
        manaCost = "{1}{W}"
        typeLine = "Creature — Soldier"
        power = 0
        toughness = 4
    }

    init {
        cardRegistry.register(listOf(slip, massSlip, blank, grounding, bruiser, phantom, guard))

        fun board(attacker: String = "Test Bruiser") = scenario()
            .withPlayers("Player", "Opponent")
            .withCardInHand(1, "Test Slip Through")
            .withCardInHand(1, "Test Mass Slip")
            .withCardInHand(1, "Test Blank")
            .withLandsOnBattlefield(1, "Island", 3)
            .withCardOnBattlefield(1, attacker, summoningSickness = false)
            .withCardOnBattlefield(2, "Test Guard")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.cast(name: String, target: String? = null) {
            val targetId = target?.let { findPermanent(it)!! }
            (if (targetId == null) castSpell(1, name) else castSpell(1, name, targetId)).error shouldBe null
            resolveStack()
        }

        fun TestGame.unblockable(name: String) =
            state.projectedState.hasKeyword(findPermanent(name)!!, AbilityFlag.CANT_BE_BLOCKED)

        fun TestGame.guardCantBlock(name: String) {
            advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            declareAttackers(mapOf(name to 2)).error shouldBe null
            advanceToPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            withClue("the Guard can't block $name") {
                declareBlockers(mapOf("Test Guard" to listOf(name))).error shouldNotBe null
            }
        }

        test("targeted: losing all abilities afterwards doesn't make it blockable") {
            val game = board()
            game.cast("Test Slip Through", "Test Bruiser")
            game.cast("Test Blank", "Test Bruiser")
            game.unblockable("Test Bruiser") shouldBe true
            game.guardCantBlock("Test Bruiser")
        }

        test("targeted: losing all abilities first doesn't stop it either") {
            val game = board()
            game.cast("Test Blank", "Test Bruiser")
            game.cast("Test Slip Through", "Test Bruiser")
            game.unblockable("Test Bruiser") shouldBe true
            game.guardCantBlock("Test Bruiser")
        }

        test("a \"can't have or gain\" prohibition doesn't stop it — it grants no ability") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Test Slip Through")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardOnBattlefield(1, "Test Bruiser", summoningSickness = false)
                .withCardOnBattlefield(2, "Test Grounding Field")
                .withCardOnBattlefield(2, "Test Guard")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.cast("Test Slip Through", "Test Bruiser")
            game.unblockable("Test Bruiser") shouldBe true
            game.guardCantBlock("Test Bruiser")
        }

        test("group: losing all abilities afterwards doesn't make a covered creature blockable") {
            val game = board()
            game.cast("Test Mass Slip")
            game.cast("Test Blank", "Test Bruiser")
            game.unblockable("Test Bruiser") shouldBe true
            game.guardCantBlock("Test Bruiser")
        }

        test("a creature's own printed \"can't be blocked\" is an ability, and losing all abilities removes it") {
            val game = board(attacker = "Test Phantom")
            game.unblockable("Test Phantom") shouldBe true
            game.cast("Test Blank", "Test Phantom")
            game.unblockable("Test Phantom") shouldBe false
        }

        test("the targeted rules effect ends with the turn") {
            val game = board()
            game.cast("Test Slip Through", "Test Bruiser")
            game.unblockable("Test Bruiser") shouldBe true
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.unblockable("Test Bruiser") shouldBe false
        }
    }
}
