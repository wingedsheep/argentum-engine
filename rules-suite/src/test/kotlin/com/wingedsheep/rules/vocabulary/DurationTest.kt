package com.wingedsheep.rules.vocabulary

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** What each "for as long as ..." and "until ..." means, by how long a creature keeps +1/+1. */
class DurationTest : RulesTest({

    /** [source] is what grants the bonus and [bear], an opponent's 1/1, is what gets it. */
    class Bonus(val game: Game, val source: Obj, val bear: Obj)

    /**
     * An artifact of yours gives an opponent's creature +1/+1 for [duration], after [before] has set
     * the scene. The bonus must survive [holds], and be gone after [ends].
     */
    fun Section.bonus(
        words: String,
        duration: Duration,
        cr: String = "611.2a",
        type: String = "Artifact",
        before: Game.(Bonus) -> Unit = {},
        holds: Game.(Bonus) -> Unit = {},
        ends: Game.(Bonus) -> Unit,
    ) = rule(cr, words) {
        val source = you.controls(permanent(type) {
            if (type.endsWith("Equipment")) equipAbility("{0}")
            activatedAbility {
                cost = Costs.Free
                val creature = target(TargetFilter.Creature)
                effect = Effects.ModifyStats(1, 1, creature, duration)
            }
        })
        val scene = Bonus(this, source, opponent.controls(creature(1, 1)))
        before(scene)
        you.activates(source, scene.bear, index = source.printed.activatedAbilities.indexOfFirst { !it.isEquipAbility })
        resolve()
        scene.bear.power shouldBe 2
        holds(scene)
        scene.bear.power shouldBe 2
        ends(scene)
        scene.bear.power shouldBe 1
    }

    val blink = targeting(TargetFilter.Permanent) { Effects.Move(it, Zone.EXILE) then Effects.Move(it, Zone.BATTLEFIELD) }
    fun Game.untap(obj: Obj) = you.does(obj) { Effects.Untap(it) }
    fun Game.givesAway(obj: Obj) = you.does(obj, opponent) { it, player -> Effects.GiveControl(it, player) }

    section("Until a point in the turn") {
        bonus("until end of combat", Duration.EndOfCombat, holds = { advanceTo(Step.BEGIN_COMBAT) }, ends = { advanceTo(Step.POSTCOMBAT_MAIN) })
        bonus("until the next end step", Duration.UntilNextEndStep, holds = { advanceTo(Step.POSTCOMBAT_MAIN) }, ends = { advanceTo(Step.END) })
        bonus("this turn and next turn", Duration.EndOfNextTurn, holds = { advanceTo(Step.END, opponent) }, ends = { advanceTo(Step.UPKEEP, you) })
        bonus("until the end of your next turn", Duration.EndOfYourNextTurn, holds = { advanceTo(Step.UPKEEP, opponent); advanceTo(Step.END, you) },
            ends = { advanceTo(Step.UPKEEP, opponent) })
        bonus("until your next upkeep", Duration.UntilYourNextUpkeep, holds = { advanceTo(Step.END, opponent) }, ends = { advanceTo(Step.UPKEEP, you) })
        bonus("until the end of your next upkeep", Duration.EndOfYourNextUpkeep, holds = { advanceTo(Step.UPKEEP, you) }, ends = { advanceTo(Step.DRAW, you) })
        bonus("until the end of its controller's next turn", Duration.EndOfAffectedControllersNextTurn,
            holds = { advanceTo(Step.END, opponent) }, ends = { advanceTo(Step.UPKEEP, you) })
        bonus("through its controller's next untap step", Duration.UntilAfterAffectedControllersNextUntap(),
            holds = { advanceTo(Step.END) }, ends = { advanceTo(Step.UPKEEP, opponent) })
    }

    section("For as long as it, the one affected") {
        bonus("is enchanted", Duration.WhileAffectedEnchanted, "611.2b",
            before = { you.resolves(aura(), it.bear) },
            holds = { advanceTo(Step.UPKEEP, opponent) },
            ends = { scene -> you.does(battlefield.single { "Aura" in it.subtypes }) { Effects.Destroy(it) } })
        bonus("is enchanted, by a creature that became an Aura", Duration.WhileAffectedEnchanted, "611.2b",
            before = { scene ->
                val licid = you.controls(creature(1, 1) { activatedAbility {
                    cost = Costs.Free
                    val host = target(TargetFilter.Creature)
                    effect = Effects.BecomeAura(Filter.Creature, host, endCost = ManaCost.parse("{1}"))
                } })
                you.activates(licid, scene.bear)
                resolve()
            },
            holds = { advanceTo(Step.UPKEEP, opponent) },
            ends = { scene -> you.does(battlefield.single { "Aura" in it.subtypes }) { Effects.Destroy(it) } })
        bonus("has a counter on it", Duration.WhileAffectedHasCounter(CounterType.CHARGE), "611.2b",
            before = { it.bear.withCounters(CounterType.CHARGE, 1) },
            holds = { advanceTo(Step.UPKEEP, opponent) },
            ends = { scene -> you.does(scene.bear) { Effects.RemoveCounters(CounterType.CHARGE, 1, it) } })
        bonus("remains tapped", Duration.WhileAffectedTapped, "611.2b",
            before = { scene -> you.does(scene.bear) { Effects.Tap(it) } },
            holds = { advanceTo(Step.END) },
            ends = { advanceTo(Step.UPKEEP, opponent) })
        rule("611.2b", "stays under your control") {
            val bear = you.controls(creature(1, 1))
            you.does(bear) { Effects.ModifyStats(1, 1, it, Duration.WhileControlledByController) }
            advanceTo(Step.UPKEEP, opponent)
            bear.power shouldBe 2
            givesAway(bear)
            bear.power shouldBe 1
        }
        rule("611.2b", "stays under the control of the player you gave it to, goaded by you") {
            val bear = you.controls(creature(1, 1))
            fun goaded() = count(DynamicAmounts.battlefield(Player.Each, Filter.Creature.goaded()).count())
            you.does(bear, opponent) { it, player ->
                Effects.GiveControl(it, player) then
                    Effects.GrantStaticAbility(Goaded(Group.source()), it, Duration.WhileControlledByController, gainsAbility = false)
            }
            advanceTo(Step.UPKEEP, opponent)
            goaded() shouldBe 1
            you.does(bear) { Effects.GainControl(it) }
            goaded() shouldBe 0
        }
        rule("611.2b", "stays attached to the permanent that affected it") {
            val bear = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.Free
                    val worn = target(TargetFilter.Artifact)
                    effect = Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, worn, Duration.WhileAffectedAttachedToSource)
                }
            })
            val sword = you.controls(equipment())
            you.activates(sword, bear)
            resolve()
            you.activates(bear, sword)
            resolve()
            (sword has Keyword.INDESTRUCTIBLE) shouldBe true
            you.activates(sword, you.controls(creature(1, 1)))
            resolve()
            (sword has Keyword.INDESTRUCTIBLE) shouldBe false
        }
    }

    section("For as long as the source") {
        bonus("remains on the battlefield", Duration.WhileSourceOnBattlefield(), "611.2b",
            holds = { givesAway(it.source); advanceTo(Step.UPKEEP, opponent) },
            ends = { scene -> you.does(scene.source) { Effects.Destroy(it) } })
        rule("611.2b", "remains on the battlefield, and not once it has come back as a new object") {
            val guard = creature(1, 1) { triggeredAbility {
                trigger = Triggers.self.enters()
                val it = target(TargetFilter.Creature)
                effect = Effects.GrantKeyword(Keyword.FLYING, it, Duration.WhileSourceOnBattlefield())
            } }
            val (first, second) = List(2) { you.controls(creature(2, 2)) }
            val source = you.casts(guard)
            resolveTop()
            chooseTargets(first)
            // Gone and back before the first trigger resolves: that one does nothing.
            you.casts(blink, source)
            resolveTop()
            chooseTargets(second)
            resolve()
            (first has Keyword.FLYING) to (second has Keyword.FLYING) shouldBe (false to true)
            // Gone and back afterwards: the effect it had is over.
            you.casts(blink, source)
            resolveTop()
            chooseTargets(first)
            resolve()
            (first has Keyword.FLYING) to (second has Keyword.FLYING) shouldBe (true to false)
        }
        bonus("is under your control", Duration.WhileYouControlSource(), "611.2b",
            holds = { advanceTo(Step.UPKEEP, opponent) },
            ends = { givesAway(it.source) })
        listOf<Pair<String, Game.(Obj) -> Unit>>(
            "changes hands" to { givesAway(it) },
            "is destroyed" to { giver -> you.does(giver) { Effects.Destroy(it) } },
            "leaves and returns at once" to { giver -> you.does(giver) { Effects.Move(it, Zone.EXILE) then Effects.Move(it, Zone.BATTLEFIELD) } },
        ).forEach { (words, ends) ->
            rule("611.2b", "is under your control: what it made another creature have or be stops as it $words") {
                val whileControlled = Duration.WhileYouControlSource()
                val giver = you.controls(artifact {
                    activatedAbility {
                        cost = Costs.Free
                        val creature = target(TargetFilter.Creature)
                        effect = Effects.Composite(listOf(
                            Effects.GrantStaticAbility(ModifyStats(1, 1, Group.source()), creature, whileControlled),
                            Effects.GrantStaticAbility(Goaded(Group.source()), creature, whileControlled, gainsAbility = false),
                            Effects.GrantTriggeredAbility(
                                grantedTriggeredAbility { trigger = Triggers.self.becomesTapped(); effect = gainLife() }, creature, whileControlled
                            ),
                        ))
                    }
                })
                val bear = opponent.controls(creature(1, 1))
                fun goaded() = count(DynamicAmounts.battlefield(Player.Each, Filter.Creature.goaded()).count())
                fun taps() { you.does(bear) { Effects.Tap(it) }; untap(bear) }
                you.activates(giver, bear)
                resolve()
                taps()
                Triple(bear.power, goaded(), opponent.life) shouldBe Triple(2, 1, 21)
                ends(giver)
                taps()
                Triple(bear.power, goaded(), opponent.life) shouldBe Triple(1, 0, 21)
            }
        }
        /** An artifact of yours that does [effect] to a target creature, in response to which it is blinked if [blinked]. */
        fun Game.uses(creature: Obj, blinked: Boolean = false, effect: (EffectTarget) -> Effect): Obj {
            val source = you.controls(artifact { activatedAbility { cost = Costs.Free; this.effect = effect(target(TargetFilter.Creature)) } })
            you.activates(source, creature)
            if (blinked) you.casts(blink, source)
            resolve()
            return source
        }
        rule("611.2b", "is under your control: nothing begins once it has left, even if it is back") {
            val bear = opponent.controls(creature(1, 1))
            uses(bear, blinked = true) { Effects.GrantStaticAbility(ModifyStats(1, 1, Group.source()), it, Duration.WhileYouControlSource()) }
            bear.power shouldBe 1
            uses(bear, blinked = true) { Effects.GainControl(it, Duration.WhileYouControlSource()) }
            bear.controller shouldBe opponent
        }
        rule("611.2b", "is under your control: what it took goes back though it returns at once") {
            val bear = opponent.controls(creature(1, 1))
            val thief = uses(bear) { Effects.GainControl(it, Duration.WhileYouControlSource()) }
            bear.controller shouldBe you
            you.resolves(blink, thief)
            bear.controller shouldBe opponent
        }
        rule("611.2b", "is under your control: a bonus it gave a group is gone for the rest of the spell that gives it away") {
            val bears = List(2) { opponent.controls(creature(1, 1)) }
            val giver = uses(bears[0]) {
                Effects.GrantStaticAbility(ModifyStats(1, 1, Group(Filter.Creature.youControl())), it, Duration.WhileYouControlSource())
            }
            bears.map { it.power } shouldBe listOf(2, 2)
            you.does(giver, opponent) { it, player ->
                Effects.GiveControl(it, player) then Effects.GainLife(DynamicAmounts.battlefield(Player.Each, Filter.Creature).sumPower())
            }
            you.life shouldBe 22
        }
        rule("611.2b", "is under your control: a creature that only has an ability until then isn't one with no abilities") {
            val bear = opponent.controls(creature(1, 1))
            you.controls(static(GrantKeyword(Keyword.HASTE, Group(Filters.CreatureWithNoAbilities))))
            val giver = uses(bear) { Effects.GrantTriggeredAbility(
                grantedTriggeredAbility { trigger = Triggers.self.becomesTapped(); effect = gainLife() }, it, Duration.WhileYouControlSource()
            ) }
            (bear has Keyword.HASTE) shouldBe false
            givesAway(giver)
            (bear has Keyword.HASTE) shouldBe true
        }
        bonus("remains tapped", Duration.WhileSourceTapped(), "611.2b",
            before = { scene -> you.does(scene.source) { Effects.Tap(it) } },
            holds = { givesAway(it.source) },
            ends = { untap(it.source) })
        bonus("is under your control and remains tapped", Duration.WhileYouControlSourceAndSourceTapped(), "611.2b",
            before = { scene -> you.does(scene.source) { Effects.Tap(it) } },
            ends = { givesAway(it.source) })
        bonus("is attached to it", Duration.WhileSourceAttachedToAffected, "611.2b", type = "Artifact — Equipment",
            before = { scene ->
                you.does(scene.bear) { Effects.GainControl(it, Duration.Permanent) }
                you.activates(scene.source, scene.bear, index = 0)
                resolve()
            },
            holds = { advanceTo(Step.UPKEEP, opponent); advanceTo(Step.PRECOMBAT_MAIN, you) },
            ends = { you.activates(it.source, you.controls(creature(1, 1)), index = 0); resolve() })
        rule("611.2b", "remains tapped and at least as strong") {
            val man = you.controls(creature(2, 2) {
                activatedAbility {
                    cost = Costs.Tap
                    val creature = target(TargetFilter.Creature)
                    effect = Effects.GainControl(creature, Duration.WhileSourceTappedAndAffectedPowerAtMostSource())
                }
            })
            val bear = opponent.controls(creature(2, 2))
            you.activates(man, bear)
            resolve()
            bear.controller shouldBe you
            you.does(bear) { Effects.ModifyStats(1, 0, it) }
            bear.controller shouldBe opponent
        }
        rule("611.2b", "stays in exile without being cast") {
            val card = you.holds(creature(1, 1, cost = "{0}") {
                activatedAbility {
                    cost = Costs.ExileSelf
                    activateFromZone = Zone.HAND
                    val land = target(TargetFilter.Land)
                    val tap = ActivatedAbility(AbilityId.next(), Costs.Free, gainLife())
                    effect = Effects.GrantActivatedAbility(tap, land, Duration.UntilSourceCastFromExile) then
                        Effects.Pipeline { run(Effects.GrantMayPlayFromExile(gather(CardSource.Entity(EffectTarget.Self)), MayPlayExpiry.Permanent)) }
                }
            })
            val land = you.controls(land())
            you.activates(card, land)
            resolve()
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.activates(land)
            resolve()
            you.life shouldBe 21
            you.casts(card)
            illegal { you.activates(land) }
        }
    }

    section("Being a copy") {
        /** Makes [bear] a copy of an opponent's 5/5. */
        fun copying(giant: EffectTarget, bear: EffectTarget, duration: Duration) =
            Effects.EachPermanentBecomesCopyOfTarget(target = giant, affected = bear, duration = duration)

        rule("611.2b", "until it is turned face down") {
            val (bear, giant) = you.controls(creature(1, 1)) to opponent.controls(creature(5, 5))
            you.does(giant, bear) { original, copy -> copying(original, copy, Duration.UntilTurnedFaceDown) }
            advanceTo(Step.UPKEEP, opponent)
            bear.power shouldBe 5
            you.does(bear) { Effects.TurnFaceDown(it) }
            bear.printed.creatureStats!!.power shouldBe CharacteristicValue.Fixed(1)
        }
        rule("611.3a", "for as long as an Aura is attached to it, moving with the Aura") {
            val (bear, giant) = you.controls(creature(1, 1)) to opponent.controls(creature(5, 5))
            val mask = you.resolves(aura {
                activatedAbility {
                    cost = Costs.Free
                    val original = target(TargetFilter.Creature)
                    effect = copying(original, EffectTarget.EnchantedCreature, Duration.WhileSourceAttached)
                }
            }, bear)
            you.activates(mask, giant)
            resolve()
            bear.power shouldBe 5
            you.does(mask) { Effects.Destroy(it) }
            bear.power shouldBe 1
        }
    }

    section("Used up") {
        rule("614.12", "by the next thing it applies to") {
            you.does(Effects.GrantReplacementEffect(
                EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, appliesTo = EventPattern.ZoneChangeEvent(filter = Filter.Creature.youControl(), to = Zone.BATTLEFIELD)),
                EffectTarget.Self, Duration.NextUse("a creature you control enters"),
            ))
            you.resolves(creature(1, 1)).power shouldBe 2
            you.resolves(creature(1, 1)).power shouldBe 1
        }
    }

    section("A player's next turn, and only then") {
        rule("611.2a", "instants can't be cast during it") {
            you.does(Effects.CantCastSpells(EffectTarget.PlayerRef(Player.EachOpponent), Duration.DuringAffectedPlayersNextTurn, Filter.Instant))
            val spell = instant { effect = gainLife() }
            opponent.resolves(spell)
            advanceTo(Step.UPKEEP, opponent)
            illegal { opponent.casts(spell) }
            advanceTo(Step.UPKEEP, you)
            opponent.resolves(spell)
            opponent.life shouldBe 22
        }
        rule("611.2a", "an activated ability gained until your next turn, whoever controls the creature by then", players = 3) {
            val mine = List(2) { you.controls(creature(1, 1)) }
            you.does(Effects.GrantActivatedAbilityToGroup(
                ActivatedAbility(AbilityId("granted"), Costs.Free, gainLife()),
                Group(Filter.Creature.youControl()), Duration.UntilYourNextTurn,
            ))
            opponent.does(mine[0]) { Effects.GainControl(it) }
            fun hasAbility() = mine.map { creature ->
                creature.controller!!.let { holder -> givePriorityTo(holder); holder.legalActions.any { it is ActivateAbility && it.sourceId == creature.id } }
            }
            for (player in listOf(opponent, thirdPlayer)) {
                advanceTo(Step.PRECOMBAT_MAIN, player)
                hasAbility() shouldBe listOf(true, true)
            }
            advanceTo(Step.PRECOMBAT_MAIN, you)
            hasAbility() shouldBe listOf(false, false)
        }
        fact("until its controller's next untap step") {
            val land = opponent.controls(land("Basic Land — Forest"))
            you.does(land) { Effects.SetLandType("Swamp", it, duration = Duration.UntilAfterAffectedControllersNextUntap(beforeUntap = true)) }
            land.subtypes shouldBe setOf("Swamp")
            advanceTo(Step.UPKEEP, opponent)
            land.subtypes shouldBe setOf("Forest")
        }
    }
})
