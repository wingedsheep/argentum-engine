package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.lrw.cards.StreambedAquitects
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * CR 305.7: an effect that sets a land's subtype to a basic land type makes it lose the abilities
 * generated from its rules text — not abilities other effects grant it, whatever their timestamps.
 * Covers the static group form (Blood Moon), the floating form ("target land becomes an Island
 * until end of turn", Streambed Aquitects); Spreading Seas covers the Aura form in its own test.
 */
class LandTypeSettingKeepsGrantedAbilitiesScenarioTest : ScenarioTestBase() {

    private val landWarden = card("Test Land Warden") {
        manaCost = "{2}"
        typeLine = "Artifact"
        oracleText = "Lands you control have indestructible."
        staticAbility {
            ability = GrantKeyword(Keyword.INDESTRUCTIBLE.name, GroupFilter(GameObjectFilter.Land.youControl()))
        }
    }

    private val shroudedLand = card("Test Shrouded Wastes") {
        typeLine = "Land"
        oracleText = "Shroud"
        keywords(Keyword.SHROUD)
    }

    init {
        cardRegistry.register(landWarden)
        cardRegistry.register(shroudedLand)

        test("Blood Moon entering after a keyword grant leaves the granted keyword and strips the printed one") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Test Land Warden")
                .withCardOnBattlefield(1, "Test Shrouded Wastes")
                .withCardOnBattlefield(1, "Blood Moon")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val wastes = game.findPermanent("Test Shrouded Wastes")!!
            val projected = game.state.projectedState
            projected.getSubtypes(wastes) shouldBe setOf("Mountain")
            withClue("the printed shroud is rules text and goes") {
                projected.hasKeyword(wastes, Keyword.SHROUD) shouldBe false
            }
            withClue("the Warden's indestructible is granted by another effect and stays") {
                projected.hasKeyword(wastes, Keyword.INDESTRUCTIBLE) shouldBe true
            }
        }

        test("target land becomes an Island until end of turn keeps abilities granted before it") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Streambed Aquitects")
                .withCardOnBattlefield(2, "Test Land Warden")
                .withCardOnBattlefield(2, "Treetop Village")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val aquitects = game.findPermanent("Streambed Aquitects")!!
            val village = game.findPermanent("Treetop Village")!!
            val becomeIsland = StreambedAquitects.activatedAbilities[1].id

            game.execute(
                ActivateAbility(game.player1Id, aquitects, becomeIsland, targets = listOf(ChosenTarget.Permanent(village)))
            ).error shouldBe null
            game.resolveStack()

            val projected = game.state.projectedState
            projected.getSubtypes(village) shouldBe setOf("Island")
            withClue("Treetop Village's printed abilities are gone") {
                projected.hasLostAllAbilities(village) shouldBe true
            }
            withClue("the Warden's indestructible survives") {
                projected.hasKeyword(village, Keyword.INDESTRUCTIBLE) shouldBe true
            }
        }
    }
}
