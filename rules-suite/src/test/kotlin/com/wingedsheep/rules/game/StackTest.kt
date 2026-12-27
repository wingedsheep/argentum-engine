package com.wingedsheep.rules.game

import com.wingedsheep.engine.legalactions.MeaningfulActionFilter
import com.wingedsheep.engine.legalactions.OwnStackStop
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

/** Priority, and what happens to a spell or ability between being announced and being gone. */
class StackTest : RulesTest({

    val gain = instant { effect = gainLife() }
    fun Filter.gains(times: Int = 1) = enchantment { triggeredAbility { trigger = Triggers.a(this@gains).enters(); effect = gainLife(times) } }

    section("Priority") {
        fact("Fast keeps main phases and explicit stops, even when a spell can be answered") {
            fun Seat.passesInFast(stops: Set<Step> = emptySet(), own: Set<OwnStackStop> = emptySet()) =
                MeaningfulActionFilter.fastPassVerdict(
                    state, id, driver.legalActions(id), opponentTurnStops = stops, ownStackStops = own,
                ).autoPass

            you.passesInFast() shouldBe false
            you.holds(gain)
            opponent.holds(gain)
            you.casts(gain)
            you.passesInFast() shouldBe true
            you.passesInFast(own = OwnStackStop.entries.toSet()) shouldBe false
            MeaningfulActionFilter.opponentOnStack(state, you.id) shouldBe false
            pass()
            MeaningfulActionFilter.opponentOnStack(state, opponent.id) shouldBe true
            opponent.passesInFast() shouldBe true
            opponent.passesInFast(stops = setOf(state.step)) shouldBe false
            pass()
            you.passesInFast() shouldBe false
        }
        rule("117.4", "the top of the stack resolves once every player passes in a row", players = 3) {
            you.casts(gain)
            pass()
            opponent.casts(gain)
            repeat(2) { pass() }
            opponent.life shouldBe 20
            pass()
            (you.life to opponent.life) shouldBe (20 to 21)
        }
        rule("117.3b", "the active player gets it back after each resolution") {
            opponent.casts(gain)
            resolve()
            state.priorityPlayerId shouldBe you.id
        }
    }

    section("Order") {
        rule("405.5", "last in, first out") {
            val bear = opponent.controls(creature(2, 2))
            you.casts(damageSpell(2), bear)
            opponent.casts(targeting(TargetFilter.Creature) { Effects.ModifyStats(0, 3, it) }.copy(typeLine = TypeLine.parse("Instant")), bear)
            resolve()
            (bear.onBattlefield to bear.damage) shouldBe (true to 2)
        }
        rule("603.3b", "triggers of the active player go on it first, so they resolve last") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP); effect = Effects.LoseLife(20, EffectTarget.PlayerRef(Player.EachOpponent)) } })
            opponent.controls(enchantment { triggeredAbility { trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP); effect = gainLife(5) } })
            advanceTo(Step.UPKEEP)
            // It is the opponent's upkeep: theirs is below yours.
            resolveTop()
            (opponent.life to opponent.hasLost) shouldBe (0 to true)
        }
    }

    section("Exile, and a separate ability that returns the exiled cards when its source leaves") {
        fun CardBuilder.returning(to: Effect) = triggeredAbility { trigger = Triggers.self.leaves(); effect = to }
        fun CardBuilder.entering(theirs: TriggeredAbilityBuilder.() -> Unit) = triggeredAbility { trigger = Triggers.self.enters(); theirs() }
        val toBattlefield = Effects.ReturnLinkedExileUnderOwnersControl()
        /** Casts [thief], and in response to its enters ability [targets] destroys it: the leaves ability resolves first. */
        fun Game.leavesFirst(thief: CardDefinition, vararg targets: com.wingedsheep.rules.support.Target) {
            val it = you.casts(thief)
            resolveTop()
            if (decision != null) chooseTargets(*targets)
            stackSize shouldBe 1
            opponent.casts(destroySpell, it)
            resolveTop()
            stackSize shouldBe 2
            resolve()
        }

        rule("607.2a", "finds nothing if it resolves first, so the permanent stays in exile") {
            val rock = opponent.controls(artifact())
            leavesFirst(creature(2, 2) {
                entering { val it = target(TargetFilter.Artifact); effect = Effects.ExileLinkedToSource(it) }
                returning(toBattlefield)
            }, rock)
            rock.zone shouldBe Zone.EXILE
        }
        rule("607.2a", "nor do both of two permanents return") {
            val rocks = List(2) { opponent.controls(artifact()) }
            leavesFirst(creature(2, 2) {
                entering { targets(TargetFilter.Artifact, count = 2); effect = Effects.Pipeline { exile(gather(CardSource.ChosenTargets), linkToSource = true) } }
                returning(toBattlefield)
            }, *rocks.toTypedArray())
            rocks.map { it.zone } shouldBe listOf(Zone.EXILE, Zone.EXILE)
        }
        rule("607.2a", "nor cards from a graveyard") {
            val cards = List(2) { opponent.hasInGraveyard(land()) }
            leavesFirst(creature(2, 2) {
                entering {
                    targets(TargetFilter.CardInGraveyard, count = 2, optional = true, sameOwner = true)
                    effect = Effects.Pipeline { exile(gather(CardSource.ChosenTargets), linkToSource = true) }
                }
                returning(Patterns.Exile.returnLinkedExile(destination = CardDestination.ToZone(Zone.GRAVEYARD)))
            }, *cards.toTypedArray())
            cards.map { it.zone } shouldBe listOf(Zone.EXILE, Zone.EXILE)
        }
        /** "When this enters, if you cast it from your hand, exile all cards from target opponent's hand." */
        val emptier = creature(2, 2) {
            entering {
                interveningIf = Conditions.YouCastIt(Zone.HAND)
                val them = target(Targets.Opponent)
                effect = Effects.Pipeline { exile(gather(CardSource.FromZone(Zone.HAND, them.asPlayer)), them.asPlayer, linkToSource = true) }
            }
            returning(Effects.ReturnLinkedExileToHand())
        }
        rule("608.2h", "nor a hand: that it was cast from hand still holds once it's gone") {
            val cards = List(2) { opponent.holds(land()) }
            leavesFirst(emptier, opponent)
            cards.map { it.zone } shouldBe listOf(Zone.EXILE, Zone.EXILE)
        }
        rule("607.2a", "returns the hand if the source leaves later, and never takes one if it wasn't cast from hand") {
            val card = opponent.holds(land())
            val it = you.casts(emptier)
            resolve()
            if (decision != null) chooseTargets(opponent)
            resolve()
            card.zone shouldBe Zone.EXILE
            opponent.resolves(destroySpell, it)
            card.zone shouldBe Zone.HAND
            you.does(it) { t -> Effects.PutOntoBattlefield(t) }
            (decision to card.zone) shouldBe (null to Zone.HAND)
        }
        rule("400.7", "returned as a new permanent, the source has nothing to do with what its old self exiled") {
            val rock = opponent.controls(artifact())
            val it = you.controls(creature(2, 2) {
                activatedAbility { cost = Costs.Free; val t = target(TargetFilter.Artifact); effect = Effects.ExileLinkedToSource(t) }
                returning(toBattlefield)
            })
            you.activates(it, rock)
            you.does(it) { t -> Effects.Exile(t) then Effects.PutOntoBattlefield(t) }
            resolve()
            it.onBattlefield shouldBe true
            you.resolves(destroySpell, it)
            rock.onBattlefield shouldBe true
        }
    }

    section("Targets") {
        rule("608.2b", "a spell does nothing once its only target is gone") {
            val bear = opponent.controls(creature(2, 2))
            you.casts(instant { val t = target(TargetFilter.Creature); effect = Effects.Destroy(t) then gainLife() }, bear)
            opponent.resolves(destroySpell, bear)
            resolve()
            you.life shouldBe 20
        }
        rule("608.2b", "with one of two targets gone, it does what it can") {
            val (first, second) = List(2) { opponent.controls(creature(2, 2)) }
            you.casts(instant {
                val (a, b) = target(TargetFilter.Creature) to target(TargetFilter.Creature)
                effect = Effects.Destroy(a) then Effects.Destroy(b) then gainLife()
            }, first, second)
            opponent.resolves(destroySpell, first)
            resolve()
            (second.inGraveyard to you.life) shouldBe (true to 21)
        }
        rule("400.7", "a creature that left and came back is not the one that was targeted") {
            val bear = opponent.controls(creature(2, 2))
            you.casts(destroySpell, bear)
            opponent.resolves(instant { val t = target(TargetFilter.Creature); effect = Effects.Move(t, Zone.EXILE) then Effects.Move(t, Zone.BATTLEFIELD) }, bear)
            resolve()
            opponent.creatures.size shouldBe 1
        }
        rule("601.2c", "a spell can't be cast without a legal target") {
            illegal { you.casts(destroySpell) }
        }
        rule("608.2b", "gone illegal by the time it resolves: shroud, another zone, or a condition no longer met") {
            val bear = you.controls(creature(2, 2))
            val spell = opponent.casts(targeting(TargetFilter.Creature) { Effects.Destroy(it) }, bear)
            you.does(bear) { Effects.GrantKeyword(Keyword.SHROUD, it) }
            resolve()
            (bear.onBattlefield to spell.inGraveyard) shouldBe (true to true)
            val card = opponent.hasInGraveyard(creature(1, 1))
            opponent.casts(targeting(TargetFilter.CardInGraveyard) { Effects.ReturnToHand(it) then gainLife(5) }, card)
            you.does(card) { Effects.Move(it, Zone.EXILE) }
            resolve()
            (card.zone to opponent.life) shouldBe (Zone.EXILE to 20)
            val tapped = you.controls(creature(1, 1), tapped = true)
            opponent.casts(targeting(TargetFilter.TappedCreature) { Effects.Destroy(it) }, tapped)
            you.does(tapped) { Effects.Untap(it) }
            resolve()
            tapped.onBattlefield shouldBe true
        }
        rule("115.1", "a spell, when an ability is all there is") {
            val rock = you.controls(artifact { activatedAbility { cost = Costs.Free; effect = gainLife() } })
            val counter = opponent.holds(counterSpell)
            you.activates(rock)
            opponent.canCast(counter) shouldBe false
            you.casts(spell(gainLife()))
            opponent.canCast(counter) shouldBe true
        }
        rule("601.2i", "a card cast from an opponent's graveyard was cast from a graveyard") {
            you.controls(static(MayCastFromGraveyard(Filter.Any, fromAnyGraveyard = true)))
            val theirs = opponent.hasInGraveyard(creature(1, 1) { triggeredAbility { trigger = Triggers.self.enters(); interveningIf = Conditions.WasCastFromZone(Zone.GRAVEYARD); effect = gainLife() } })
            you.casts(theirs)
            resolve()
            you.life shouldBe 21
        }
        rule("608.2b", "nothing, if what its words ask of the target is no longer so") {
            val cat = you.controls(creature(2, 2))
            val fight = targeting(TargetFilter(Filter.Creature.powerAtLeast(2))) { Effects.Destroy(it) }
            opponent.casts(fight, cat)
            you.does(cat) { Effects.ModifyStats(-1, 0, it) }
            resolve()
            cat.onBattlefield shouldBe true
        }
        rule("608.2b", "nothing, if its power is no longer less than the source's, which is asked for its last if it has left") {
            fun assassin() = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.Tap
                    val victim = target(TargetFilter(Filter.Creature.powerLessThanEntity(EffectTarget.Self)))
                    effect = Effects.Destroy(victim)
                }
            }).also { you.does(it) { assassin -> Effects.ModifyStats(2, 2, assassin) } }
            val (bear, equal) = opponent.controls(creature(2, 2)) to opponent.controls(creature(3, 3))
            val shrunk = assassin()
            illegal { you.activates(shrunk, equal) }
            you.activates(shrunk, bear)
            opponent.does(shrunk) { Effects.ModifyStats(-1, 0, it) }
            resolve()
            bear.onBattlefield shouldBe true
            val dead = assassin()
            you.activates(dead, bear)
            opponent.does(dead) { Effects.Destroy(it) }
            resolve()
            (dead.zone to bear.zone) shouldBe (Zone.GRAVEYARD to Zone.GRAVEYARD)
        }
        rule("115.1", "on the battlefield or in a graveyard, both from the same words") {
            val either = TargetFilter.Creature.or(TargetFilter.CreatureInGraveyard)
            val (bear, corpse, rock) = Triple(opponent.controls(creature(2, 2)), opponent.hasInGraveyard(creature(1, 1)), opponent.controls(artifact()))
            illegal { you.casts(targeting(either) { Effects.Exile(it) }, rock) }
            listOf(bear, corpse).forEach { you.resolves(targeting(either) { Effects.Exile(it) }, it).inGraveyard shouldBe true; it.zone shouldBe Zone.EXILE }
        }
    }

    section("Abilities") {
        rule("113.7a", "resolve even if their source has left") {
            val rock = you.controls(artifact { activatedAbility { cost = Costs.Tap; effect = gainLife() } })
            you.activates(rock)
            opponent.resolves(instant { val t = target(TargetFilter.Artifact); effect = Effects.Destroy(t) }, rock)
            resolve()
            you.life shouldBe 21
        }
        rule("608.2h", "use the counters their source had as it left") {
            val archive = you.controls(artifact {
                triggeredAbility {
                    trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
                    effect = Effects.DrawCards(DynamicAmounts.countersOnSelf(CounterType.CHARGE), EffectTarget.PlayerRef(Player.TriggeringPlayer))
                }
            }).withCounters(CounterType.CHARGE, 1)
            advanceTo(Step.UPKEEP, opponent)
            you.does(archive) { Effects.AddCounters(CounterType.CHARGE, 1, it) then Effects.Destroy(it) }
            resolve()
            (archive.zone to opponent.hand.size) shouldBe (Zone.GRAVEYARD to 2)
        }
        rule("603.4", "an intervening \"if\" is asked when it triggers and again as it resolves") {
            fun trigger() = enchantment {
                triggeredAbility { trigger = Triggers.a(Filter.Artifact).enters(); interveningIf = Conditions.YouControl(Filter.Creature); effect = gainLife() }
            }
            you.controls(trigger())
            you.resolves(artifact())
            you.life shouldBe 20
            val bear = you.controls(creature(2, 2))
            you.casts(artifact())
            resolveTop()
            stackSize shouldBe 1
            opponent.resolves(destroySpell, bear)
            resolve()
            you.life shouldBe 20
        }
        rule("603.4", "an intervening \"if\" of a creature that dies is asked as it dies and again as its ability resolves") {
            fun emptyHanded(yes: Boolean) {
                you.hand.forEach { it.putInto(Zone.LIBRARY) }
                if (!yes) you.holds(land())
            }
            for ((asItDies, asItResolves) in listOf(false to true, true to false, true to true)) {
                val before = you.life
                val bear = you.controls(creature(2, 2) {
                    triggeredAbility { trigger = Triggers.self.dies(); interveningIf = Conditions.EmptyHand; effect = gainLife() }
                })
                emptyHanded(asItDies)
                you.casts(destroySpell, bear)
                resolveTop()
                stackSize shouldBe if (asItDies) 1 else 0
                emptyHanded(asItResolves)
                resolve()
                you.life - before shouldBe if (asItDies && asItResolves) 1 else 0
            }
        }
        rule("603.6a", "a permanent sees itself and what enters with it") {
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Elf"), count = 1))
            you.hasInGraveyard(Filter.Permanent.gains())
            you.hasInGraveyard(creature(1, 1))
            you.does(Effects.Pipeline { move(gather(Zone.GRAVEYARD, filter = Filter.Permanent), CardDestination.ToZone(Zone.BATTLEFIELD)) })
            resolve()
            you.life shouldBe 22
        }
        rule("605.3b", "mana abilities don't use it") {
            val rock = you.controls(artifact { activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddMana(Color.RED) } })
            you.activates(rock)
            (stackSize to you.pool.red) shouldBe (0 to 1)
        }
        rule("608.2b", "do nothing at all once their only target is gone") {
            val sorin = you.controls(artifact { activatedAbility { cost = Costs.Free; val it = target(TargetFilter.Creature); effect = Effects.DealDamage(1, it) then gainLife() } })
            val bear = opponent.controls(creature(1, 1))
            you.activates(sorin, bear)
            opponent.does(bear) { Effects.Destroy(it) }
            resolve()
            you.life shouldBe 20
        }
        fact("a bonus shared by attackers uses the source's power just before it left") {
            val leader = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.Tap
                    effect = Effects.Pipeline {
                        val x = storeNumber(DynamicAmounts.nonNegative(DynamicAmounts.sourcePower()))
                        run(Patterns.Group.modifyStatsForAll(x.amount, DynamicAmounts.fixed(0), Group.AttackingCreatures))
                    }
                }
            })
            val attacker = you.controls(creature(2, 2))
            advanceTo(Step.DECLARE_ATTACKERS)
            attack(attacker)
            you.activates(leader)
            opponent.casts(destroySpell, leader)
            you.does(leader) { Effects.ModifyStats(2, 0, it) }
            leader.zone shouldBe Zone.GRAVEYARD
            attacker.power shouldBe 5
        }
        rule("608.2h", "of a creature that no longer is one deal no damage by its power") {
            val giant = you.controls(creature(4, 4) { activatedAbility {
                cost = Costs.Free
                val it = target(com.wingedsheep.sdk.dsl.Targets.Player)
                effect = Effects.DealDamage(DynamicAmounts.sourcePower(), it)
            } })
            you.activates(giant, opponent)
            you.does(giant) { Effects.BecomeArtifact(it) }
            resolve()
            (opponent.life to giant.isCreature) shouldBe (20 to false)
        }
    }

    /** A spell's own activated ability, "only if this is on the stack" (Lightning Storm). */
    section("Activated abilities of a spell on it") {
        /** 1 damage plus 1 per charge counter; "Discard a land card: put a charge counter on this. You may choose a new target for it." */
        fun storm(anyone: Boolean = true, filter: Filter? = null) = instant(text = {
            activatedAbility {
                cost = Costs.Discard(Filter.Land)
                activateFromZone = Zone.STACK
                if (anyone) restrictions = listOf(ActivationRestriction.AnyPlayerMay)
                effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self) then Effects.ChangeTriggeringObjectTargets(spell = EffectTarget.Self)
            }
        }) {
            val it = if (filter == null) target(Targets.Any) else target(TargetFilter(filter))
            effect = Effects.DealDamage(1 + DynamicAmounts.countersOnSelf(CounterType.CHARGE), it)
        }
        fun discarding(land: Obj): ActivateAbility.() -> ActivateAbility = { copy(costPayment = costs(discarding = listOf(land))) }
        fun Seat.charges(storm: Obj): Obj = holds(land()).also { activates(storm, with = discarding(it)) }
        fun Seat.mayActivate(storm: Obj) = legalActions.any { it is ActivateAbility && it.sourceId == storm.id }

        rule("602.2", "only its controller may activate one, unless any player may") {
            val yours = you.casts(storm(anyone = false), opponent)
            opponent.holds(land())
            illegal { opponent.activates(yours) }
            you.charges(yours)
            resolveTop()
            choose(opponent)
            resolve()
            opponent.life shouldBe 18
        }
        rule("602.2a", "it goes on top of the spell, any number of times, and its activator chooses the spell's new target") {
            val storm = you.casts(storm(), opponent)
            val land = you.charges(storm)
            land.inGraveyard shouldBe true
            opponent.charges(storm)
            stackSize shouldBe 3
            resolveTop()
            decision!!.playerId shouldBe opponent.id
            choose(you)
            // The active player gets priority back, whoever activated it.
            state.priorityPlayerId shouldBe you.id
            resolveTop()
            decision!!.playerId shouldBe you.id
            choose(you)
            storm.counters(CounterType.CHARGE) shouldBe 2
            resolve()
            (you.life to opponent.life) shouldBe (17 to 20)
        }
        rule("113.6b", "it functions in no other zone") {
            you.holds(land())
            listOf(you.holds(storm()), you.hasInGraveyard(storm()), you.hasInExile(storm())).forEach {
                you.mayActivate(it) shouldBe false
                illegal { you.activates(it) }
            }
            val resolved = you.casts(storm(), opponent)
            you.mayActivate(resolved) shouldBe true
            resolve()
            illegal { you.activates(resolved) }
        }
        rule("400.7", "an activation does nothing once the spell has left the stack, wherever it went") {
            listOf<(EffectTarget) -> Effect>({ Effects.CounterSpell() }, { Effects.ReturnToHand(it) }, { Effects.Exile(it) }).forEach { leave ->
                val storm = you.casts(storm(), opponent)
                you.charges(storm)
                opponent.does(storm) { leave(it) }
                resolve()
                (storm.counters(CounterType.CHARGE) to decision) shouldBe (0 to null)
            }
            opponent.life shouldBe 20
        }
        rule("122.2", "counters on a spell are gone once it leaves the stack") {
            val storm = you.casts(storm(), opponent)
            you.charges(storm)
            resolveTop()
            choose(opponent)
            legal {
                opponent.does(storm) { Effects.CounterSpell() }
                (storm.zone to storm.counters(CounterType.CHARGE)) shouldBe (Zone.GRAVEYARD to 0)
            }
            resolve()
            (storm.zone to storm.counters(CounterType.CHARGE)) shouldBe (Zone.GRAVEYARD to 0)
            opponent.life shouldBe 18
        }
        rule("115.7d", "the new target must be legal for the spell, not for the player choosing it") {
            val hexproof = opponent.controls(creature(0, 9, Keyword.HEXPROOF))
            val bear = opponent.controls(creature(0, 9))
            val storm = you.casts(storm(), bear)
            opponent.charges(storm)
            resolveTop()
            illegal { choose(hexproof) }
            choose(opponent)
            resolve()
            opponent.life shouldBe 18
        }
        rule("115.7d", "with no other legal target it stays, even at an illegal one") {
            val bear = opponent.controls(creature(0, 9))
            val storm = you.casts(storm(filter = Filter.Creature), bear)
            opponent.charges(storm)
            opponent.casts(targeting(TargetFilter.Creature) { Effects.GrantKeyword(Keyword.HEXPROOF, it) }, bear)
            resolveTop()
            resolveTop()
            decision shouldBe null
            storm.counters(CounterType.CHARGE) shouldBe 1
            resolve()
            bear.damage shouldBe 0
        }
        rule("707.10", "a copy has it too, and it affects the copy") {
            val storm = you.casts(storm(), opponent)
            opponent.casts(targeting(TargetFilter.SpellOnStack) { Effects.CopyTargetSpell(it, mayChooseNewTargets = false) }, storm)
            resolveTop()
            val copy = obj(state.stack.last())
            opponent.charges(copy)
            resolveTop()
            choose(opponent)
            listOf(copy, storm).map { it.counters(CounterType.CHARGE) } shouldBe listOf(1, 0)
            resolve()
            opponent.life shouldBe 17
        }
        rule("708.4", "a spell cast face down has none") {
            val morph = you.holds(creature(1, 1) {
                morph = "{0}"
                activatedAbility { cost = Costs.Free; activateFromZone = Zone.STACK; effect = gainLife() }
            })
            you.casts(morph, paying = "{3}") { copy(castFaceDown = true) }
            you.mayActivate(morph) shouldBe false
            illegal { you.activates(morph) }
        }
        fact("its cost takes only the cards it names, and triggers what discarding them does") {
            opponent.controls(enchantment { triggeredAbility { trigger = Triggers.anyPlayer.discards(); effect = gainLife() } })
            val storm = you.casts(storm(), opponent)
            val spell = you.holds(damageSpell(1))
            you.mayActivate(storm) shouldBe false
            illegal { you.activates(storm, with = discarding(spell)) }
            val offered = you.holds(land())
            driver.legalActions(you.id).single { (it.action as? ActivateAbility)?.sourceId == storm.id }.additionalCostInfo!!.validDiscardTargets shouldBe listOf(offered.id)
            you.activates(storm, with = discarding(offered))
            resolveTop()
            opponent.life shouldBe 21
        }
        fact("what doubles counters put on a permanent or player leaves a spell alone") {
            you.controls(replacing(ScaleCounterPlacement(appliesTo = EventPattern.CounterPlacementEvent(counterType = null, recipient = Recipient.Any))))
            val storm = you.casts(storm(), opponent)
            you.charges(storm)
            resolveTop()
            choose(opponent)
            storm.counters(CounterType.CHARGE) shouldBe 1
        }
        fact("a prohibition that reaches every zone stops it") {
            val storm = you.casts(storm(), opponent)
            you.holds(land())
            you.mayActivate(storm) shouldBe true
            opponent.controls(static(PreventActivatedAbilities(Filter.Any, anyZone = true)))
            you.mayActivate(storm) shouldBe false
            illegal { you.activates(storm) }
        }
        fact("its caster is stopped for it while it is on top, and only if they can pay") {
            fun Seat.passedFor() = com.wingedsheep.engine.legalactions.MeaningfulActionFilter.shouldAutoPass(state, id, driver.legalActions(id))
            val storm = you.casts(storm(), opponent)
            you.passedFor() shouldBe true
            you.holds(land())
            you.passedFor() shouldBe false
            you.casts(instant { effect = gainLife() })
            you.passedFor() shouldBe true
            resolveTop()
            pass()
            opponent.holds(land())
            opponent.passedFor() shouldBe false
            storm.zone shouldBe Zone.STACK
        }
    }
})
