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

/** Damage: dealing it, dividing it, doubling it, preventing it and moving it elsewhere. */
class DamageTest : RulesTest({

    val creatures = Filter.Creature
    fun Game.wall(toughness: Int = 9) = you.controls(creature(0, toughness))

    section("Dealing it") {
        rule("120.4b", "one instruction records all creatures and players actually dealt damage") {
            val (hit, shielded) = wall() to wall()
            you.does(shielded) { Effects.PreventNextDamage(1, it) }
            you.does(Effects.Pipeline {
                val damaged = runStoringCollection { recipients ->
                    Effects.ForEachInGroup(
                        Group.AllCreatures,
                        Effects.DealDamage(1, EffectTarget.IterationEntity, storeDamagedAs = recipients)
                    ) then Effects.DealDamage(1, EffectTarget.PlayerRef(Player.Each), storeDamagedAs = recipients)
                }
                run(Effects.TapCollection(filter(damaged, creatures)))
                run(Effects.GainLife(damaged.count))
            })
            hit.isTapped shouldBe true
            shielded.isTapped shouldBe false
            you.life shouldBe 22
            opponent.life shouldBe 19
            driver.events.filterIsInstance<DamageDealtEvent>().map { it.continuesInstruction } shouldBe
                listOf(false, true, true)
        }
        for ((words, cards) in listOf("" to 0, ", when an \"instead\" with threshold says so" to 7))
            rule("608.2f", "to a creature and to its controller is one event$words") {
                val victim = opponent.controls(creature(0, 9))
                you.controls(enchantment { triggeredAbility { trigger = Triggers.you.gainsLife(); effect = Effects.GetEnergy(1) } })
                repeat(cards) { you.hasInGraveyard(land()) }
                you.resolves(instant(text = { keywords(Keyword.LIFELINK) }) {
                    val it = target(TargetFilter.Creature)
                    val both = Effects.DealDamage(4, it) then Effects.DealDamage(4, EffectTarget.TargetController)
                    effect = if (cards == 0) both else Effects.If(Conditions.CardsInGraveyardAtLeast(7), both, Effects.DealDamage(4, it))
                }, victim)
                (victim.damage to opponent.life) shouldBe (4 to 16)
                (you.life to you.counters(CounterType.ENERGY)) shouldBe (28 to 1)
                driver.events.filterIsInstance<DamageDealtEvent>().map { it.continuesInstruction } shouldBe listOf(false, true)
            }
        rule("120.4b", "several sources each damaging every creature deal it all at once") {
            repeat(3) { you.controls(artifact()) }
            val survivor = opponent.controls(creature(0, 6) {
                triggeredAbility { trigger = Triggers.self.isDealtDamage(); effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount()) }
            })
            you.does(Effects.Pipeline {
                run(Effects.ForEachInCollection(gather(Filter.Artifact), Effects.Pipeline {
                    val source = storeEntity(EffectTarget.IterationEntity)
                    run(Effects.ForEachInGroup(Group.AllCreatures) { Effects.DealDamage(1, it, damageSource = source.asTarget(0)) })
                }))
            })
            stackSize shouldBe 0
            opponent.life shouldBe 23
            val dealt = driver.events.filterIsInstance<DamageDealtEvent>()
            dealt.map { it.continuesInstruction } shouldBe listOf(false, true, true)
            dealt.map { it.sourceId }.distinct().size shouldBe 3
            dealt.map { it.targetId }.distinct() shouldBe listOf(survivor.id)
        }
        /** "Deals [amount] damage to target creature. If a creature dealt damage this way would die this turn, exile it instead." */
        fun fire(amount: Int) = targeting(TargetFilter.Creature) { victim ->
            Effects.Pipeline {
                val damaged = runStoringCollection {
                    Effects.If(
                        Conditions.EmptyHand,
                        then = Effects.DealDamage(amount, victim, cantBePrevented = true, storeDamagedAs = it),
                        otherwise = Effects.DealDamage(amount, victim, storeDamagedAs = it)
                    )
                }
                run(Effects.ForEachInCollection(filter(damaged, creatures), Effects.MarkExileOnDeath(EffectTarget.IterationEntity)))
            }
        }
        rule("704.4", "the damage that kills a creature can still be what exiles it instead, from either branch of an if") {
            for (emptyHanded in listOf(true, false)) {
                if (!emptyHanded) you.holds(land())
                val victim = wall(2)
                you.resolves(fire(2), victim)
                victim.zone shouldBe Zone.EXILE
            }
        }
        rule("120.8", "a creature dealt 0 damage isn't one dealt damage this way") {
            val unhurt = wall()
            you.resolves(fire(0), unhurt)
            you.resolves(destroySpell, unhurt)
            unhurt.zone shouldBe Zone.GRAVEYARD
        }
        rule("615.6", "nor is one whose damage was prevented, but it is when the damage can't be prevented") {
            for (preventable in listOf(false, true)) {
                if (preventable) you.holds(land())
                val shielded = wall()
                you.does(shielded) { Effects.PreventNextDamage(2, it) }
                you.resolves(fire(2), shielded)
                shielded.damage shouldBe if (preventable) 0 else 2
                you.resolves(destroySpell, shielded)
                shielded.zone shouldBe if (preventable) Zone.GRAVEYARD else Zone.EXILE
            }
        }
        fact("separate recipient collections keep adjacent damage instructions apart") {
            val victim = wall()
            you.does(Effects.Pipeline {
                val first = runStoringCollection {
                    Effects.DealDamage(1, EffectTarget.Controller, storeDamagedAs = it)
                }
                val second = runStoringCollection {
                    Effects.ForEachInGroup(
                        Group.AllCreatures, Effects.DealDamage(1, EffectTarget.IterationEntity, storeDamagedAs = it)
                    )
                }
                run(Effects.GainLife(first.count))
                run(Effects.TapCollection(second))
            })
            victim.isTapped shouldBe true
            you.life shouldBe 20
            driver.events.filterIsInstance<DamageDealtEvent>().map { it.continuesInstruction } shouldBe
                listOf(false, false)
        }
        rule("601.2d", "divided as you choose, at least one to each target") {
            val (one, other) = List(2) { opponent.controls(creature(0, 9)) }
            you.casts(instant {
                targets(TargetFilter.Creature, count = 3, minCount = 1)
                effect = Effects.DividedDamage(4, maxTargets = 3)
            }, one, other) { copy(damageDistribution = mapOf(one.id to 1, other.id to 3)) }
            resolve()
            listOf(one.damage, other.damage) shouldBe listOf(1, 3)
        }
        rule("601.2d", "the chosen half announces its division and surviving targets keep their shares") {
            val victim = opponent.controls(creature(0, 4))
            val split = you.holds(card("Scatter // Tap") {
                layout = CardLayout.SPLIT
                face("Scatter") {
                    manaCost = "{0}"
                    typeLine = "Instant"
                    spell {
                        target = AnyTarget(count = 2, minCount = 1)
                        effect = Effects.DividedDamage(3, maxTargets = 2)
                    }
                }
                face("Tap") {
                    manaCost = "{0}"
                    typeLine = "Instant"
                    spell { effect = Effects.Tap(target(TargetFilter.Creature)) }
                }
            })
            val offers = driver.legalActions(you.id).filter { (it.action as? CastSpell)?.cardId == split.id }
            val scatter = offers.single { (it.action as CastSpell).faceIndex == 0 }
            scatter.requiresDamageDistribution shouldBe true
            scatter.totalDamageToDistribute shouldBe 3
            scatter.minDamagePerTarget shouldBe 1
            offers.single { (it.action as CastSpell).faceIndex == 1 }.requiresDamageDistribution shouldBe false

            you.casts(split, victim, opponent, paying = "{0}") {
                copy(faceIndex = 0, damageDistribution = mapOf(victim.id to 1, opponent.id to 2))
            }
            opponent.does(victim) { Effects.Exile(it) }
            victim.zone shouldBe Zone.EXILE
            opponent.life shouldBe 18
        }
        fun Game.exileAndHit(source: Obj, victim: Obj) {
            you.resolves(instant {
                val card = target(TargetFilter.CreatureInGraveyard)
                val hit = target(TargetFilter.Creature)
                effect = Effects.Pipeline {
                    val exiled = moveTracked(gather(CardSource.Entity(card)), CardDestination.ToZone(Zone.EXILE))
                    val from = exiled.asTarget
                    run(Effects.DealDamage(DynamicAmounts.powerOf(from), hit, damageSource = from))
                }
            }, source, victim)
            source.zone shouldBe Zone.EXILE
        }
        fact("a newly exiled card deals damage with deathtouch and gives its owner the life") {
            val source = opponent.controls(creature(1, 1, Keyword.DEATHTOUCH, Keyword.LIFELINK))
            you.does(source) { Effects.Destroy(it) }
            val victim = wall(4)
            exileAndHit(source, victim)
            victim.inGraveyard shouldBe true
            opponent.life shouldBe 21
            you.life shouldBe 20
        }
        for ((scope, bonus) in listOf(
            "creatures you control" to replacing(DoubleDamage(
                appliesTo = EventPattern.DamageEvent(source = creatures.youControl())
            )),
            "sources you control" to static(NoncombatDamageBonus(2)),
        )) {
            rule("108.4", "a card exiled after milling or dying gets no damage bonus for $scope") {
                opponent.controls(bonus)
                val bear = creature(2, 2, Keyword.LIFELINK)
                val milled = opponent.hasOnTopOfLibrary(bear)
                opponent.does(Patterns.Library.mill(1))
                val died = opponent.controls(bear)
                you.does(died) { Effects.Destroy(it) }
                for (card in listOf(milled, died)) {
                    val victim = wall(4)
                    exileAndHit(card, victim)
                    victim.damage shouldBe 2
                }
                opponent.life shouldBe 24
            }
            rule("108.4", "a card dealing damage from exile ignores its former controller's bonus for $scope") {
                opponent.controls(bonus)
                val source = opponent.controls(creature(2, 2))
                you.does(source) { Effects.Exile(it) }
                source.zone shouldBe Zone.EXILE
                val victim = wall(4)
                you.does(source, victim) { from, to -> Effects.DealDamage(2, to, damageSource = from) }
                victim.damage shouldBe 2
            }
            rule("608.2h", "a creature exiled to activate its own ability still gets the bonus for $scope") {
                you.controls(bonus)
                val source = you.controls(creature(2, 2) {
                    activatedAbility {
                        cost = Costs.ExileSelf
                        effect = Effects.DealDamage(2, EffectTarget.PlayerRef(Player.EachOpponent))
                    }
                })
                you.activates(source)
                resolve()
                source.zone shouldBe Zone.EXILE
                opponent.life shouldBe 16
            }
        }
        rule("120.1a", "an ability still exiles the card when its source can no longer be dealt damage") {
            val card = opponent.hasInGraveyard(creature(2, 2, Keyword.LIFELINK))
            val victim = you.controls(creature(1, 4) {
                activatedAbility {
                    cost = Costs.Free
                    val chosen = target(TargetFilter.CreatureInGraveyard)
                    effect = Effects.Pipeline {
                        val from = moveTracked(gather(CardSource.Entity(chosen)), CardDestination.ToZone(Zone.EXILE)).asTarget
                        run(Effects.DealDamage(2, EffectTarget.Self, damageSource = from))
                    }
                }
            })
            you.activates(victim, card)
            opponent.does(victim) { Effects.BecomeArtifact(it) }
            resolve()
            card.zone shouldBe Zone.EXILE
            victim.isCreature shouldBe false
            victim.damage shouldBe 0
            opponent.life shouldBe 20
        }
        fun Game.exiledAfterDying(keyword: Keyword): Obj {
            val source = opponent.controls(creature(1, 1, keyword))
            you.does(source) { Effects.Destroy(it) }
            you.does(source) { Effects.Exile(it) }
            return source
        }
        for (keyword in listOf(Keyword.INFECT, Keyword.WITHER)) {
            rule("120.3d", "the owner of a card dealing damage from exile with $keyword puts the counters on a creature") {
                val source = exiledAfterDying(keyword)
                val victim = wall(4)
                opponent.controls(enchantment {
                    triggeredAbility {
                        trigger = Triggers.a(creatures).getsCounters(CounterType.MINUS_ONE_MINUS_ONE, by = Player.You)
                        effect = gainLife()
                    }
                })
                you.does(source, victim) { from, to -> Effects.DealDamage(1, to, damageSource = from) }
                victim.counters(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 1
                victim.damage shouldBe 0
                opponent.life shouldBe 21
            }
        }
        rule("120.3b", "the owner of a card dealing damage from exile with infect gives the poison counters") {
            val source = exiledAfterDying(Keyword.INFECT)
            opponent.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.a().getsCounters(CounterType.POISON, by = Player.You, orPlayer = true)
                    effect = gainLife()
                }
            })
            you.does(source, you) { from, to -> Effects.DealDamage(1, to, damageSource = from) }
            you.counters(CounterType.POISON) shouldBe 1
            you.life shouldBe 20
            opponent.life shouldBe 21
        }
        fact("protection from a creature type prevents damage from a card of that type in exile") {
            val source = opponent.hasInExile(creature(2, 2, type = "Creature — Gorgon"))
            val shielded = you.controls(creature(3, 4) {
                keywordAbility(KeywordAbility.Protection(ProtectionScope.Subtype("Gorgon")))
            })
            you.does(source, shielded) { from, to -> Effects.DealDamage(2, to, damageSource = from) }
            shielded.damage shouldBe 0
        }
        val divider = creature(3, 9) {
            activatedAbility {
                cost = Costs.Free
                xDefinedAs = DynamicAmounts.sourcePower()
                val victims = targets(TargetFilter.Creature, minCount = 0, unlimited = true, dynamicMaxCount = DynamicAmounts.sourcePower())
                val victim = EffectTarget.IterationEntity
                effect = Effects.DividedDamage(minTargets = 0, dynamicTotal = DynamicAmounts.xValue()) then
                    Effects.ForEachTargetOf(victims, Effects.DealDamage(
                        DynamicAmounts.powerOf(victim), EffectTarget.Self, damageSource = victim,
                    ))
            }
        }
        fact("divided damage freezes power on activation while targets deal their current power back") {
            val source = you.controls(divider)
            val target = opponent.controls(creature(1, 9))
            you.activates(source, target)
            opponent.does(source, target) { a, b -> Effects.ModifyStats(2, 0, a) then Effects.ModifyStats(3, 0, b) }
            (target.damage to source.damage) shouldBe (3 to 4)
        }
        fact("damage defined by the source's power is divided before a target can leave in response") {
            val source = you.controls(divider)
            legal { you.activates(source) }
            val (one, other) = List(2) { opponent.controls(creature(1, 9)) }
            illegal { you.activates(source, one, other) }
            you.activates(source, one, other) { copy(damageDistribution = mapOf(one.id to 1, other.id to 2)) }
            opponent.does(one) { Effects.Exile(it) }
            (other.damage to source.damage) shouldBe (2 to 1)
        }
        rule("702.15c", "divided damage uses the original source's lifelink after it leaves and returns") {
            val source = you.controls(divider)
            val target = opponent.controls(creature(1, 9))
            you.does(source) { Effects.GrantKeyword(Keyword.LIFELINK, it) }
            you.activates(source, target)
            opponent.does(source) { Effects.Move(it, Zone.EXILE) then Effects.Move(it, Zone.BATTLEFIELD) }
            source.onBattlefield shouldBe true
            (source has Keyword.LIFELINK) shouldBe false
            (target.damage to source.damage) shouldBe (3 to 0)
            you.life shouldBe 23
        }
        fact("each deals its power to the other") {
            val (three, one) = you.controls(creature(3, 9)) to opponent.controls(creature(1, 9))
            you.does(three, one) { a, b -> Effects.MutualDamage(a, b, CreatureStat.POWER) }
            listOf(three.damage, one.damage) shouldBe listOf(1, 3)
        }
        fact("each deals its toughness to the other") {
            val (wide, tall) = you.controls(creature(3, 8)) to opponent.controls(creature(1, 9))
            you.does(wide, tall) { a, b -> Effects.MutualDamage(a, b, CreatureStat.TOUGHNESS) }
            listOf(tall.damage, wide.inGraveyard) shouldBe listOf(8, true)
        }
        rule("616.1", "more of it this turn, twice as much, or both in the order its recipient chooses") {
            val wall = you.controls(creature(0, 20))
            you.does(opponent) { Effects.DoubleDamageToPlayer(it) }
            you.resolves(damageSpell(1), opponent)
            opponent.life shouldBe 18
            you.does(Effects.AmplifyDamageThisTurn(Amount.Fixed(2), EventPattern.DamageEvent()))
            you.resolves(damageSpell(1), wall)
            wall.damage shouldBe 3
            you.resolves(damageSpell(1), opponent)
            decision!!.playerId shouldBe opponent.id
        }
        fact("a bonus for a player's sources") {
            val wall = opponent.controls(creature(0, 20))
            you.does(Effects.GrantDamageBonus(2))
            you.resolves(damageSpell(1), wall)
            opponent.resolves(damageSpell(1), wall)
            wall.damage shouldBe 4
        }
        fact("healed") {
            val wall = wall()
            you.resolves(damageSpell(3), wall)
            you.does(wall) { Effects.HealDamage(it) }
            wall.damage shouldBe 0
        }
        rule("609.7a", "twice as much, the next time a source of your choice deals any") {
            val bear = you.controls(creature(2, 2))
            fun bites() = you.does(bear, opponent) { from, to -> Effects.DealDamage(2, to, damageSource = from) }
            you.does(Effects.Pipeline { run(Effects.DoubleNextDamageFrom(chooseDamageSource(Filter.Creature).asTarget)) })
            if (decision != null) choose(bear)
            bites()
            opponent.life shouldBe 16
            bites()
            opponent.life shouldBe 14
        }
        fact("a source-specific multiplier doubles every hit from that permanent this turn") {
            val bear = you.controls(creature(2, 2))
            val other = you.controls(creature(2, 2))
            you.does(bear) { Effects.DoubleDamageThisTurn(EventPattern.DamageEvent(), onlyFromSource = it) }
            for (source in listOf(bear, other, bear)) {
                you.does(source, opponent) { from, to -> Effects.DealDamage(2, to, damageSource = from) }
            }
            opponent.life shouldBe 10
        }
        fact("the next combat damage multiplier ignores a previous hit and expires after first strike") {
            val striker = you.controls(creature(2, 2, Keyword.DOUBLE_STRIKE))
            you.does(striker) { Effects.DoubleNextDamageFrom(it, DamageType.Combat) }
            you.does(striker, opponent) { from, to -> Effects.DealDamage(1, to, damageSource = from) }
            opponent.life shouldBe 19
            attack(striker)
            advanceTo(Step.POSTCOMBAT_MAIN)
            opponent.life shouldBe 13
        }
        rule("120.10", "and counting the excess") {
            val bear = opponent.controls(creature(2, 2))
            you.does(bear) { target ->
                Effects.Pipeline {
                    val excess = runStoringNumber { Effects.DealDamage(5, target, excessDamageVariable = it) }
                    run(Effects.GainLife(excess.amount))
                }
            }
            you.life shouldBe 23
        }
        rule("120.3", "to a planeswalker that is also a creature takes its loyalty and is marked on it") {
            val walker = opponent.controls(planeswalker(6))
            opponent.does(walker) { Effects.BecomeCreature(it, 2, 4) }
            you.resolves(damageSpell(3), walker)
            (walker.counters(CounterType.LOYALTY) to walker.damage) shouldBe (3 to 3)
            you.resolves(damageSpell(1), walker)
            walker.inGraveyard shouldBe true
        }
        rule("120.3", "in combat too, and with deathtouch kills it as the creature it is") {
            val walker = opponent.controls(planeswalker(6))
            opponent.does(walker) { Effects.BecomeCreature(it, 2, 4) }
            val biter = you.controls(creature(1, 1, Keyword.DEATHTOUCH))
            attack(biter, defender = opponent)
            block(walker to biter)
            combatDamage()
            walker.inGraveyard shouldBe true
        }
        rule("120.10", "to a planeswalker creature is excess by whichever of the two is more") {
            val walker = opponent.controls(planeswalker(4))
            opponent.does(walker) { Effects.BecomeCreature(it, 2, 2) }
            you.does(walker) { target ->
                Effects.Pipeline {
                    val excess = runStoringNumber { Effects.DealDamage(5, target, excessDamageVariable = it) }
                    run(Effects.GainLife(excess.amount))
                }
            }
            you.life shouldBe 23
        }
        rule("120.3", "to a planeswalker creature is remembered once, whatever its results") {
            val walker = opponent.controls(planeswalker(6))
            opponent.does(walker) { Effects.BecomeCreature(it, 2, 9) }
            you.resolves(damageSpell(2), walker)
            you.does(walker) { Effects.GainLife(DynamicAmounts.damageDealtToThisTurn(it as EffectTarget.SingleEntity)) }
            you.life shouldBe 22
        }
        rule("120.10", "excess dealt to its controller instead is by whichever of the two is more") {
            val walker = opponent.controls(planeswalker(2))
            opponent.does(walker) { Effects.BecomeCreature(it, 6, 6) }
            you.does(walker) { Effects.DealDamageExcessToController(Amount.Fixed(4), it) }
            (walker.inGraveyard to opponent.life) shouldBe (true to 18)
        }
        rule("701.14a", "each creature fighting a different one") {
            val mine = List(2) { you.controls(creature(1, 9)) }
            val theirs = List(2) { opponent.controls(creature(1, 9)) }
            you.does(Effects.Pipeline { run(Effects.FightPairs(gather(Filter.Creature.youControl()), gather(Filter.Creature.opponentControls()))) })
            (mine + theirs).map { it.damage } shouldBe listOf(1, 1, 1, 1)
        }
        fact("a fight is announced once for each creature, the second as the other half of the first") {
            val (mine, theirs) = you.controls(creature(1, 9)) to opponent.controls(creature(2, 9))
            you.does(mine, theirs) { a, b -> Effects.Fight(a, b) }
            driver.events.filterIsInstance<CreatureFoughtEvent>().map { it.creatureId to it.second }.distinct() shouldBe
                listOf(mine.id to false, theirs.id to true)
        }
        fact("as though with wither, to creatures but not to players") {
            you.controls(static(DamageAsThoughSourceHad(Keyword.WITHER)))
            val bear = opponent.controls(creature(4, 4))
            you.resolves(damageSpell(2), bear)
            you.resolves(damageSpell(2), opponent)
            (bear.stats to bear.damage) shouldBe ((2 to 2) to 0)
            opponent.life shouldBe 18
        }
        fact("as though with infect, but only to you") {
            opponent.controls(static(DamageAsThoughSourceHad(Keyword.INFECT, AsThoughDamageRecipients.YOU)))
            val bear = you.controls(creature(3, 3))
            you.resolves(damageSpell(2), opponent)
            you.resolves(damageSpell(2), bear)
            listOf(opponent.life, opponent.counters(CounterType.POISON), bear.damage) shouldBe listOf(20, 2, 2)
        }
        rule("601.2d", "divided among any number of targets") {
            val (one, other) = List(2) { opponent.controls(creature(0, 9)) }
            you.casts(instant("{X}") {
                target = AnyTarget(minCount = 0, unlimited = true, dynamicMaxCount = DynamicAmounts.xValue())
                effect = Effects.DividedDamage(total = 0, dynamicTotal = DynamicAmounts.xValue())
            }, one, other, opponent, x = 5) { copy(damageDistribution = mapOf(one.id to 1, other.id to 1, opponent.id to 3)) }
            resolve()
            listOf(one.damage, other.damage, opponent.life) shouldBe listOf(1, 1, 17)
        }
    }

    section("Dividing a total that has changed by the time it is dealt") {
        val lands = DynamicAmounts.landsYouControl()
        val divided = Effects.DividedDamage(dynamicTotal = lands)
        fun Section.locked(words: String, aimAt: Game.(Obj) -> Unit) = rule("601.2d", "$words with one target deals it what the total was as it was announced") {
            for (later in listOf(0, 1, 5)) {
                val mine = List(3) { you.controls(land()) }
                val wall = opponent.controls(creature(0, 9))
                aimAt(wall)
                mine.forEach { it.putInto(Zone.GRAVEYARD) }
                val now = List(later) { you.controls(land()) }
                resolve()
                wall.damage shouldBe 3
                now.forEach { it.putInto(Zone.GRAVEYARD) }
            }
        }
        locked("a spell") { wall ->
            you.casts(instant { targets(TargetFilter.Creature, minCount = 0, unlimited = true, dynamicMaxCount = lands); effect = divided }, wall)
        }
        locked("an activated ability") { wall ->
            you.activates(you.controls(artifact { activatedAbility {
                cost = Costs.Free
                targets(TargetFilter.Creature, minCount = 0, unlimited = true, dynamicMaxCount = lands)
                effect = divided
            } }), wall)
        }
        locked("a triggered ability") { wall ->
            you.casts(artifact { triggeredAbility {
                trigger = Triggers.self.enters()
                targets(TargetFilter.Creature, minCount = 0, unlimited = true, dynamicMaxCount = lands)
                effect = divided
            } })
            resolveTop()
            chooseTargets(wall)
        }
    }

    section("Preventing it") {
        rule("615.7", "the next so much, used up as it is prevented") {
            val wall = wall()
            you.does(wall) { Effects.PreventNextDamage(3, it) }
            repeat(2) { you.resolves(damageSpell(2), wall) }
            wall.damage shouldBe 1
        }
        fact("all combat damage this turn") {
            val attacker = you.controls(creature(3, 3))
            you.does(Effects.PreventAllCombatDamage())
            attack(attacker)
            combatDamage()
            opponent.life shouldBe 20
            you.resolves(damageSpell(1), opponent)
            opponent.life shouldBe 19
        }
        fact("all but some of the next damage") {
            val attacker = opponent.controls(creature(5, 5))
            you.does(Effects.PreventNextDamageLeavingAmount(Amount.Fixed(1)))
            choose(attacker)
            opponent.does(attacker, you) { a, p -> Effects.DealDamage(5, p, damageSource = a) }
            you.life shouldBe 19
        }
        rule("615.12", "damage that can't be prevented gets through") {
            val wall = wall()
            you.does(wall) { Effects.PreventNextDamage(5, it) }
            you.does(Effects.DamageCantBePreventedThisTurn())
            you.resolves(damageSpell(2), wall)
            wall.damage shouldBe 2
        }
        rule("615.12", "so does damage to one target chosen for it") {
            val (safe, doomed) = wall() to wall()
            listOf(safe, doomed).forEach { wall -> you.does(wall) { Effects.PreventNextDamage(5, it) } }
            you.does(doomed) { Effects.DamageCantBePreventedThisTurn(it) }
            listOf(safe, doomed).forEach { you.resolves(damageSpell(2), it) }
            listOf(safe.damage, doomed.damage) shouldBe listOf(0, 2)
        }
        rule("615.1", "to and from one attacker") {
            val maze = you.controls(creature(0, 5))
            val attacker = opponent.controls(creature(3, 3))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            attack(attacker)
            you.does(attacker) { Effects.PreventCombatDamageToAndBy(it) }
            block(maze to attacker)
            combatDamage()
            maze.damage shouldBe 0
        }
        rule("615.7", "divided as you choose") {
            val (one, two) = wall() to wall()
            you.casts(instant { target = TargetObject(count = 2, filter = TargetFilter.Creature); effect = Effects.PreventDamage(amount = Amount.Fixed(5), dividedAmongTargets = true) }, one, two) {
                copy(damageDistribution = mapOf(one.id to 1, two.id to 4))
            }
            resolve()
            for (wall in listOf(one, two)) you.resolves(damageSpell(4), wall)
            (one.damage to two.damage) shouldBe (3 to 0)
        }
        fact("to you and what you control, or gaining that much life") {
            val wall = wall()
            you.does(Effects.PreventDamage(toGroup = Filter.Permanent.youControl(), alsoToYou = true))
            for (it in listOf(you, wall)) opponent.resolves(damageSpell(2), it)
            (you.life to wall.damage) shouldBe (20 to 0)
            val attacker = opponent.controls(creature(3, 3))
            opponent.does(Effects.PreventDamage(direction = PreventionDirection.FromTarget, sources = PreventionSourceFilter.Matching(Filter.Creature), gainLifeFromPrevented = true))
            opponent.does(attacker, opponent) { a, p -> Effects.DealDamage(3, p, damageSource = a) }
            opponent.life shouldBe 23
        }
        rule("615.1", "half of it, rounded down, or none though something happens") {
            for ((half, lost, gained) in listOf(Triple(true, 3, 0), Triple(false, 5, 5))) {
                val before = you.life
                val shooter = opponent.controls(creature(1, 1))
                you.does(
                    if (half) Effects.PreventDamage(sources = PreventionSourceFilter.Chosen(), nextInstanceOnly = true, halve = true)
                    else Effects.PreventDamage(sources = PreventionSourceFilter.Chosen(), stillDealt = true, onPrevented = Effects.DealDamage(DynamicAmounts.preventedDamage(), EffectTarget.ControllerOfTriggeringEntity)),
                )
                choose(shooter)
                val theirs = opponent.life
                opponent.does(shooter, you) { a, p -> Effects.DealDamage(5, p, damageSource = a) }
                resolve()
                (before - you.life to theirs - opponent.life) shouldBe (lost to gained)
            }
        }
        fact("only what it would deal to players") {
            val (attacker, blocker) = you.controls(creature(3, 3)) to opponent.controls(creature(0, 9))
            you.does(attacker) { Effects.PreventDamage(it, PreventionDirection.FromTarget, combatOnly = true, toPlayersOnly = true) }
            attack(attacker)
            block(blocker to attacker)
            combatDamage()
            blocker.damage shouldBe 3
        }
        rule("615.12", "not at all, for this damage") {
            val wall = wall()
            you.does(wall) { Effects.PreventNextDamage(9, it) }
            you.does(wall) { Effects.DealDamage(4, it, cantBePrevented = true) }
            wall.damage shouldBe 4
            you.does(wall) { Effects.DealDamage(Amount.Fixed(4), it, creatureDamageCantBePreventedOrRedirected = true) }
            wall.damage shouldBe 8
        }
    }

    section("Moving it elsewhere") {
        rule("120.4a", "the excess to its controller") {
            val bear = opponent.controls(creature(2, 2))
            you.does(bear) { Effects.DealDamageExcessToController(Amount.Fixed(5), it) }
            (bear.zone to opponent.life) shouldBe (Zone.GRAVEYARD to 17)
        }
        fact("everything a spell would deal this turn, to its controller") {
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            val spell = opponent.casts(sorcery { val t = target(Targets.Any); effect = Effects.DealDamage(Amount.Fixed(2), t) then Effects.DealDamage(Amount.Fixed(3), t) }, you)
            you.resolves(targeting(TargetFilter.SorcerySpellOnStack) { Effects.RedirectNextDamage(emptyList(), EffectTarget.TargetController, scope = RedirectScope.CONTINUOUS, fromSource = it) }, spell)
            (you.life to opponent.life) shouldBe (20 to 15)
        }
        fact("damage to creatures, if you want it") {
            val wall = wall()
            you.does(Effects.RedirectNextDamage(emptyList(), EffectTarget.Controller, scope = RedirectScope.CONTINUOUS, protectedFilter = Filter.Creature, optional = true))
            for (take in listOf(true, false)) {
                opponent.casts(damageSpell(2), wall)
                resolveTop()
                if (take) yes() else no()
            }
            (you.life to wall.damage) shouldBe (18 to 2)
        }
        fact("all of it a source deals next, to its own controller") {
            val attacker = opponent.controls(creature(3, 3, Keyword.TRAMPLE))
            val blocker = you.controls(creature(0, 1))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            you.does(Effects.RedirectDamageFromChosenSource(null, null, scope = RedirectScope.NEXT_BATCH))
            choose(attacker)
            attack(attacker)
            block(blocker to attacker)
            combatDamage()
            listOf(you.life, blocker.damage, opponent.life) shouldBe listOf(20, 0, 17)
        }
        rule("614.9", "the next damage to you is dealt to a creature instead") {
            val wall = wall()
            you.does(wall) { Effects.RedirectNextDamage(listOf(EffectTarget.Controller), redirectTo = it) }
            opponent.resolves(damageSpell(3), you)
            opponent.resolves(damageSpell(1), you)
            wall.damage shouldBe 3
            you.life shouldBe 19
        }
        fact("damage from a source of your choice") {
            val wall = wall()
            val shooter = opponent.controls(creature(1, 1) {
                activatedAbility { cost = Costs.Free; val t = target(Targets.Any); effect = Effects.DealDamage(2, t) }
            })
            you.does(wall) { Effects.RedirectDamageFromChosenSource(EffectTarget.Controller, it) }
            choose(shooter)
            opponent.activates(shooter, you)
            resolve()
            you.life shouldBe 20
            wall.damage shouldBe 2
        }
        fact("a creature's combat damage hits its own controller") {
            val attacker = opponent.controls(creature(3, 3))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            you.does(attacker) { Effects.RedirectCombatDamageToController(it) }
            attack(attacker)
            combatDamage()
            listOf(you.life, opponent.life) shouldBe listOf(20, 17)
        }
    }

    section("Surviving it") {
        rule("701.19a", "a regeneration shield taps it, heals it and removes it from combat, attacking or blocking, once") {
            val (attacker, blocker) = you.controls(creature(3, 3)) to opponent.controls(creature(3, 3))
            val both = listOf(attacker, blocker)
            you.resolves(damageSpell(1), blocker)
            for (troll in both) you.does(troll) { Effects.Regenerate(it) }
            attack(attacker)
            block(blocker to attacker)
            for (troll in both) you.does(troll) { Effects.Destroy(it) }
            combatDamage()
            both.map { listOf(it.onBattlefield, it.isTapped, it.damage == 0) } shouldBe List(2) { listOf(true, true, true) }
            opponent.life shouldBe 20
            for (troll in both) you.does(troll) { Effects.Destroy(it) }
            both.map { it.inGraveyard } shouldBe listOf(true, true)
        }
        rule("701.19c", "unless it can't be regenerated") {
            val troll = you.controls(creature(2, 2))
            you.does(troll) { Effects.Regenerate(it) }
            you.does(troll) { Effects.CantBeRegenerated(it) }
            you.does(troll) { Effects.Destroy(it) }
            troll.inGraveyard shouldBe true
        }
        fact("a shield that removes the damage instead of destroying it") {
            val bear = you.controls(creature(2, 2))
            you.does(bear) { Effects.RemoveDamageShield(it) }
            you.resolves(damageSpell(2), bear)
            bear.onBattlefield shouldBe true
            bear.damage shouldBe 0
            you.does(bear) { Effects.RemoveDamageShield(it) }
            you.resolves(damageSpell(1), bear)
            for (survives in listOf(true, false)) {
                you.resolves(destroySpell, bear)
                (bear.onBattlefield to bear.damage) shouldBe (survives to 0)
            }
        }
        fact("exiled if it would die") {
            val bear = you.controls(creature(2, 2))
            you.does(bear) { Effects.MarkExileOnDeath(it) }
            you.does(bear) { Effects.Destroy(it) }
            bear.zone shouldBe Zone.EXILE
        }
        fact("all Equipment on it destroyed") {
            val bear = you.controls(creature(2, 2))
            val sword = you.controls(equipment())
            you.activates(sword, bear)
            resolve()
            you.does(bear) { Effects.DestroyAllEquipmentOnTarget(it) }
            sword.inGraveyard shouldBe true
            bear.onBattlefield shouldBe true
        }
        rule("701.19a", "regenerating, with something that happens when it does") {
            val golem = you.controls(creature(3, 3))
            you.does(golem) { Effects.Regenerate(it, whenRegenerated = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.TriggeringEntity)) }
            golem.stats shouldBe (3 to 3)
            opponent.resolves(destroySpell, golem)
            golem.stats shouldBe (2 to 2)
        }
    }

    section("Counting it") {
        fact("so much for each card still where it was put") {
            repeat(2) { you.hasOnTopOfLibrary(land()) }
            you.does(Effects.Pipeline {
                val exiled = gather(CardSource.TopOfLibrary(2))
                exile(exiled)
                run(Effects.DealDamagePerCardStillIn(exiled, damagePerEntity = 2))
            })
            opponent.life shouldBe 16
        }
        fact("each player draws for the damage they dealt it") {
            val wurm = you.controls(creature(5, 9) {
                triggeredAbility { trigger = Triggers.self.leaves(); effect = Effects.EachPlayerDrawsForDamageDealtToSource() }
            })
            you.resolves(damageSpell(1), wurm)
            opponent.resolves(damageSpell(3), wurm)
            you.does(wurm) { Effects.Destroy(it) }
            listOf(you.hand.size, opponent.hand.size) shouldBe listOf(1, 3)
        }
        fact("exiling cards from the top until a cheap one, taking damage for each") {
            val cheap = you.hasOnTopOfLibrary(artifact("{1}"))
            val dear = you.hasOnTopOfLibrary(artifact("{5}"))
            you.does(Effects.ExileFromTopRepeating(repeatIfManaValueAtLeast = 4, damagePerCard = 1))
            listOf(cheap.zone, dear.zone) shouldBe listOf(Zone.HAND, Zone.HAND)
            you.life shouldBe 18
        }
    }


    section("Preventing it by source") {
        val bolt = damageSpell(3)
        rule("615.1", "from sources of a kind") {
            you.does(Effects.PreventDamage(direction = PreventionDirection.FromTarget, sources = PreventionSourceFilter.Matching(creatures)))
            val bear = opponent.controls(creature(2, 2))
            opponent.does(bear, you) { from, to -> Effects.DealDamage(2, to, damageSource = from) }
            you.life shouldBe 20
            opponent.resolves(bolt, you)
            you.life shouldBe 17
        }
        fact("the chosen color applies to new sources and changes of color before damage") {
            val turnsRed = you.controls(creature(2, 2, cost = "{U}"))
            val turnsBlue = you.controls(creature(4, 4, cost = "{R}"))
            opponent.does(Effects.ChooseColorThen(Effects.PreventDamage(
                direction = PreventionDirection.FromTarget,
                sources = PreventionSourceFilter.Matching(anything.withChosenColor())
            )))
            chooseColor(Color.RED)
            you.resolves(damageSpell(3, "{R}"), opponent)
            opponent.life shouldBe 20
            you.resolves(damageSpell(1, "{U}"), opponent)
            opponent.life shouldBe 19
            val newcomer = you.resolves(creature(3, 3, Keyword.HASTE, cost = "{R}"))
            you.does(turnsRed) { Effects.ChangeColor(it, setOf(Color.RED)) }
            you.does(turnsBlue) { Effects.ChangeColor(it, setOf(Color.BLUE)) }
            attack(turnsRed, turnsBlue, newcomer)
            combatDamage()
            opponent.life shouldBe 15
        }
        fact("each targeted source is stopped only in combat and only this turn") {
            val (one, two, other) = listOf(1, 2, 4).map { you.controls(creature(it, it)) }
            attack(one, two, other)
            opponent.resolves(instant("{X}") {
                targets(TargetFilter.Creature, exactly = DynamicAmounts.xValue())
                effect = Effects.ForEachTarget(
                    Effects.PreventAllDamageDealtBy(EffectTarget.ContextTarget(0), scope = PreventionScope.CombatOnly)
                )
            }, one, two, x = 2)
            you.does(one, opponent) { from, to -> Effects.DealDamage(1, to, damageSource = from) }
            opponent.life shouldBe 19
            combatDamage()
            opponent.life shouldBe 15
            advanceTo(Step.PRECOMBAT_MAIN, you)
            attack(one, two)
            combatDamage()
            opponent.life shouldBe 12
        }
        rule("615.1", "only combat damage, to one creature") {
            val attacker = you.controls(creature(2, 9))
            attack(attacker)
            block(opponent.controls(creature(3, 9)) to attacker)
            you.does(attacker) { Effects.PreventDamage(target = it, combatOnly = true) }
            opponent.resolves(damageSpell(1), attacker)
            combatDamage()
            attacker.damage shouldBe 1
        }
        rule("615.1", "from one creature, or one source of your choice") {
            val (bear, wolf) = List(2) { opponent.controls(creature(2, 2)) }
            fun bites(from: Obj) = opponent.does(from, you) { source, to -> Effects.DealDamage(2, to, damageSource = source) }
            you.does(bear) { Effects.PreventDamage(sources = PreventionSourceFilter.Specific(it)) }
            bites(bear)
            you.life shouldBe 20
            bites(wolf)
            you.life shouldBe 18
            you.does(Effects.PreventDamage(sources = PreventionSourceFilter.Chosen()))
            choose(wolf)
            bites(wolf)
            you.life shouldBe 18
        }
        rule("615.1", "from whatever targets it") {
            val bear = you.controls(creature(2, 9))
            you.does(bear) { Effects.PreventDamage(target = it, sources = PreventionSourceFilter.TargetingRecipient) }
            opponent.resolves(bolt, bear)
            bear.damage shouldBe 0
            opponent.does(Effects.ForEachInGroup(Group(creatures)) { Effects.DealDamage(1, it) })
            bear.damage shouldBe 1
        }
        rule("609.7", "by a source chosen as the ability resolves, after the Aura that did it is gone") {
            val bear = you.controls(creature(2, 2))
            val armor = you.resolves(aura { activatedAbility {
                cost = Costs.SacrificeSelf
                effect = Effects.Pipeline {
                    val source = chooseDamageSource()
                    run(Effects.PreventDamage(target = EffectTarget.EnchantedCreature, sources = PreventionSourceFilter.Specific(source.asTarget), nextInstanceOnly = true))
                }
            } }, bear)
            val archer = opponent.controls(creature(3, 3))
            you.activates(armor)
            resolve()
            chooseOption(archer.name!!)
            opponent.does(bear, archer) { it, by -> Effects.DealDamage(2, it, damageSource = by) }
            bear.damage shouldBe 0
            bear.onBattlefield shouldBe true
        }
    }
})
