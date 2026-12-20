package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "As this enters, …" ([OnEnterRun]) on a token, and on a land played as a copy.
 *
 * A token that's a copy of a card has that card's clause, and the clause takes effect as the token
 * enters (CR 707.5). Pins: it runs exactly once and beside the enters trigger; tokens created
 * together can't be chosen by one another's clauses (CR 614.13a); a clause that reads the token's own
 * "as this enters, choose …" runs after that choice, once per token of an interrupted batch; a token
 * minted straight from a card runs it too, also when devour asked first; a token with no abilities
 * doesn't (CR 614.12).
 */
class TokensRunAsEntersTest : ScenarioTestBase() {

    /** Gains life as it enters, and again when it enters. */
    private val blesser = card("Token Blesser") {
        manaCost = "{W}"; typeLine = "Creature — Cleric"; power = 1; toughness = 1
        replacementEffect(OnEnterRun(Effects.GainLife(3)))
        triggeredAbility { trigger = Triggers.self.enters(); effect = Effects.GainLife(10) }
    }

    private val eater = card("Token Eater") {
        manaCost = "{R}"; typeLine = "Creature — Demon"; power = 1; toughness = 1
        replacementEffect(OnEnterRun(Effects.Pipeline {
            val permanents = gather(GameObjectFilter.Creature, player = Player.You, excludeSelf = true)
            val eaten = chooseAnyNumber(from = permanents, prompt = "Sacrifice any number")
            sacrifice(eaten)
            run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE,
                DynamicAmounts.distinctEntitiesIn(eaten), EffectTarget.Self))
        }))
    }

    private val silence = card("Token Silence") {
        manaCost = "{W}"; typeLine = "Enchantment"
        staticAbility { ability = LoseAllAbilities(filter = GroupFilter(GameObjectFilter.Creature)) }
    }

    private val worldEnchantment = card("Token World") {
        manaCost = "{W}"; typeLine = "World Enchantment"
    }

    private val colossus = card("Token Colossus") {
        manaCost = "{97}"; typeLine = "Creature — Golem"; power = 1; toughness = 1
        replacementEffect(OnEnterRun(Effects.GainLife(3)))
    }
    private val devourer = card("Token Devourer") {
        manaCost = "{96}"; typeLine = "Creature — Beast"; power = 1; toughness = 1
        replacementEffect(EntersWithDevour(multiplier = 1))
        replacementEffect(OnEnterRun(Effects.GainLife(3)))
    }

    private fun copier(name: String, count: Int) = card(name) {
        manaCost = "{G}"; typeLine = "Sorcery"
        spell {
            val permanent = target(TargetFilter.Permanent)
            effect = Effects.CreateTokenCopyOfTarget(permanent, count = count)
        }
    }

    private val chosenCopier = card("Token Populate") {
        manaCost = "{G}"; typeLine = "Sorcery"
        spell { effect = Effects.CreateTokenCopyOfChosenPermanent(GameObjectFilter.Creature) }
    }

    private fun minter(name: String, manaValue: Int) = card(name) {
        manaCost = "{G}"; typeLine = "Sorcery"
        spell { effect = Effects.CreateRandomCreatureTokenWithManaValue(DynamicAmount.Fixed(manaValue)) }
    }

    private fun board(spell: String) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardInHand(1, spell)
        .withLandsOnBattlefield(1, "Forest", 1)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    private fun TestGame.copy(spell: String, of: EntityId) {
        castSpell(1, spell, of).error shouldBe null
        resolveStack()
    }
    private fun TestGame.eligibleForMinting(name: String) = apply {
        state = state.copy(format = Format.MomirBasic(eligibleCreatureNames = listOf(name)))
    }
    private fun TestGame.tokens() = state.getBattlefield().filter { state.getEntity(it)!!.has<TokenComponent>() }
    private fun TestGame.options() = state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().options
    private fun TestGame.counters(id: EntityId) =
        state.getEntity(id)!!.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    init {
        listOf(chosenCopier, blesser, eater, silence, worldEnchantment, colossus, devourer, copier("Token Copier", 1),
            copier("Token Double Copier", 2), minter("Token Minter", 97), minter("Token Devour Minter", 96))
            .forEach(cardRegistry::register)

        test("a token copy runs the copied card's clause once, and its enters trigger still fires") {
            val game = board("Token Copier").withCardOnBattlefield(1, "Token Blesser").build()
            game.copy("Token Copier", game.findPermanent("Token Blesser")!!)
            game.tokens() shouldHaveSize 1
            game.getLifeTotal(1) shouldBe 33
        }

        test("each of two tokens created together runs it") {
            val game = board("Token Double Copier").withCardOnBattlefield(1, "Token Blesser").build()
            game.copy("Token Double Copier", game.findPermanent("Token Blesser")!!)
            game.tokens() shouldHaveSize 2
            game.getLifeTotal(1) shouldBe 46
        }

        test("tokens created together can't be chosen by each other's clauses") {
            val game = board("Token Double Copier").withCardOnBattlefield(1, "Token Eater")
                .withCardOnBattlefield(1, "Grizzly Bears").build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val original = game.findPermanent("Token Eater")!!
            game.copy("Token Double Copier", original)
            val (first, second) = game.tokens().also { it shouldHaveSize 2 }
            game.state.pendingDecision!!.context.sourceId shouldBe first
            game.options() shouldContainExactlyInAnyOrder listOf(bears, original)
            game.selectCards(listOf(bears)).error shouldBe null
            withClue("the second token's own question, after the first token's is answered") {
                game.state.pendingDecision!!.context.sourceId shouldBe second
                game.options() shouldContainExactlyInAnyOrder listOf(original)
            }
            game.selectCards(listOf(original)).error shouldBe null
            game.counters(first) shouldBe 1
            game.counters(second) shouldBe 1
            game.hasPendingDecision() shouldBe false
        }

        test("a token copying a permanent its controller chose among several runs it") {
            val game = board("Token Populate").withCardOnBattlefield(1, "Token Blesser")
                .withCardOnBattlefield(1, "Grizzly Bears").build()
            game.castSpell(1, "Token Populate").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(game.findPermanent("Token Blesser")!!)).error shouldBe null
            game.resolveStack()
            game.tokens() shouldHaveSize 1
            game.getLifeTotal(1) shouldBe 33
        }

        test("a token with no abilities has no clause to run") {
            val game = board("Token Copier").withCardOnBattlefield(1, "Token Blesser")
                .withCardOnBattlefield(2, "Token Silence").build()
            game.copy("Token Copier", game.findPermanent("Token Blesser")!!)
            game.tokens() shouldHaveSize 1
            game.getLifeTotal(1) shouldBe 20
        }

        test("token copies of Grifter's Blade each choose a creature, then enter attached to it") {
            val game = board("Token Double Copier").withCardOnBattlefield(1, "Grifter's Blade")
                .withCardOnBattlefield(1, "Grizzly Bears").withCardOnBattlefield(1, "Hill Giant").build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.copy("Token Double Copier", game.findPermanent("Grifter's Blade")!!)
            game.options() shouldContainExactlyInAnyOrder listOf(bears, giant)
            game.selectCards(listOf(bears)).error shouldBe null
            game.selectCards(listOf(giant)).error shouldBe null
            game.hasPendingDecision() shouldBe false
            game.tokens().map { game.state.getEntity(it)!!.get<AttachedToComponent>()?.targetId } shouldContainExactlyInAnyOrder
                listOf(bears, giant)
        }

        test("a token minted straight from a card runs it") {
            val game = board("Token Minter").build().eligibleForMinting("Token Colossus")
            game.castSpell(1, "Token Minter").error shouldBe null
            game.resolveStack()
            game.tokens() shouldHaveSize 1
            game.getLifeTotal(1) shouldBe 23
        }

        test("a minted devour token runs it after the devour question") {
            val game = board("Token Devour Minter").withCardOnBattlefield(1, "Grizzly Bears").build()
                .eligibleForMinting("Token Devourer")
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Token Devour Minter").error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 20
            game.selectCards(listOf(bears)).error shouldBe null
            game.counters(game.tokens().single()) shouldBe 1
            game.getLifeTotal(1) shouldBe 23
        }

        test("two world tokens created together tie, so the world rule takes every one (CR 704.5k)") {
            val game = board("Token Double Copier").withCardOnBattlefield(1, "Token World").build()
            game.copy("Token Double Copier", game.findPermanent("Token World")!!)
            game.isOnBattlefield("Token World") shouldBe false
        }

        test("a land played as a copy of a reveal land asks for the reveal") {
            fun vesuva(block: ScenarioBuilder.() -> Unit) = scenario().withPlayers("Player", "Opponent")
                .withCardInHand(1, "Vesuva").withCardOnBattlefield(2, "Murmuring Bosk").apply(block)
                .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
            val game = vesuva { withCardInHand(1, "Dauntless Dourbark") }
            val land = game.findCardsInHand(1, "Vesuva").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            game.selectCards(listOf(game.findPermanent("Murmuring Bosk")!!)).error shouldBe null
            withClue("the copied land's own clause") {
                game.options() shouldContainExactlyInAnyOrder game.findCardsInHand(1, "Dauntless Dourbark")
            }
        }

        test("a permanent returned by Dimensional Breach runs it, and its enters trigger fires") {
            val game = scenario().withPlayers("Player", "Opponent")
                .withCardInHand(1, "Dimensional Breach").withLandsOnBattlefield(1, "Plains", 7)
                .withCardOnBattlefield(2, "Token Blesser").withCardInLibrary(1, "Plains").withCardInLibrary(2, "Plains")
                .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
            game.castSpell(1, "Dimensional Breach").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Token Blesser") shouldBe false
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isOnBattlefield("Token Blesser") shouldBe true
            game.getLifeTotal(2) shouldBe 33
        }
    }
}
