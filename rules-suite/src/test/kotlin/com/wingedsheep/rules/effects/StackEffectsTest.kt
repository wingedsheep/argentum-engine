package com.wingedsheep.rules.effects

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

/** Spells and abilities on the stack: countering, copying and retargeting them. */
class StackEffectsTest : RulesTest({

    val creatures = Filter.Creature

    /** "{0}: You gain 1 life", an ability worth countering. */
    fun fountain() = artifact { activatedAbility { cost = Costs.Free; effect = gainLife() } }

    section("Countering") {
        fact("the target's controller can make a later choice even if the spell could not be countered") {
            val counter = instant {
                target(TargetFilter.SpellOnStack)
                effect = Effects.CounterSpell() then Effects.May(
                    Effects.DrawCards(1, EffectTarget.TargetController), decisionMaker = EffectTarget.TargetController
                )
            }
            for (uncounterable in listOf(false, true)) {
                val target = opponent.casts(instant(text = { cantBeCountered = uncounterable }) { effect = gainLife() })
                you.resolves(counter, target)
                pending<YesNoDecision>().playerId shouldBe opponent.id
                if (uncounterable) no() else yes()
                resolve()
                opponent.hand.size shouldBe 1
                opponent.life shouldBe if (uncounterable) 21 else 20
            }
        }
        fact("only the controller of a spell actually countered this way gets the follow-up choice") {
            val answer = instant {
                val spell = target(TargetFilter.SpellOnStack)
                effect = Effects.Pipeline {
                    val caster = storePlayer(Player.ControllerOf("that spell", spell))
                    val countered = runStoringCollection { Effects.CounterSpell(storeCounteredAs = it) }
                    ifThen(Conditions.CollectionContainsMatch(countered)) {
                        forEachPlayer(caster.asPlayers) { run(Patterns.Hand.putFromHand(Filter.Land)) }
                    }
                }
            }
            val land = opponent.holds(land())
            val sure = opponent.casts(instant(text = { cantBeCountered = true }) { effect = gainLife() })
            you.resolves(answer, sure)
            opponent.life shouldBe 21
            land.zone shouldBe Zone.HAND

            val spell = opponent.casts(spell(gainLife()))
            you.resolves(answer, spell)
            spell.inGraveyard shouldBe true
            pending<SelectCardsDecision>().playerId shouldBe opponent.id
            choose(land)
            land.controller shouldBe opponent
        }
        fact("into exile, a hand, a library or onto the battlefield") {
            fun Game.countered(effect: Effect): Obj {
                val bear = opponent.casts(creature(1, 1))
                you.resolves(instant { target(TargetFilter.SpellOnStack); this.effect = effect }, bear)
                return bear
            }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            countered(Effects.CounterSpellToExile()).zone shouldBe Zone.EXILE
            countered(Effects.CounterSpellToHand()).zone shouldBe Zone.HAND
            countered(Effects.CounterSpellToBattlefield()).controller shouldBe you
            countered(Effects.CounterSpellToLibrary(LibraryChoicePosition.Top)) shouldBe opponent.library.first()
        }
        fact("onto the top or bottom of a library, as you choose") {
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            for (position in listOf("top", "bottom")) {
                val bear = opponent.casts(creature(1, 1))
                val memoryLapse = Effects.CounterSpellToLibrary(LibraryChoicePosition.Top, LibraryChoicePosition.Bottom)
                you.resolves(instant { target(TargetFilter.SpellOnStack); effect = memoryLapse }, bear)
                chooseOption(position)
                (if (position == "top") opponent.library.first() else opponent.library.last()) shouldBe bear
            }
        }
        fact("unless its controller pays, a fixed or counted amount") {
            fun Game.taxed(effect: Effect): Obj {
                val bear = opponent.casts(creature(1, 1))
                opponent.addMana("{2}")
                you.resolves(instant { target(TargetFilter.SpellOnStack); this.effect = effect }, bear)
                return bear
            }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            taxed(Effects.CounterUnlessPays("{2}")).also { yes(); resolve() }.onBattlefield shouldBe true
            taxed(Effects.CounterUnlessDynamicPays(Amount.Fixed(2))).also { no(); resolve() }.inGraveyard shouldBe true
        }
        rule("608.2c", "unless its controller pays {X}, and what comes after happens either way") {
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            for (pays in listOf(true, false)) {
                val before = you.life
                val bear = opponent.casts(creature(1, 1))
                opponent.addMana("{2}")
                you.resolves(instant("{X}") {
                    target(TargetFilter.SpellOnStack)
                    effect = Effects.CounterUnlessDynamicPays(DynamicAmounts.xValue()) then Effects.GainLife(DynamicAmounts.xValue())
                }, bear, x = 2)
                if (pays) yes() else no()
                resolve()
                (bear.onBattlefield to you.life - before) shouldBe (pays to 2)
            }
        }
        rule("118.5", "unless its controller pays {0}, which they can do without mana but may decline to") {
            fun Game.taxedNothing(amount: Amount, answer: Game.() -> Unit): Obj {
                val bear = opponent.casts(creature(1, 1))
                val tax = Effects.CounterUnlessDynamicPays(amount, onPaid = gainLife())
                you.resolves(instant { target(TargetFilter.SpellOnStack); effect = tax }, bear)
                (pending<YesNoDecision>().playerId to pending<YesNoDecision>().yesText) shouldBe (opponent.id to "Pay {0}")
                answer()
                return bear
            }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            val yourCreatures = DynamicAmounts.creaturesYouControl()
            taxedNothing(yourCreatures) { yes(); resolve() }.onBattlefield shouldBe true
            you.life shouldBe 21
            taxedNothing(yourCreatures) { no(); resolve() }.inGraveyard shouldBe true
            you.life shouldBe 21
            opponent.addMana("{2}")
            taxedNothing(Amount.Fixed(0)) { yes() }
            opponent.floatingMana shouldBe 2
        }
        rule("107.1b", "unless its controller pays {0}, where the amount works out below zero") {
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            val bear = opponent.casts(creature(1, 1))
            you.resolves(instant { target(TargetFilter.SpellOnStack); effect = Effects.CounterUnlessDynamicPays(Amount.Fixed(-2)) }, bear)
            pending<YesNoDecision>().yesText shouldBe "Pay {0}"
            yes()
            resolve()
            bear.onBattlefield shouldBe true
        }
        rule("118.5", "each spell and ability an opponent has there, unless they pay {0} for it") {
            val spell = opponent.casts(instant { effect = gainLife(5) })
            opponent.activates(opponent.controls(fountain()))
            val tax = CounterEffect(CounterTarget.SpellOrAbility, CounterTargetSource.EachOnStack(), condition = CounterCondition.UnlessPaysDynamic(Amount.Fixed(0)))
            you.casts(instant { effect = tax })
            resolveTop()
            pending<YesNoDecision>().yesText shouldBe "Pay {0}"
            yes() // for the ability, on top
            no()
            spell.inGraveyard shouldBe true
            resolve()
            opponent.life shouldBe 21
        }
        rule("701.6a", "an ability, or everything there is") {
            val fountain = opponent.controls(fountain())
            opponent.activates(fountain)
            you.casts(spell(gainLife(5)))
            you.does(Effects.CounterAllOpponentStackObjects())
            resolve()
            listOf(you.life, opponent.life) shouldBe listOf(25, 20)
            opponent.activates(fountain)
            you.does(Effects.CounterAllStackObjects())
            opponent.life shouldBe 20
        }
        fact("every spell of a kind, your own too") {
            val red = instant("{R}") { effect = gainLife() }
            you.casts(red)
            opponent.casts(red)
            opponent.casts(instant("{G}") { effect = gainLife(5) })
            you.does(Effects.CounterAllStackObjects(abilities = false, filter = TargetFilter.SpellOnStack.withColor(Color.RED)))
            (you.life to opponent.life) shouldBe (20 to 25)
        }
        rule("101.2", "a card for each other spell countered this way, not for one that can't be countered") {
            you.casts(spell(gainLife()))
            opponent.casts(spell(gainLife()))
            opponent.casts(instant(text = { cantBeCountered = true }) { effect = gainLife(5) })
            val held = you.hand.size
            you.does(Effects.Pipeline {
                val countered = runStoringCollection { Effects.CounterAllStackObjects(abilities = false, storeCountAs = it) }
                run(Effects.DrawCards(countered.count))
            })
            resolve()
            Triple(you.hand.size - held, you.life, opponent.life) shouldBe Triple(2, 20, 25)
        }
        rule("101.2", "its caster gets what comes after, even if the spell can't be countered") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.anyPlayer.casts(Filter.Noncreature)
                    effect = Effects.CounterTriggeringSpell() then Effects.CreateToken(
                        count = DynamicAmounts.triggeringSpellManaValue(), power = 1, toughness = 1, creatureTypes = setOf("Bird"),
                        controller = EffectTarget.PlayerRef(Player.TriggeringPlayer),
                    )
                }
            })
            opponent.resolves(instant("{2}") { effect = gainLife() })
            (opponent.tokens.size to opponent.life) shouldBe (2 to 20)
            opponent.resolves(instant("{3}", text = { cantBeCountered = true }) { effect = gainLife() })
            Triple(opponent.tokens.size, opponent.life, you.tokens.size) shouldBe Triple(5, 21, 0)
        }
        fact("exiled instead of countered, even if it can't be countered") {
            val spell = opponent.casts(spell(gainLife()))
            you.casts(counterSpell, spell)
            you.does(spell) { Effects.MakeSpellUncounterable(it) }
            opponent.life shouldBe 21
            val other = opponent.casts(spell(gainLife()))
            you.does(other) { Effects.ExileTargetSpell() }
            other.zone shouldBe Zone.EXILE
            val third = opponent.casts(spell(gainLife()))
            you.does(Effects.ExileSpellsOnStack(opponentsOnly = true))
            third.zone shouldBe Zone.EXILE
            opponent.life shouldBe 21
        }
        fact("returned to its owner's hand, spell or permanent") {
            val spell = opponent.casts(spell(gainLife()))
            you.does(spell) { Effects.ReturnSpellToOwnersHand() }
            spell.zone shouldBe Zone.HAND
            val other = opponent.casts(spell(gainLife()))
            you.does(other) { Effects.ReturnSpellOrPermanentToOwnersHand(it) }
            other.zone shouldBe Zone.HAND
        }
        fact("returned to a hand where everyone knows it, until it is played face down") {
            val spy = opponent.controls(creature(5, 5, cost = "{6}") { keywordAbility(KeywordAbility.morph("{1}")) })
            you.does(spy) { Effects.ReturnToHand(it) }
            you.sees(spy) shouldBe true
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.casts(spy, paying = "{3}") { copy(castFaceDown = true) }
            resolve()
            you.sees(spy) shouldBe false
        }
        fact("each spell and ability an opponent has there, unless they pay") {
            val spell = opponent.casts(instant { effect = gainLife() })
            opponent.activates(opponent.controls(artifact { activatedAbility { cost = Costs.Free; effect = gainLife() } }))
            you.casts(instant { effect = Effects.CounterUnlessPays("{4}", target = CounterTarget.SpellOrAbility, targetSource = CounterTargetSource.EachOnStack()) })
            resolveTop()
            stackSize shouldBe 0
            (spell.inGraveyard to opponent.life) shouldBe (true to 20)
        }
        fact("a cast trigger still asks the original caster to pay after the spell changes hands") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.anOpponent.casts()
                    effect = Effects.CounterUnlessDynamicPays(Amount.Fixed(0), targetSource = CounterTargetSource.TriggeringEntity)
                }
            })
            val spell = opponent.casts(instant { effect = gainLife() })
            you.casts(targeting(TargetFilter.SpellOnStack) { Effects.GainControl(it) }, spell)
            resolveTop()
            resolveTop()
            pending<YesNoDecision>().playerId shouldBe opponent.id
            yes()
            resolve()
            you.life shouldBe 21
        }
        fact("whatever triggered this, or targeted it") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.anOpponent.casts(); effect = Effects.CounterUnlessPays("{3}", targetSource = CounterTargetSource.TriggeringEntity) } })
            opponent.resolves(instant { effect = gainLife() })
            opponent.life shouldBe 20
            val keeper = you.controls(creature(1, 1) { triggeredAbility { trigger = Triggers.self.becomesTarget(); effect = Effects.CounterTargetingSource() } })
            opponent.activates(opponent.controls(artifact { activatedAbility { cost = Costs.Free; val t = target(TargetFilter.Creature); effect = Effects.Destroy(t) } }), keeper)
            resolve()
            keeper.onBattlefield shouldBe true
        }
        fact("every spell but no ability, or every ability but no spell") {
            val rock = opponent.controls(artifact { activatedAbility { cost = Costs.Free; effect = gainLife() } })
            opponent.casts(spell(gainLife(10)))
            opponent.activates(rock)
            you.does(Effects.CounterAllStackObjects(abilities = false, filter = TargetFilter.SpellOnStack.youDontControl()))
            opponent.life shouldBe 21
            opponent.casts(spell(gainLife(10)))
            opponent.activates(rock)
            you.does(Effects.CounterAllStackObjects(spells = false, abilities = true))
            opponent.life shouldBe 31
        }
        fact("exiled instead: every spell, one kept with its exiler, one plotted, or one you may cast free") {
            val lost = opponent.casts(spell(gainLife(10)))
            you.does(Effects.ExileSpellsOnStack())
            (lost.zone to opponent.life) shouldBe (Zone.EXILE to 20)
            val queller = you.controls(artifact {
                activatedAbility { target(TargetFilter.SpellOnStack); cost = Costs.Free; effect = Effects.ExileTargetSpell(linkToSource = true) }
                activatedAbility { cost = Costs.Free; effect = Effects.Pipeline { toHand(gather(CardSource.FromLinkedExile())) } }
            })
            val kept = opponent.casts(spell(gainLife(10)))
            you.activates(queller, kept)
            resolve()
            kept.zone shouldBe Zone.EXILE
            you.activates(queller, index = 1)
            resolve()
            kept.zone shouldBe Zone.HAND
            val permanent = opponent.casts(creature(1, 1, Keyword.FLASH, cost = "{3}"))
            you.does(permanent) { Effects.CounterSpellToExile(grantFreeCast = true) }
            you.casts(permanent, paying = "")
            resolve()
            permanent.controller shouldBe you
            val plotted = you.casts(spell(gainLife(), "{4}"))
            you.does(plotted) { Effects.ExileTargetSpell(makePlotted = true) }
            you.life shouldBe 20
            advanceToNextTurn()
            advanceToNextTurn()
            advanceTo(Step.PRECOMBAT_MAIN)
            you.casts(plotted, paying = "")
            resolve()
            you.life shouldBe 21
        }
        fact("exiled for as many of its controller's upkeeps, then back on the stack with its target") {
            val bolt = opponent.casts(damageSpell(3), you)
            you.does(bolt) { Effects.ExileTargetSpell(delayCounters = DynamicAmounts.fixed(2)) }
            (bolt.zone to bolt.counters(CounterType.DELAY)) shouldBe (Zone.EXILE to 2)
            advanceTo(Step.UPKEEP, whose = opponent)
            resolve()
            (bolt.counters(CounterType.DELAY) to you.life) shouldBe (1 to 20)
            advanceTo(Step.UPKEEP, whose = you)
            resolve()
            bolt.counters(CounterType.DELAY) shouldBe 1
            advanceTo(Step.UPKEEP, whose = opponent)
            resolve()
            (bolt.zone to you.life) shouldBe (Zone.GRAVEYARD to 17)
        }
        rule("701.65a", "airbending a spell") {
            val bender = enchantment { countsEach(Triggers.you.bends(setOf(BendType.AIR))) }
            you.controls(bender)
            val spell = opponent.casts(spell(gainLife(), "{5}"))
            you.does(spell) { Effects.AirbendSpell(ManaCost.parse("{2}")) }
            (spell.zone to you.counters(CounterType.ENERGY)) shouldBe (Zone.EXILE to 1)
            opponent.casts(spell, paying = "{2}")
            resolve()
            opponent.life shouldBe 21
        }
        fact("a spell or ability that targets a land of yours, with the ability's source") {
            val counter = instant {
                target(TargetFilter.SpellOrAbilityOnStack.targetsMatching(Filter.Land.youControl()).opponentControls())
                effect = Effects.Destroy(EffectTarget.SourceOfAbility()) then Effects.CounterSpellOrAbility()
            }
            val (mine, theirs) = you.controls(land()) to opponent.controls(land())
            val wrecker = opponent.controls(creature(1, 1) {
                activatedAbility { cost = Costs.Free; val it = target(TargetFilter.Land); effect = Effects.Destroy(it) }
            })
            opponent.activates(wrecker, theirs)
            illegal { you.casts(counter, obj(state.stack.last())) }
            opponent.activates(wrecker, mine)
            you.casts(counter, obj(state.stack.last()))
            resolve()
            (mine.onBattlefield to wrecker.onBattlefield) shouldBe (true to false)
        }
        rule("608.2b", "a spell that targets a creature, unless that has stopped being one") {
            val it = TargetFilter.SpellOnStack.targetsMatching(Filter.Creature)
            for (stops in listOf(true, false)) {
                val bear = you.controls(creature(2, 2))
                val spell = you.casts(targeting(TargetFilter.Permanent) { t -> Effects.Tap(t) }, bear)
                opponent.casts(targeting(it) { Effects.CounterSpell() }, spell)
                if (stops) you.does(bear) { t -> Effects.BecomeArtifact(t) }
                resolve()
                bear.isTapped shouldBe stops
            }
        }
    }

    section("Copying") {
        rule("112.2", "a spell cast from another player's hand counts as a spell the caster controls") {
            val copier = artifact {
                activatedAbility {
                    cost = Costs.Free
                    val spell = target(TargetFilter.InstantSpellOnStack.youControl())
                    effect = Effects.CopyTargetSpell(spell)
                }
            }
            val ours = you.controls(copier)
            val theirs = opponent.controls(copier)
            val borrowed = opponent.holds(spell(gainLife()))
            you.does(opponent) { Effects.GrantStaticAbility(PlayFromHandOf(it), EffectTarget.Controller) }
            you.casts(borrowed)
            illegal { opponent.activates(theirs, borrowed) }
            you.activates(ours, borrowed)
            resolve()
            (you.life to opponent.life) shouldBe (22 to 20)
        }
        rule("707.10", "a copy of a spell resolves too, and isn't cast") {
            val gain = you.casts(spell(gainLife(3)))
            opponent.does(gain) { Effects.CopyTargetSpell(it) }
            listOf(you.life, opponent.life) shouldBe listOf(23, 23)
        }
        rule("707.10c", "its controller may choose new targets for a copy") {
            val (one, other) = List(2) { opponent.controls(creature(0, 9)) }
            val bolt = you.casts(damageSpell(3), one)
            you.does(bolt) { Effects.CopyTargetSpell(it) }
            chooseTargets(other)
            resolve()
            listOf(one.damage, other.damage) shouldBe listOf(3, 3)
        }
        fun redirectBoth() = targeting(TargetFilter.SpellOnStack.targetsOnly(Filter.Permanent, includePlayers = true)) {
            Effects.Pipeline {
                run(Effects.GainControl(it))
                val copy = copySpell(it)
                run(Effects.ReselectTargetsRandomly(it, excluding = Player.You))
                run(Effects.ReselectTargetsRandomly(copy.asTarget, excluding = Player.You))
            }
        }
        rule("115.3", "each mention of the same target is reselected on the spell and the copy") {
            val mine = you.controls(creature(0, 9))
            val theirs = opponent.controls(creature(0, 9))
            val original = opponent.casts(instant {
                val first = target(TargetFilter.Creature)
                val second = target(TargetFilter.Creature)
                effect = Effects.DealDamage(1, first) then Effects.DealDamage(2, second) then gainLife()
            }, mine, mine)
            you.casts(redirectBoth(), original)
            resolve()
            (mine.damage to theirs.damage) shouldBe (0 to 6)
            you.life shouldBe 22
        }
        rule("115.7a", "no eligible replacement leaves even a now-illegal target unchanged") {
            val theirs = opponent.controls(creature(0, 9))
            val original = opponent.casts(targeting(TargetFilter.Creature.youControl()) {
                Effects.DealDamage(1, it)
            }, theirs)
            you.casts(redirectBoth(), original)
            resolve()
            theirs.damage shouldBe 0
        }
        rule("707.10", "a copy keeps the same targets, players among them") {
            val bolt = you.casts(damageSpell(3), opponent)
            you.casts(targeting(TargetFilter.SpellOnStack) { Effects.CopyTargetSpell(it, mayChooseNewTargets = false) }, bolt)
            resolve()
            opponent.life shouldBe 14
        }
        fact("the next spell, or each one this turn") {
            you.does(Effects.CopyNextSpellCast())
            repeat(2) { you.does(gainLife()) }
            you.life shouldBe 23
            you.does(Effects.CopyEachSpellCast())
            repeat(2) { you.does(gainLife()) }
            you.life shouldBe 27
        }
        rule("707.10f", "the next spell, when it is a permanent spell, whose copy is a token") {
            you.does(Effects.CopyNextSpellCast(spellFilter = Filter.Any))
            you.resolves(creature(1, 1))
            you.resolves(creature(1, 1))
            you.tokens.size shouldBe 1
        }
        rule("708.2", "the next spell, when it is cast face down, whose copy is face down too") {
            you.does(Effects.CopyNextSpellCast(spellFilter = Filter.Any))
            you.resolves(creature(5, 5, cost = "{5}") { morph = "{0}" }, paying = "{3}", with = { copy(castFaceDown = true) })
            you.tokens.map { it.stats to it.subtypes } shouldBe listOf((2 to 2) to emptySet())
        }
        fact("the next spell, when it is an Adventure or fused") {
            val card = you.holds(creature(1, 1, cost = "{5}") {
                adventure("Quest") { manaCost = "{1}"; typeLine = "Sorcery — Adventure"; spell { effect = Effects.DealDamage(3, target(Targets.Player)) } }
            })
            you.does(Effects.CopyNextSpellCast())
            you.casts(card, opponent, paying = "{1}") { copy(faceIndex = 0) }
            resolveTop()
            chooseTargets(opponent)
            resolve()
            opponent.life shouldBe 14

            val fused = you.holds(card("Heads // Tails") {
                layout = CardLayout.SPLIT
                keywords(Keyword.FUSE)
                face("Heads") { manaCost = "{R}"; typeLine = "Instant"; spell { effect = gainLife(1) } }
                face("Tails") { manaCost = "{W}"; typeLine = "Instant"; spell { effect = gainLife(10) } }
            })
            you.does(Effects.CopyNextSpellCast())
            you.casts(fused, paying = "{R}{W}") { copy(castFused = true) }
            resolve()
            you.life shouldBe 42
        }
        fact("each spell targeted") {
            val gain = you.casts(spell(gainLife(3)))
            you.casts(instant {
                targets(TargetFilter.SpellOnStack, count = 2, minCount = 1)
                effect = Effects.CopyEachTargetSpell()
            }, gain)
            resolve()
            you.life shouldBe 26
        }
        fact("a triggered ability") {
            you.controls(static(ModifyStats(0, 0, Group(creatures))))
            you.casts(creature(1, 1) { triggeredAbility { trigger = Triggers.self.enters(); effect = gainLife() } })
            resolveTop()
            val trigger = obj(state.stack.last())
            you.casts(instant {
                val t = target(TargetFilter.TriggeredAbilityOnStack)
                effect = Effects.CopyTargetTriggeredAbility(t)
            }, trigger)
            resolve()
            you.life shouldBe 22
        }
        fact("an activated ability") {
            you.activates(you.controls(fountain()))
            you.casts(instant {
                val t = target(TargetFilter.SpellOrAbilityOnStack)
                effect = Effects.CopyTargetSpellOrAbility(t)
            }, obj(state.stack.last()))
            resolve()
            you.life shouldBe 22
        }
        fun copyForEachCreature() = creature(0, 9) {
            triggeredAbility {
                trigger = Triggers.anyPlayer.casts(Filter.Instant)
                interveningIf = Conditions.TriggeringSpellMatches(Filter.Any.targetsOnly(Filter.Permanent.sourceItself()))
                effect = Effects.CopyForEachOtherPossibleTarget(creatures, targetingPlayer = Player.TriggeringPlayer)
            }
        }
        fact("the original caster determines the possible targets even when someone else controls every copy") {
            val host = you.controls(copyForEachCreature())
            val ours = you.controls(creature(0, 9))
            val theirs = opponent.controls(creature(0, 9))
            opponent.casts(instant {
                val victim = target(TargetFilter.CreatureOpponentControls)
                effect = Effects.DealDamage(2, victim)
            }, host)
            resolveTop()
            // Only our second creature qualified. The copy now targets its controller's own creature.
            state.spellsControlledBy(you.id).size shouldBe 1
            resolve()
            listOf(host.damage, ours.damage, theirs.damage) shouldBe listOf(2, 0, 0)
        }
        fact("each copy points every target at one legal object in the copier's chosen order") {
            driver.replaceState(state.withManualTriggerOrdering(you.id, true))
            val host = you.controls(copyForEachCreature())
            val first = opponent.controls(creature(0, 9))
            val last = you.controls(creature(0, 9))
            val shielded = you.controls(creature(0, 9, Keyword.HEXPROOF))
            val twice = instant {
                val a = target(TargetFilter.Creature)
                val b = target(TargetFilter.Creature)
                effect = Effects.DealDamage(1, a) then Effects.DealDamage(1, b)
            }
            opponent.casts(twice, host, host)
            resolveTop()
            val order = pending<OrderObjectsDecision>()
            order.playerId shouldBe you.id
            order.objects.toSet() shouldBe setOf(first.id, last.id)
            choose(first, last)
            resolveTop()
            listOf(first.damage, last.damage, host.damage) shouldBe listOf(2, 0, 0)
            resolve()
            listOf(first.damage, last.damage, host.damage, shielded.damage) shouldBe listOf(2, 2, 2, 0)
            opponent.casts(twice, host, first)
            stackSize shouldBe 1
            resolve()
        }
        fact("copies use the original X and only the slots the caster chose") {
            val host = you.controls(copyForEachCreature())
            val cheap = you.controls(creature(0, 9, cost = "{2}"))
            val expensive = opponent.controls(creature(0, 9, cost = "{3}"))
            opponent.casts(instant("{X}") {
                val victim = target(TargetFilter.Creature.manaValueAtMostX())
                val trinket = target(TargetFilter.Artifact, optional = true)
                effect = Effects.DealDamage(2, victim) then Effects.Tap(trinket)
            }, host, x = 2)
            resolveTop()
            state.spellsControlledBy(you.id).size shouldBe 1
            resolve()
            listOf(host.damage, cheap.damage, expensive.damage) shouldBe listOf(2, 2, 0)
        }
        fact("a countered original can still be copied using its last targets") {
            val host = you.controls(copyForEachCreature())
            val other = opponent.controls(creature(0, 9))
            val original = opponent.casts(damageSpell(2), host)
            you.resolves(instant { target(TargetFilter.SpellOnStack); effect = Effects.CounterSpell() }, original)
            listOf(host.damage, other.damage) shouldBe listOf(0, 2)
        }
        fact("ordering copies uses the first cast's targets and X after the same card is cast again") {
            driver.replaceState(state.withManualTriggerOrdering(you.id, true))
            val host = you.controls(copyForEachCreature())
            val first = opponent.controls(creature(0, 9))
            val second = you.controls(creature(0, 9))
            val original = opponent.casts(instant("{X}") {
                val target = target(Targets.Any)
                effect = Effects.DealDamage(DynamicAmounts.xValue(), target)
            }, host, x = 2)
            you.casts(instant { target(TargetFilter.SpellOnStack); effect = Effects.CounterSpellToHand() }, original)
            resolveTop()
            original.zone shouldBe Zone.HAND
            opponent.casts(original, you, x = 1)
            resolveTop()
            you.life shouldBe 19
            resolveTop()
            pending<OrderObjectsDecision>().objects.toSet() shouldBe setOf(first.id, second.id)
            choose(first, second)
            resolve()
            listOf(host.damage, first.damage, second.damage) shouldBe listOf(0, 2, 2)
        }
        rule("707.10d", "protection counts a countered spell's X before copies are created") {
            val host = you.controls(copyForEachCreature())
            val other = opponent.controls(creature(0, 9))
            val protected = you.controls(creature(0, 9) {
                keywordAbility(KeywordAbility.Protection(ProtectionScope.ManaValueParity(Parity.ODD)))
            })
            val original = opponent.casts(damageSpell(2, "{X}{2}"), host, x = 1)
            you.casts(counterSpell, original)
            resolveTop()
            resolveTop()
            state.spellsControlledBy(you.id).size shouldBe 1
            resolve()
            listOf(host.damage, other.damage, protected.damage) shouldBe listOf(0, 2, 0)
        }
        fact("a resolution-time mana value threshold counts the countered spell's chosen X") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.you.casts(Filter.Instant)
                    effect = Effects.If(Conditions.TriggeringSpellMatches(Filter.Any.manaValueAtLeast(5)), gainLife())
                }
            })
            for (x in listOf(1, 2)) {
                val original = you.casts(spell(gainLife(5), "{X}{3}"), x = x)
                opponent.resolves(counterSpell, original)
                you.life shouldBe if (x == 2) 21 else 20
            }
        }
        fact("a triggering spell's targets are checked again after a redirection") {
            val host = you.controls(copyForEachCreature())
            val other = opponent.controls(creature(0, 9))
            val original = opponent.casts(damageSpell(2), host)
            stackSize shouldBe 2
            you.does(original, other) { spell, target -> Effects.ChangeTarget(spell = spell, to = target) }
            listOf(host.damage, other.damage) shouldBe listOf(0, 2)
        }
        fact("for each other thing it could target") {
            val bears = List(3) { opponent.controls(creature(0, 9)) }
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.you.casts(Filter.Instant)
                    effect = Effects.CopyForEachOtherPossibleTarget(creatures)
                }
            })
            you.resolves(damageSpell(2), bears[0])
            choose(bears[1], bears[2])
            resolve()
            bears.map { it.damage } shouldBe listOf(2, 2, 2)
        }
        fact("a chain its victims may pass on") {
            val bear = opponent.controls(creature(1, 1))
            val chain = instant {
                val t = target(TargetFilter.Permanent)
                effect = Effects.ChainCopy(Effects.Destroy(t), t, CopyRecipient.TARGET_CONTROLLER, TargetObject(filter = TargetFilter.Permanent))
            }
            val rock = you.controls(artifact())
            you.resolves(chain, bear)
            yes()
            if (decision is ChooseTargetsDecision) chooseTargets(rock) else choose(rock)
            resolve()
            if (decision is YesNoDecision) no()
            rock.inGraveyard shouldBe true
        }
        fact("the ability that targeted something") {
            val hoplite = you.controls(creature(1, 1) {
                triggeredAbility { trigger = Triggers.self.becomesTarget(); oncePerTurn = true; effect = Effects.CopyTargetTriggeredAbility(EffectTarget.TargetingSource) }
            })
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.you.gainsLife()
                    val t = target(TargetFilter.Creature)
                    effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
                }
            })
            you.casts(instant { effect = gainLife() })
            resolveTop()
            if (decision != null) chooseTargets(hoplite)
            repeat(6) { if (decision != null) { if (decision is YesNoDecision) no() else choose(hoplite) } else if (stackSize > 0) resolveTop() }
            hoplite.stats shouldBe (3 to 3)
        }
        rule("707.10", "all your spells, or all your abilities, but not the other") {
            fun copying(spells: Boolean) = Effects.Pipeline {
                val mine = gather(CardSource.FromZone(Zone.STACK, Player.You, stackSpells = spells))
                run(Effects.ForEachInCollection(mine, Effects.CopyTargetSpellOrAbility(EffectTarget.IterationEntity)))
            }
            for ((spells, gained) in listOf(true to 21, false to 12)) {
                val before = you.life
                you.casts(spell(gainLife(10)))
                you.activates(you.controls(fountain()))
                // What resolves is still on the stack (CR 608.2n), so each is copied by the other sort of object.
                if (spells) you.activates(you.controls(artifact { activatedAbility { cost = Costs.Free; effect = copying(true) } }))
                else you.casts(spell(copying(false)))
                resolve()
                you.life - before shouldBe gained
            }
        }
        rule("608.2n", "all your other abilities leaves out the one copying them, though it is still on the stack") {
            val before = you.life
            you.activates(you.controls(fountain()))
            you.activates(you.controls(artifact {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.Pipeline {
                        val others = gather(CardSource.FromZone(Zone.STACK, Player.You, stackSpells = false, excludeResolving = true))
                        run(Effects.ForEachInCollection(others, Effects.CopyTargetSpellOrAbility(EffectTarget.IterationEntity)))
                    }
                }
            }))
            resolveTop()
            stackSize shouldBe 2
            resolve()
            you.life - before shouldBe 2
        }
        fact("only for something another player controls", players = 3) {
            val (first, second) = List(2) { opponent.controls(creature(0, 9)) }
            val third = thirdPlayer.controls(creature(0, 9))
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.you.casts(Filter.Instant)
                    effect = Effects.CopyForChosenOtherPossibleTarget(creatures, differentController = true)
                }
            })
            you.casts(damageSpell(2), first)
            resolveTop()
            if (decision != null) { illegal { choose(second) }; choose(third) }
            resolve()
            listOf(first, second, third).map { it.damage } shouldBe listOf(2, 0, 2)
        }
        rule("707.10", "no copies at all when the count is zero") {
            you.controls(enchantment { triggeredAbility {
                trigger = Triggers.you.casts(Filter.InstantOrSorcery)
                effect = Effects.CopyTargetSpell(EffectTarget.TriggeringEntity, copies = DynamicAmounts.spellsCastThisTurn(filter = Filter.InstantOrSorcery, beforeTriggeringSpell = true))
            } })
            val shock = instant { val it = target(Targets.Any); effect = Effects.DealDamage(1, it) }
            you.casts(shock, opponent)
            resolve()
            opponent.life shouldBe 19
            you.casts(shock, opponent)
            while (stackSize > 0) if (decision is ChooseTargetsDecision) chooseTargets(opponent) else resolveTop()
            opponent.life shouldBe 17
        }
        rule("707.10c", "one more copy may get new targets, though the first may not") {
            you.controls(replacing(ModifyKeywordActionAmount(appliesTo = EventPattern.SpellCopiedEvent(), modifier = 1)))
            val (one, other) = List(2) { opponent.controls(creature(0, 9)) }
            val bolt = you.casts(damageSpell(3), one)
            you.does(bolt) { Effects.CopyTargetSpell(it, mayChooseNewTargets = false) }
            chooseTargets(other)
            resolve()
            listOf(one.damage, other.damage) shouldBe listOf(6, 3)
        }
    }

    section("Retargeting") {
        rule("115.7a", "changing the target of a spell with a single target") {
            val (one, other) = List(2) { opponent.controls(creature(0, 9)) }
            val bolt = you.casts(targeting(TargetFilter.Creature) { Effects.DealDamage(3, it) }, one)
            you.does(bolt) { Effects.ChangeSpellTarget() }
            choose(other)
            resolve()
            listOf(one.damage, other.damage) shouldBe listOf(0, 3)
        }
        rule("109.4", "to what the player who cast it could have chosen, not its owner") {
            val bolt = opponent.hasInExile(targeting(TargetFilter.Creature) { Effects.DealDamage(3, it) })
            you.does(bolt) { Effects.Pipeline { run(Effects.GrantMayPlayFromExile(gather(CardSource.ChosenTargets))) } }
            val target = opponent.controls(creature(0, 9))
            val (yours, _) = listOf(you, opponent).map { it.controls(creature(0, 9, Keyword.HEXPROOF)) }
            you.casts(bolt, target, paying = "")
            opponent.does(bolt) { Effects.ChangeSpellTarget() }
            (decision as SelectCardsDecision).options shouldBe listOf(yours.id)
        }
        rule("115.7f", "all of a division goes to its one new target, however the total has changed") {
            val total = DynamicAmounts.landsYouControl()
            val cannon = you.controls(artifact { activatedAbility {
                cost = Costs.Free
                targets(TargetFilter.Creature, minCount = 0, unlimited = true, dynamicMaxCount = total)
                effect = Effects.DividedDamage(dynamicTotal = total)
            } })
            repeat(2) { you.controls(land()) }
            val (one, other) = List(2) { opponent.controls(creature(0, 9)) }
            you.activates(cannon, one)
            you.controls(land())
            val redirect = targeting(TargetFilter.ActivatedOrTriggeredAbilityOnStack) { Effects.ChangeTarget(spell = it) }
            you.casts(redirect, obj(state.stack.last()))
            resolveTop()
            if (decision != null) choose(other)
            resolve()
            listOf(one.damage, other.damage) shouldBe listOf(0, 2)
        }
        rule("115.7a", "changing it to something in particular") {
            val bolt = opponent.casts(damageSpell(3), you)
            you.does(bolt, opponent) { spell, player -> Effects.ChangeTarget(to = player, spell = spell) }
            if (decision != null) chooseTargets(opponent)
            resolve()
            listOf(you.life, opponent.life) shouldBe listOf(20, 17)
        }
        fact("at random") {
            val bear = opponent.controls(creature(0, 9))
            you.controls(enchantment {
                triggeredAbility { trigger = Triggers.anyPlayer.casts(Filter.Instant); effect = Effects.ReselectTargetRandomly() }
            })
            you.resolves(targeting(TargetFilter.Creature) { Effects.DealDamage(3, it) }, bear)
            bear.damage shouldBe 3
        }
        fact("a keyword for a spell") {
            val bear = opponent.controls(creature(0, 9))
            val bolt = you.casts(damageSpell(3), bear)
            you.does(bolt) { Effects.GrantKeywordToSpell(Keyword.LIFELINK, it) }
            you.life shouldBe 23
        }
        fact("only if it targets the permanent whose ability it is, or only from you to another player") {
            val bear = you.controls(creature(0, 9))
            val dragon = you.controls(creature(0, 9) {
                activatedAbility { target(TargetFilter.SpellOnStack); cost = Costs.Free; effect = Effects.ChangeSpellTarget(targetMustBeSource = true) }
            })
            you.activates(dragon, opponent.casts(damageSpell(3), dragon))
            resolveTop()
            choose(bear)
            resolve()
            you.activates(dragon, opponent.casts(damageSpell(1), bear))
            resolve()
            listOf(bear.damage, dragon.damage) shouldBe listOf(4, 0)
            val mirror = { spell: Obj -> you.does(spell) { Effects.ChangeTarget(spell = it, newTargetMustBePlayer = true, onlyIfCurrentTargetIsController = true) } }
            mirror(opponent.casts(damageSpell(2), bear))
            decision shouldBe null
            bear.damage shouldBe 6
            mirror(opponent.casts(damageSpell(2), you))
            choose(opponent)
            resolve()
            listOf(you.life, opponent.life) shouldBe listOf(20, 18)
        }
        fact("to a creature, if that is what the new target must be: no player, and no creature card") {
            val bear = you.controls(creature(0, 9))
            val toCreature = { spell: Obj -> you.does(spell) { Effects.ChangeTarget(spell = it, newTargetFilter = creatures) } }
            toCreature(opponent.casts(damageSpell(2), you))
            illegal { choose(opponent) }
            choose(bear)
            resolve()
            (bear.damage to you.life) shouldBe (2 to 20)

            val (corpse, other) = List(2) { you.hasInGraveyard(creature(2, 2)) }
            toCreature(opponent.casts(instant {
                val it = target(TargetFilter.Creature.or(TargetFilter.CreatureInGraveyard))
                effect = Effects.Exile(it)
            }, corpse))
            illegal { choose(other) }
            choose(bear)
            resolve()
            listOf(bear, corpse, other).map { it.zone } shouldBe listOf(Zone.EXILE, Zone.GRAVEYARD, Zone.GRAVEYARD)

            // With no creature to change it to, or with somebody else named, it stays as it was.
            toCreature(opponent.casts(damageSpell(1), you))
            resolve()
            you.does(opponent.casts(damageSpell(1), you), opponent) { spell, player -> Effects.ChangeTarget(to = player, spell = spell, newTargetFilter = creatures) }
            resolve()
            listOf(you.life, opponent.life) shouldBe listOf(18, 20)
        }
    }

    section("Afterwards") {
        rule("608.2m", "a spell can return itself after a choice and still finish resolving") {
            val first = opponent.holds(land())
            val last = opponent.holds(artifact())
            val spell = you.resolves(instant {
                val player = target(Targets.Player)
                effect = Effects.Discard(1, player) then Effects.If(
                    condition = Conditions.CompareAmounts(
                        DynamicAmounts.count(player.asPlayer, Zone.HAND), ComparisonOperator.GT, 0
                    ),
                    then = Effects.ReturnToHand(EffectTarget.Self)
                ) then gainLife()
            }, opponent)
            choose(first)
            first.inGraveyard shouldBe true
            spell.zone shouldBe Zone.HAND
            you.life shouldBe 21

            you.resolves(spell, opponent)
            last.inGraveyard shouldBe true
            spell.inGraveyard shouldBe true
            you.life shouldBe 22
        }
        fact("a resolving spell checks each opponent's hand after a discard before returning itself", players = 3) {
            val cards = DynamicAmounts.cardsInYourHand()
            val bounce = instant {
                effect = Effects.Discard(1) then Effects.If(
                    condition = Conditions.CompareAmounts(
                        DynamicAmounts.greatestAmongPlayers(cards, Player.EachOpponent), ComparisonOperator.GT, cards
                    ),
                    then = Effects.ReturnToHand(EffectTarget.Self)
                )
            }
            // In multiplayer the starting player draws on the first turn. Set up an exact tie.
            val discards = List(2) { you.holds(creature(1, 1)) }
            if (you.hand.size == 2) you.holds(land())
            you.hand.size shouldBe 3
            opponent.holds(land())
            repeat(2) { thirdPlayer.holds(land()) }
            val first = you.resolves(bounce)
            choose(discards[0])
            first.zone shouldBe Zone.GRAVEYARD
            val second = you.resolves(bounce)
            choose(discards[1])
            listOf(you.hand.count { it != second }, opponent.hand.size, thirdPlayer.hand.size) shouldBe listOf(1, 1, 2)
            count(DynamicAmounts.greatestAmongPlayers(cards, Player.EachOpponent)) shouldBe 2
            second.zone shouldBe Zone.HAND
            you.graveyard shouldNotContain second
            stackSize shouldBe 0
        }
        fact("exiled as it resolves, with counters") {
            val gain = you.casts(spell(gainLife()))
            you.does(gain) { Effects.MarkSpellExileWithCounters(it, CounterType.TIME, 2) }
            gain.zone shouldBe Zone.EXILE
            gain.counters(CounterType.TIME) shouldBe 2
        }
        rule("702.62a", "exiled with time counters and suspend, so it is cast again") {
            val gain = you.casts(spell(gainLife()))
            you.does(gain) { Effects.MarkSpellExileWithCounters(it, CounterType.TIME, 1, grantSuspend = true) }
            (gain.zone to you.life) shouldBe (Zone.EXILE to 21)
            advanceToDecision()
            yes()
            resolve()
            you.life shouldBe 22
        }
        rule("107.3", "its X becomes another number, whatever was paid") {
            val spell = instant("{X}") { effect = Effects.GainLife(DynamicAmounts.xValue()) }
            val fountain = artifact { activatedAbility { cost = Costs.Mana("{X}"); effect = Effects.GainLife(DynamicAmounts.xValue()) } }
            for ((change, gained) in listOf(Effects.SetSpellX(5) to 5, Effects.DoubleSpellX() to 6)) {
                val magus = you.controls(enchantment {
                    triggeredAbility { trigger = Triggers.or(Triggers.you.casts(anything.hasXInManaCost()), Triggers.you.activatesAbility(requireXInCost = true)); effect = change }
                })
                val before = you.life
                you.resolves(spell, x = 3)
                you.activates(you.controls(fountain), x = 3, paying = "{3}")
                resolve()
                you.life - before shouldBe 2 * gained
                you.does(magus) { Effects.Destroy(it) }
            }
        }
    }

    section("Its targets, when it triggers something") {
        /** An enchantment that, when a player chooses targets, lets [retarget] change them. */
        fun meddler(retarget: () -> Effect) = enchantment {
            triggeredAbility { trigger = Triggers.you.casts(Filter.Instant); effect = retarget() }
        }
        fact("changed by you") {
            you.controls(meddler { Effects.ChangeTriggeringObjectTargets() })
            val (first, second) = List(2) { opponent.controls(creature(1, 1)) }
            you.casts(targeting(TargetFilter.Creature) { Effects.Exile(it) }, first)
            resolveTop()
            choose(second)
            resolve()
            listOf(first.zone, second.zone) shouldBe listOf(Zone.BATTLEFIELD, Zone.EXILE)
        }
        rule("608.2b", "a copy whose target is gone ceases to exist, and doesn't resolve") {
            val bear = opponent.controls(creature(1, 1))
            val bolt = you.casts(targeting(TargetFilter.Creature) { Effects.Exile(it) then gainLife() }, bear)
            you.casts(targeting(TargetFilter.SpellOnStack) { Effects.CopyTargetSpell(it, mayChooseNewTargets = false) }, bolt)
            resolveTop()
            you.does(bear) { Effects.Destroy(it) }
            resolve()
            (you.life to bear.zone) shouldBe (20 to Zone.GRAVEYARD)
            you.graveyard.count { it == bolt } shouldBe 1
            stackSize shouldBe 0
        }
        fact("changing every target or none preserves separate instances of target") {
            val (one, other) = List(2) { opponent.controls(creature(0, 9)) }
            val twice = instant {
                val left = target(TargetFilter.Creature)
                val right = target(TargetFilter.Creature)
                effect = Effects.DealDamage(1, left) then Effects.DealDamage(2, right)
            }
            fun retarget() {
                val spell = opponent.casts(twice, one, one)
                you.does(spell) { Effects.ChangeTriggeringObjectTargets(spell = it, allOrNone = true) }
            }
            retarget()
            choose()
            resolve()
            (one.damage to other.damage) shouldBe (3 to 0)
            retarget()
            illegal { choose(one) }
            choose(other)
            illegal { choose(one) }
            illegal { choose() }
            choose(other)
            resolve()
            (one.damage to other.damage) shouldBe (3 to 3)
        }
        rule("115.7e", "a change can swap cards in one graveyard but cannot mix graveyards") {
            val (one, two) = List(2) { opponent.hasInGraveyard(land()) }
            val lone = you.hasInGraveyard(land())
            val spell = opponent.casts(instant {
                targets(TargetFilter.CardInGraveyard, count = 4, optional = true, sameOwner = true)
                effect = Effects.ForEachTarget(Effects.Move(EffectTarget.ContextTarget(0), Zone.EXILE))
            }, one, two)
            you.does(spell) { Effects.ChangeTriggeringObjectTargets(spell = it, allOrNone = true) }
            illegal { choose(lone) }
            choose(two)
            illegal { choose(lone) }
            choose(one)
            resolve()
            listOf(one.zone, two.zone, lone.zone) shouldBe listOf(Zone.EXILE, Zone.EXILE, Zone.GRAVEYARD)
        }
        rule("115.7e", "a card in the chosen player's graveyard follows the new player") {
            val ours = you.hasInGraveyard(land())
            val theirs = opponent.hasInGraveyard(land())
            val spell = opponent.casts(instant {
                target(Targets.Player)
                val card = target(TargetFilter(Filter.Any.ownedByTargetPlayer(), zone = Zone.GRAVEYARD))
                effect = Effects.Move(card, Zone.EXILE)
            }, you, ours)
            you.does(spell) { Effects.ChangeTriggeringObjectTargets(spell = it, allOrNone = true) }
            choose(opponent)
            choose(theirs)
            resolve()
            (ours.zone to theirs.zone) shouldBe (Zone.GRAVEYARD to Zone.EXILE)
        }
        rule("115.7a", "a spell or creature target can change in either direction") {
            val bounce = instant {
                val target = target(TargetSpellOrPermanent(permanentFilter = creatures))
                effect = Effects.ReturnSpellOrPermanentToOwnersHand(target)
            }
            for (toSpell in listOf(false, true)) {
                val body = opponent.controls(creature(1, 1))
                val gain = opponent.casts(spell(gainLife()))
                val spell = opponent.casts(bounce, if (toSpell) body else gain)
                you.does(spell) { Effects.ChangeTriggeringObjectTargets(spell = it, allOrNone = true) }
                choose(if (toSpell) gain else body)
                resolve()
                body.zone shouldBe if (toSpell) Zone.BATTLEFIELD else Zone.HAND
                gain.zone shouldBe if (toSpell) Zone.HAND else Zone.GRAVEYARD
            }
        }
        rule("115.7f", "changing all targets keeps both the number of targets and their divided shares") {
            val (one, other) = List(2) { opponent.controls(creature(0, 9)) }
            val spell = opponent.casts(instant {
                targets(TargetFilter.Creature, count = 3, minCount = 1)
                effect = Effects.DividedDamage(4, maxTargets = 3)
            }, one, other) { copy(damageDistribution = mapOf(one.id to 1, other.id to 3)) }
            you.does(spell) { Effects.ChangeTriggeringObjectTargets(spell = it, allOrNone = true) }
            choose(other)
            illegal { choose(other) }
            choose(one)
            resolve()
            (one.damage to other.damage) shouldBe (3 to 1)
        }
        fact("an unchangeable target prevents changing any of them") {
            val bear = opponent.controls(creature(0, 9))
            val spell = opponent.casts(instant {
                val player = target(Targets.Player)
                val body = target(TargetFilter.Creature)
                effect = Effects.DealDamage(2, player) then Effects.DealDamage(1, body)
            }, you, bear)
            you.does(spell) { Effects.ChangeTriggeringObjectTargets(spell = it, allOrNone = true) }
            decision shouldBe null
            resolve()
            (you.life to bear.damage) shouldBe (18 to 1)
        }
        fact("changed by whoever owns a chosen card") {
            opponent.hasOnTopOfLibrary(artifact("{5}"))
            you.controls(meddler {
                Effects.Pipeline {
                    val revealed = gather(CardSource.TopOfLibrary(1, Player.Each), revealed = true)
                    run(Effects.ChangeTriggeringObjectTargets(chooserOwnerOf = filter(revealed, CollectionFilter.GreatestManaValue)))
                }
            })
            val (first, second) = List(2) { opponent.controls(creature(1, 1)) }
            you.casts(targeting(TargetFilter.Creature) { Effects.Exile(it) }, first)
            resolveTop()
            decision!!.playerId shouldBe opponent.id
            choose(second)
            resolve()
            listOf(first.zone, second.zone) shouldBe listOf(Zone.BATTLEFIELD, Zone.EXILE)
        }
    }
})
