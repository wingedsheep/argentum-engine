package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Joraga Treespeaker (ROE #190) — {G} 1/1 Elf Druid, Level up {1}{G}.
 * LEVEL 1-4 — 1/2, "{T}: Add {G}{G}." LEVEL 5+ — 1/4, Elves you control have "{T}: Add {G}{G}."
 *
 * The level 1-4 mana ability is the Treespeaker's own; at level 5+ it is a group grant that reaches
 * every Elf you control — the Treespeaker included — and nothing that isn't an Elf.
 */
class JoragaTreespeakerScenarioTest : ScenarioTestBase() {
    init {
        val grants = cardRegistry.getCard("Joraga Treespeaker")!!.script.staticAbilities
            .filterIsInstance<ConditionalStaticAbility>()
            .map { it.ability }
            .filterIsInstance<GrantActivatedAbility>()
        val selfManaId = grants[0].ability.id
        val elvesManaId = grants[1].ability.id

        fun board() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Joraga Treespeaker")
            .withCardOnBattlefield(1, "Llanowar Elves")
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardInLibrary(1, "Forest")
            .withCardInLibrary(2, "Forest")
            .withActivePlayer(1)
            .withPriorityPlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.addLevels(id: EntityId, n: Int) {
            state = state.updateEntity(id) { c ->
                val existing = c.get<CountersComponent>() ?: CountersComponent()
                c.with(existing.withAdded(CounterType.LEVEL, n))
            }
        }

        fun TestGame.green() = state.getEntity(player1Id)!!.get<ManaPoolComponent>()?.green ?: 0
        fun TestGame.pt(id: EntityId) = state.projectedState.let { it.getPower(id) to it.getToughness(id) }

        test("level 0 is a 1/1 with no mana ability") {
            val game = board()
            val speaker = game.findPermanent("Joraga Treespeaker")!!

            game.pt(speaker) shouldBe (1 to 1)
            game.execute(ActivateAbility(game.player1Id, speaker, selfManaId)).error.shouldNotBeNull()
        }

        test("level 1 is a 1/2 that taps for {G}{G}, and other Elves get nothing") {
            val game = board()
            val speaker = game.findPermanent("Joraga Treespeaker")!!
            val elves = game.findPermanent("Llanowar Elves")!!
            game.addLevels(speaker, 1)

            game.pt(speaker) shouldBe (1 to 2)
            val result = game.execute(ActivateAbility(game.player1Id, speaker, selfManaId))
            withClue("tap for GG: ${result.error}") { result.error shouldBe null }
            game.green() shouldBe 2
            game.execute(ActivateAbility(game.player1Id, elves, elvesManaId)).error.shouldNotBeNull()
        }

        test("level 5 is a 1/4 and every Elf you control, itself included, taps for {G}{G}") {
            val game = board()
            val speaker = game.findPermanent("Joraga Treespeaker")!!
            val elves = game.findPermanent("Llanowar Elves")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            game.addLevels(speaker, 5)

            game.pt(speaker) shouldBe (1 to 4)
            game.execute(ActivateAbility(game.player1Id, speaker, selfManaId)).error.shouldNotBeNull()

            val fromSpeaker = game.execute(ActivateAbility(game.player1Id, speaker, elvesManaId))
            withClue("treespeaker: ${fromSpeaker.error}") { fromSpeaker.error shouldBe null }
            val fromElves = game.execute(ActivateAbility(game.player1Id, elves, elvesManaId))
            withClue("llanowar elves: ${fromElves.error}") { fromElves.error shouldBe null }
            game.green() shouldBe 4

            game.execute(ActivateAbility(game.player1Id, bears, elvesManaId)).error.shouldNotBeNull()
        }
    }
}
