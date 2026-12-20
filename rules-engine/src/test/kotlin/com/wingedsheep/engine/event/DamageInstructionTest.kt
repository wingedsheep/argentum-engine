package com.wingedsheep.engine.event

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.NumberChosenResponse
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceLifeReductionToZero
import com.wingedsheep.sdk.scripting.TriggerSpec
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * One damage instruction is one simultaneous damage event, however many recipients it hits and
 * however it is authored: adjacent damage steps from the same source are one sentence ("deals 2
 * damage to any target and 3 damage to itself"), and any other step in between opens a new one.
 *
 * So an ability that triggers on the damage triggers once per event (CR 603.2c), counted the way
 * its wording counts; a lifelink source makes one life-gain event per source (CR 702.15b, 702.15e);
 * and every amount is read before any of the damage is dealt.
 */
class DamageInstructionTest : ScenarioTestBase() {

    private val opponents = EffectTarget.PlayerRef(Player.EachOpponent)
    private val you = EffectTarget.PlayerRef(Player.You)

    private fun sorcery(name: String, effect: Effect) = cardRegistry.register(card(name) {
        manaCost = "{0}"; typeLine = "Sorcery"
        spell { this.effect = effect }
    })

    /** An enchantment that does [effect] (gain 1 life) each time [trigger] fires, so life totals count firings. */
    private fun watcher(name: String, trigger: TriggerSpec, effect: Effect = Effects.GainLife(1)) = cardRegistry.register(card(name) {
        manaCost = "{0}"; typeLine = "Enchantment"
        triggeredAbility {
            this.trigger = trigger
            this.effect = effect
        }
    })

    private fun board(vararg permanents: String, spell: String? = null, life: Int = 20, foes: List<String> = emptyList()): TestGame {
        val builder = scenario()
            .withPlayers("Player1", "Player2")
            .withLifeTotal(1, life)
            .withCardInLibrary(1, "Mountain")
            .withCardInLibrary(2, "Mountain")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        permanents.forEach { builder.withCardOnBattlefield(1, it) }
        foes.forEach { builder.withCardOnBattlefield(2, it) }
        spell?.let { builder.withCardInHand(1, it) }
        return builder.build()
    }

    private fun TestGame.cast(spell: String): TestGame {
        castSpell(1, spell).error shouldBe null
        resolveStack()
        return this
    }

    private fun TestGame.pulse(creature: String, target: EntityId): TestGame {
        val source = findPermanent(creature)!!
        val chosen = if (state.getEntity(target)?.get<LifeTotalComponent>() != null) ChosenTarget.Player(target)
        else ChosenTarget.Permanent(target)
        execute(ActivateAbility(player1Id, source, cardRegistry.getCard(creature)!!.activatedAbilities.single().id,
            targets = listOf(chosen))).error shouldBe null
        resolveStack()
        return this
    }

    private fun TestGame.counters(creature: String) = state.getEntity(findPermanent(creature)!!)
        ?.get<CountersComponent>()
        ?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    init {
        // "{T}: This creature deals 2 damage to any target and 3 damage to itself." on bodies that
        // survive it, each watching the damage another way.
        fun pulser(name: String, trigger: TriggerSpec?, vararg keywords: Keyword) =
            cardRegistry.register(card(name) {
                manaCost = "{0}"; typeLine = "Creature — Illusion"; power = 1; toughness = 9
                this.keywords(*keywords)
                activatedAbility {
                    cost = Costs.Tap
                    val victim = target(Targets.Any)
                    effect = Effects.DealDamage(2, victim) then Effects.DealDamage(3, EffectTarget.Self)
                }
                if (trigger != null) triggeredAbility {
                    this.trigger = trigger
                    effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.triggerDamageAmount(), EffectTarget.Self)
                }
            })
        pulser("Plain Pulser", null)
        pulser("Lifelink Pulser", null, Keyword.LIFELINK)
        pulser("Dealt Pulser", Triggers.self.isDealtDamage())
        pulser("Source Pulser", Triggers.self.isDealtDamage(GameObjectFilter.Any))
        pulser("Dealing Pulser", Triggers.self.dealsDamage())
        cardRegistry.register(card("Busy Pulser") {
            manaCost = "{0}"; typeLine = "Creature — Illusion"; power = 1; toughness = 9
            activatedAbility {
                cost = Costs.Tap
                val victim = target(Targets.Any)
                effect = Effects.DealDamage(2, victim) then Effects.DealDamage(3, EffectTarget.Self) then Effects.GainLife(1)
            }
        })

        watcher("Spell Watcher", Triggers.a(GameObjectFilter.InstantOrSorcery.youControl()).dealsDamage())
        watcher("Gain Watcher", Triggers.you.gainsLife(), Effects.LoseLife(1, opponents))
        watcher("Hurt Watcher", Triggers.a(GameObjectFilter.Creature).isDealtDamage())
        watcher("Creature Watcher", Triggers.a(GameObjectFilter.InstantOrSorcery).dealsDamage(Recipient.AnyCreature))
        watcher("Source Watcher", Triggers.a(GameObjectFilter.Any).dealsDamage())

        sorcery("Adjacent Singe", Effects.DealDamage(1, opponents) then Effects.DealDamage(2, opponents))
        sorcery("Interrupted Singe", Effects.DealDamage(1, opponents) then Effects.GainLife(10) then Effects.DealDamage(2, opponents))
        sorcery("Conditional Singe", Effects.DealDamage(1, opponents) then
            Effects.If(Conditions.IsYourTurn, Effects.DealDamage(2, opponents)))
        sorcery("Two Sentence Singe", Effects.Sentences(Effects.DealDamage(1, opponents), Effects.DealDamage(2, opponents)))
        sorcery("Trailing Singe", Effects.DealDamage(1, opponents) then Effects.DealDamage(2, opponents) then Effects.GainLife(3))
        sorcery("Leading Singe", Effects.GainLife(3) then Effects.DealDamage(1, opponents) then Effects.DealDamage(2, opponents))
        sorcery("Self Source Singe", Effects.DealDamage(1, opponents) then
            Effects.DealDamage(2, opponents, damageSource = EffectTarget.Self))
        cardRegistry.register(card("Borrowed Singe") {
            manaCost = "{0}"; typeLine = "Sorcery"
            spell {
                val lender = target(TargetFilter.CreatureYouControl)
                effect = Effects.DealDamage(1, opponents) then Effects.DealDamage(2, opponents, damageSource = lender)
            }
        })
        sorcery("Each Player Singe", Effects.DealDamage(1, EffectTarget.PlayerRef(Player.Each)))
        sorcery("Two Loop Sweep", Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature), Effects.DealDamage(1, EffectTarget.IterationEntity)) then
            Effects.ForEachPlayer(Player.Each, Effects.DealDamage(1, EffectTarget.Controller)))
        sorcery("Two Pass Sweep", Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature), Effects.DealDamage(1, EffectTarget.IterationEntity)) then
            Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature), Effects.DealDamage(1, EffectTarget.IterationEntity)))
        sorcery("Life Mirror", Effects.DealDamage(5, you) then
            Effects.DealDamage(DynamicAmounts.lifeTotal(Player.You), opponents))
        sorcery("Stored Singe", Effects.DealDamage(1, opponents, damageDealtVariable = "dealt") then Effects.DealDamage(2, opponents))
        sorcery("Self Scorch", Effects.DealDamage(4, you) then Effects.DealDamage(2, you))
        cardRegistry.register(card("Third Wind") {
            manaCost = "{0}"; typeLine = "Enchantment"
            replacementEffect(ReplaceLifeReductionToZero(instead = Effects.DrawCards(1)))
        })

        context("a spell's damage, watched by an unrestricted observer") {
            test("adjacent damage steps from the same source are one event") {
                val game = board("Spell Watcher", spell = "Adjacent Singe").cast("Adjacent Singe")
                game.getLifeTotal(2) shouldBe 17
                withClue("one firing") { game.getLifeTotal(1) shouldBe 21 }
            }

            test("a step between two damage steps makes them two events") {
                val game = board("Spell Watcher", spell = "Interrupted Singe").cast("Interrupted Singe")
                game.getLifeTotal(2) shouldBe 17
                withClue("10 from the spell, two firings") { game.getLifeTotal(1) shouldBe 32 }
            }

            test("a second sentence behind a condition is its own event") {
                val game = board("Spell Watcher", spell = "Conditional Singe").cast("Conditional Singe")
                game.getLifeTotal(2) shouldBe 17
                withClue("two firings") { game.getLifeTotal(1) shouldBe 22 }
            }

            test("two printed sentences are two events") {
                val game = board("Spell Watcher", spell = "Two Sentence Singe").cast("Two Sentence Singe")
                game.getLifeTotal(2) shouldBe 17
                withClue("two firings") { game.getLifeTotal(1) shouldBe 22 }
            }

            test("an instruction followed by another step is one event, and the step runs once") {
                val game = board("Spell Watcher", spell = "Trailing Singe").cast("Trailing Singe")
                game.getLifeTotal(2) shouldBe 17
                withClue("3 from the spell, one firing") { game.getLifeTotal(1) shouldBe 24 }
            }

            test("an instruction after another step is one event") {
                val game = board("Spell Watcher", spell = "Leading Singe").cast("Leading Singe")
                game.getLifeTotal(2) shouldBe 17
                withClue("3 from the spell, one firing") { game.getLifeTotal(1) shouldBe 24 }
            }

            test("naming the spell itself as the source is the same source") {
                val game = board("Spell Watcher", spell = "Self Source Singe").cast("Self Source Singe")
                game.getLifeTotal(2) shouldBe 17
                withClue("one firing") { game.getLifeTotal(1) shouldBe 21 }
            }

            test("damage from a different source is a different event") {
                val game = board("Source Watcher", "Hill Giant", spell = "Borrowed Singe")
                game.castSpell(1, "Borrowed Singe", game.findPermanent("Hill Giant")!!).error shouldBe null
                game.resolveStack()
                game.getLifeTotal(2) shouldBe 17
                withClue("one firing per source") { game.getLifeTotal(1) shouldBe 22 }
            }

            test("one damage effect hitting several players is one event") {
                val game = board("Spell Watcher", spell = "Each Player Singe").cast("Each Player Singe")
                game.getLifeTotal(2) shouldBe 19
                withClue("dealt 1, one firing") { game.getLifeTotal(1) shouldBe 20 }
            }

            test("a damage step that stores what it dealt stands alone") {
                val game = board("Spell Watcher", spell = "Stored Singe").cast("Stored Singe")
                game.getLifeTotal(2) shouldBe 17
                game.getLifeTotal(1) shouldBe 22
            }
        }

        context("2 damage to any target and 3 damage to itself") {
            test("a creature that hits itself with both halves is dealt 5 damage once") {
                val game = board("Dealt Pulser")
                game.pulse("Dealt Pulser", game.findPermanent("Dealt Pulser")!!)
                withClue("one trigger for the total") { game.counters("Dealt Pulser") shouldBe 5 }
                game.state.getEntity(game.findPermanent("Dealt Pulser")!!)?.get<DamageComponent>()?.amount shouldBe 5
            }

            test("that is one firing, not two") {
                val game = board("Hurt Watcher", "Plain Pulser")
                game.pulse("Plain Pulser", game.findPermanent("Plain Pulser")!!)
                game.getLifeTotal(1) shouldBe 21
            }

            test("two damaged creatures are one firing each") {
                val game = board("Hurt Watcher", "Plain Pulser", foes = listOf("Hill Giant"))
                game.pulse("Plain Pulser", game.findPermanent("Hill Giant")!!)
                game.getLifeTotal(1) shouldBe 22
            }

            test("\"whenever a source deals damage to this\" counts its one source once") {
                val game = board("Source Pulser")
                game.pulse("Source Pulser", game.findPermanent("Source Pulser")!!)
                game.counters("Source Pulser") shouldBe 5
            }

            test("\"whenever this deals damage\" triggers once with the total across recipients") {
                val game = board("Dealing Pulser")
                game.pulse("Dealing Pulser", game.player2Id)
                game.getLifeTotal(2) shouldBe 18
                game.counters("Dealing Pulser") shouldBe 5
            }

            test("a lifelink source gains life once") {
                val game = board("Gain Watcher", "Lifelink Pulser")
                game.pulse("Lifelink Pulser", game.player2Id)
                game.getLifeTotal(1) shouldBe 25
                withClue("2 damage and one firing") { game.getLifeTotal(2) shouldBe 17 }
            }
        }

        context("sweeps") {
            test("each creature and each player is one event across both loops") {
                val game = board("Spell Watcher", spell = "Two Loop Sweep", foes = listOf("Hill Giant")).cast("Two Loop Sweep")
                withClue("dealt 1, one firing") { game.getLifeTotal(1) shouldBe 20 }
            }

            test("a creature hit by both loops is dealt damage once") {
                val game = board("Hurt Watcher", spell = "Two Pass Sweep", foes = listOf("Hill Giant")).cast("Two Pass Sweep")
                game.getLifeTotal(1) shouldBe 21
            }

            test("a recipient-restricted trigger still fires for each recipient") {
                val game = board("Creature Watcher", spell = "Two Pass Sweep", foes = listOf("Hill Giant", "Hill Giant")).cast("Two Pass Sweep")
                game.getLifeTotal(1) shouldBe 22
            }
        }

        context("the event is dealt as a whole") {
            test("every amount is read before any of the damage") {
                val game = board(spell = "Life Mirror", life = 12).cast("Life Mirror")
                game.getLifeTotal(1) shouldBe 7
                game.getLifeTotal(2) shouldBe 8
            }

            test("a life-reduction replacement replaces the whole event's loss") {
                val game = board("Third Wind", spell = "Self Scorch", life = 5).cast("Self Scorch")
                withClue("4 then 2 would leave it at 1 if the halves were separate") { game.getLifeTotal(1) shouldBe 5 }
                game.handSize(1) shouldBe 1
            }

            test("a shield shared by two recipients is divided once, over both halves") {
                val game = board("Plain Pulser", foes = listOf("Hill Giant"))
                val pulser = game.findPermanent("Plain Pulser")!!
                val giant = game.findPermanent("Hill Giant")!!
                game.state = game.state.addFloatingEffect(Layer.ABILITY, SerializableModification.PreventNextDamage(2),
                    setOf(pulser, giant), Duration.EndOfTurn, EffectContext(pulser, game.player1Id))
                game.pulse("Plain Pulser", giant)
                withClue("nothing is dealt while the choice is open") {
                    game.state.getEntity(pulser)?.get<DamageComponent>() shouldBe null
                    game.state.getEntity(giant)?.get<DamageComponent>() shouldBe null
                }
                while (game.getPendingDecision() != null) {
                    val choice = game.getPendingDecision().shouldBeInstanceOf<ChooseNumberDecision>()
                    game.submitDecision(NumberChosenResponse(choice.id, choice.minValue)).error shouldBe null
                }
                val onPulser = game.state.getEntity(pulser)?.get<DamageComponent>().shouldNotBeNull().amount
                val onGiant = game.state.getEntity(giant)?.get<DamageComponent>()?.amount ?: 0
                withClue("5 damage less the 2 prevented, once") { onPulser + onGiant shouldBe 3 }
            }

            test("a step after the instruction runs once when the instruction pauses for a choice") {
                val game = board("Busy Pulser", foes = listOf("Hill Giant"))
                val pulser = game.findPermanent("Busy Pulser")!!
                val giant = game.findPermanent("Hill Giant")!!
                game.state = game.state.addFloatingEffect(Layer.ABILITY, SerializableModification.PreventNextDamage(2),
                    setOf(pulser, giant), Duration.EndOfTurn, EffectContext(pulser, game.player1Id))
                game.pulse("Busy Pulser", giant)
                game.getLifeTotal(1) shouldBe 20
                while (game.getPendingDecision() != null) {
                    val choice = game.getPendingDecision().shouldBeInstanceOf<ChooseNumberDecision>()
                    game.submitDecision(NumberChosenResponse(choice.id, choice.minValue)).error shouldBe null
                }
                game.resolveStack()
                val onPulser = game.state.getEntity(pulser)?.get<DamageComponent>()?.amount ?: 0
                val onGiant = game.state.getEntity(giant)?.get<DamageComponent>()?.amount ?: 0
                withClue("5 damage less the 2 prevented, once") { onPulser + onGiant shouldBe 3 }
                withClue("the gain after the instruction, once") { game.getLifeTotal(1) shouldBe 21 }
            }
        }
    }
}
