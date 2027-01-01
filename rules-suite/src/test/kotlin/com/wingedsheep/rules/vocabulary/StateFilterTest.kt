package com.wingedsheep.rules.vocabulary

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.state.components.identity.RoomFaceId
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
import com.wingedsheep.sdk.scripting.predicates.*
import com.wingedsheep.sdk.scripting.predicates.StatePredicate as It

/** What each word of a filter about an object's situation matches: "tapped", "attacking", "dealt damage this turn". */
class StateFilterTest : RulesTest({

    val tapAbility = It.HasActivatedAbilities(tapInCost = TapSymbolInCost.WITH)
    fun tapForLife() = grantedActivatedAbility { cost = Costs.Tap; effect = gainLife() }
    fun teaching() = aura { staticAbility { ability = GrantActivatedAbility(tapForLife(), GroupFilter.attachedCreature()) } }

    section("Status") {
        fact("tapped and untapped") {
            val tapped = you.controls(creature(1, 1), tapped = true)
            val untapped = you.controls(creature(1, 1))
            matching(It.IsTapped) shouldBe setOf(tapped)
            matching(It.IsUntapped) shouldBe setOf(untapped)
            matching(It.Not(It.IsTapped)) shouldBe setOf(untapped)
            matching(It.Or(listOf(It.IsTapped, It.IsUntapped))) shouldBe setOf(tapped, untapped)
            matching(It.And(listOf(It.IsTapped, It.IsUntapped))) shouldBe emptySet()
        }
        fact("which zone it is in") {
            val here = you.controls(creature(1, 1))
            val gone = you.hasInGraveyard(creature(1, 1))
            matching(It.IsOnBattlefield) shouldBe setOf(here)
            matching(It.InZone(Zone.GRAVEYARD)) shouldBe setOf(gone)
        }
        fact("which counters it has") {
            val grown = you.controls(creature(1, 1)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 2)
            val charged = you.controls(artifact()).withCounters(CounterType.CHARGE, 1)
            you.controls(creature(1, 1))
            matching(It.HasAnyCounter) shouldBe setOf(grown, charged)
            matching(It.HasCounter(CounterType.PLUS_ONE_PLUS_ONE, 2)) shouldBe setOf(grown)
            matching(It.HasCounter(CounterType.CHARGE, 2)) shouldBe emptySet()
        }
        rule("614.17b", "which can have counters of a kind put on them") {
            val bear = you.controls(creature(1, 1))
            val sealed = you.controls(creature(1, 1) { flags(AbilityFlag.CANT_RECEIVE_COUNTERS) })
            val pure = you.controls(creature(1, 1) { staticAbility { ability = CantReceiveCounters(GroupFilter.source()) } })
            val able = matching(It.CanReceiveCounter(CounterType.PLUS_ONE_PLUS_ONE))
            (bear in able) shouldBe true
            able.none { it == sealed || it == pure } shouldBe true
        }
        fact("face down or face up") {
            val hidden = you.casts(creature(5, 5, cost = "{6}") { keywordAbility(KeywordAbility.morph("{1}")) }, paying = "{3}") {
                copy(castFaceDown = true)
            }
            resolve()
            val plain = you.controls(creature(1, 1))
            matching(It.IsFaceDown) shouldBe setOf(hidden)
            (plain in matching(It.IsFaceUp)) shouldBe true
            matching(It.HasMorphAbility) shouldBe setOf(hidden)
        }
        fact("which player's thing it is") {
            val mine = you.controls(creature(1, 1))
            val theirs = opponent.controls(creature(1, 1))
            val stolen = opponent.controls(creature(1, 1))
            you.resolves(targeting(TargetFilter.Creature) { Effects.GainControl(it) }, stolen)
            fun ours(predicate: ControllerPredicate, knowing: Knowing = { this }) =
                matching(predicate, knowing = knowing).filter { it.onBattlefield }.toSet()
            ours(ControllerPredicate.ControlledByYou) shouldBe setOf(mine, stolen)
            ours(ControllerPredicate.ControlledByOpponent) shouldBe setOf(theirs)
            ours(ControllerPredicate.ControlledByAny) shouldBe setOf(mine, theirs, stolen)
            ours(ControllerPredicate.ControlledByActivePlayer) shouldBe setOf(mine, stolen)
            ours(ControllerPredicate.OwnedByYou) shouldBe setOf(mine)
            ours(ControllerPredicate.OwnedByOpponent) shouldBe setOf(theirs, stolen)
            ours(ControllerPredicate.Not(ControllerPredicate.OwnedByOpponent)) shouldBe setOf(mine)
            ours(ControllerPredicate.And(listOf(ControllerPredicate.ControlledByYou, ControllerPredicate.OwnedByOpponent))) shouldBe setOf(stolen)
            ours(ControllerPredicate.Or(listOf(ControllerPredicate.ControlledByOpponent, ControllerPredicate.OwnedByOpponent))) shouldBe setOf(theirs, stolen)
            ours(ControllerPredicate.ControlledByTargetPlayer, targeting(opponent)) shouldBe setOf(theirs)
            ours(ControllerPredicate.ControlledByTargetOpponent, targeting(opponent)) shouldBe setOf(theirs)
            ours(ControllerPredicate.OwnedByTargetPlayer, targeting(opponent)) shouldBe setOf(theirs, stolen)
            ours(ControllerPredicate.ControlledByTriggeringPlayer, about(player = opponent)) shouldBe setOf(theirs)
            ours(ControllerPredicate.OwnedByTriggeringPlayer, about(player = opponent)) shouldBe setOf(theirs, stolen)
            ours(ControllerPredicate.ControlledByReferencedPlayer(EffectTarget.ContextTarget(0)), targeting(opponent)) shouldBe setOf(theirs)
            ours(ControllerPredicate.OwnedByReferencedPlayer(EffectTarget.ContextTarget(0)), targeting(opponent)) shouldBe setOf(theirs, stolen)
        }
        fact("its place among the creatures") {
            val runt = opponent.controls(creature(1, 1, cost = "{5}"))
            val small = you.controls(creature(2, 2, cost = "{1}"))
            val big = you.controls(creature(4, 4, cost = "{3}"))
            matching(It.HasGreatestPower) shouldBe setOf(big, runt)
            matching(It.HasLeastPower) shouldBe setOf(small, runt)
            matching(It.HasLeastPowerAmongAllCreatures) shouldBe setOf(runt)
            matching(It.HasGreatestManaValueAmongAllCreatures) shouldBe setOf(runt)
            matching(It.HasLeastManaValueAmong(Filter.Creature)) shouldBe setOf(small)
        }
        fact("its abilities") {
            val forest = you.controls(land("Basic Land — Forest"))
            val pinger = you.controls(creature(1, 1) { activatedAbility { cost = Costs.Tap; effect = gainLife() } })
            val spy = you.controls(creature(1, 1) { keywordAbility(KeywordAbility.disguise("{1}")) })
            matching(It.HasManaAbility) shouldBe setOf(forest)
            matching(It.HasActivatedAbilities(1, excludeManaAbilities = true)) shouldBe setOf(pinger)
            matching(It.HasActivatedAbilities(1)) shouldBe setOf(pinger, forest)
            matching(It.HasDisguiseAbility) shouldBe setOf(spy)
        }
        rule("107.5", "whether an activated ability of its has {T} in the cost") {
            val pinger = you.controls(creature(1, 1) {
                activatedAbility { cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap); effect = gainLife() }
            })
            val dork = you.controls(creature(1, 1) {
                activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddMana(Color.GREEN) }
            })
            val forest = you.controls(land("Basic Land — Forest"))
            val untapper = you.controls(creature(1, 1) { activatedAbility { cost = Costs.Untap; effect = gainLife() } })
            val conductor = you.controls(creature(1, 1) {
                activatedAbility { cost = Costs.TapPermanents(1, Filter.Creature); effect = gainLife() }
            })
            val cycler = you.controls(creature(1, 1) { keywordAbility(KeywordAbility.cycling("{2}")) })
            val vehicle = you.controls(permanent("Artifact — Vehicle") { power = 2; toughness = 2; keywordAbility(KeywordAbility.crew(1)) })
            you.controls(creature(1, 1))
            matching(tapAbility) shouldBe setOf(pinger, dork, forest)
            matching(It.HasActivatedAbilities(excludeManaAbilities = true, tapInCost = TapSymbolInCost.WITH)) shouldBe setOf(pinger)
            matching(It.HasActivatedAbilities(tapInCost = TapSymbolInCost.WITHOUT)) shouldBe setOf(untapper, conductor, cycler, vehicle)
        }
        rule("113.10", "a {T} ability it was given counts, and one it lost doesn't") {
            fun pinger(text: CardBuilder.() -> Unit = {}) = creature(1, 1) { activatedAbility { cost = Costs.Tap; effect = gainLife() }; text() }
            val printed = you.controls(pinger())
            val copier = you.controls(creature(2, 2))
            val taught = you.controls(creature(2, 2))
            val enchanted = you.controls(creature(2, 2))
            val stripped = you.controls(pinger())
            val hidden = you.casts(pinger { keywordAbility(KeywordAbility.morph("{1}")) }, paying = "{3}") { copy(castFaceDown = true) }
            resolve()
            matching(tapAbility) shouldBe setOf(printed, stripped)
            you.does(printed) { Effects.EachPermanentBecomesCopyOfTarget(it, affected = EffectTarget.SpecificEntity(copier.id)) }
            you.does(taught) { Effects.GrantActivatedAbility(tapForLife(), it) }
            val lesson = you.resolves(teaching(), enchanted)
            you.does(stripped) { Effects.RemoveAllAbilities(it) }
            matching(tapAbility) shouldBe setOf(printed, copier, taught, enchanted)
            you.resolves(destroySpell, lesson)
            matching(tapAbility) shouldBe setOf(printed, copier, taught)
            val lecture = you.controls(enchantment { staticAbility { ability = GrantActivatedAbility(tapForLife(), GroupFilter.AllCreaturesYouControl) } })
            matching(tapAbility) shouldBe setOf(printed, copier, taught, enchanted, stripped, hidden)
            you.resolves(destroySpell, lecture)
            advanceToNextTurn()
            matching(tapAbility) shouldBe setOf(printed, copier, stripped)
        }
        fact("a Licid that is an Aura has lost the {T} ability that made it one") {
            val bear = you.controls(creature(2, 2))
            val licid = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.Tap
                    val host = target(TargetFilter.Creature)
                    effect = Effects.BecomeAura(Filter.Creature, host, endCost = ManaCost.parse("{1}"))
                }
            })
            matching(tapAbility) shouldBe setOf(licid)
            you.activates(licid, bear)
            resolve()
            matching(tapAbility) shouldBe emptySet()
            you.takes("{1}") { IgnoreStaticEffect(it, licid.id, PaymentStrategy.FromPool) }
            matching(tapAbility) shouldBe setOf(licid)
        }
        fact("an ability given to whatever has a {T} ability asks only about the others") {
            val pinger = you.controls(creature(1, 1) { activatedAbility { cost = Costs.Tap; effect = gainLife() } })
            val plain = you.controls(creature(1, 1))
            you.controls(enchantment {
                staticAbility {
                    ability = GrantActivatedAbility(
                        grantedActivatedAbility { cost = Costs.Free; effect = gainLife() },
                        GroupFilter(Filter.Creature.withStatePredicate(tapAbility)),
                    )
                }
            })
            matching(tapAbility) shouldBe setOf(pinger)
            (plain in matching(It.HasActivatedAbilities())) shouldBe false
        }
        rule("608.2b", "a target chosen for its {T} ability must still have one as the spell resolves") {
            val bear = you.controls(creature(2, 2), tapped = true)
            val rouse = targeting(TargetFilter.Creature.withActivatedAbilities(tapInCost = TapSymbolInCost.WITH)) { Effects.Untap(it) }
            illegal { you.casts(rouse, bear) }
            val lesson = you.resolves(teaching(), bear)
            you.casts(rouse, bear)
            opponent.resolves(destroySpell, lesson)
            resolve()
            bear.isTapped shouldBe true
            you.resolves(teaching(), bear)
            you.resolves(rouse, bear)
            bear.isTapped shouldBe false
        }
        fact("its controller's situation") {
            val mine = you.controls(creature(1, 1))
            opponent.controls(creature(1, 1))
            you.controls(land("Basic Land — Island"))
            matching(Filter.Creature.copy(statePredicates = listOf(
                It.ControllerMeets(Conditions.YouControl(Filter.Land.withSubtype("Island")))
            ))) shouldBe setOf(mine)
        }
    }

    section("Attachments") {
        rule("303.4", "enchanted by a creature that became an Aura") {
            val host = you.controls(creature(1, 1))
            val licid = you.controls(creature(1, 1) { activatedAbility {
                cost = Costs.Free
                val it = target(TargetFilter.Creature)
                effect = Effects.BecomeAura(Filter.Creature, it, endCost = ManaCost.parse("{1}"))
            } })
            you.controls(enchantment { staticAbility { ability = ModifyStats(1, 1, GroupFilter(Filter.Creature.enchanted())) } })
            you.controls(enchantment { staticAbility { ability = ModifyStats(2, 2, GroupFilter(Filter.Creature.enchantedByAura())) } })
            you.activates(licid, host)
            resolve()
            matching(It.IsEnchanted) shouldBe setOf(host)
            matching(It.IsEnchantedByAura(ControllerPredicate.ControlledByYou)) shouldBe setOf(host)
            matching(It.IsModified) shouldBe setOf(host)
            host.stats shouldBe (4 to 4)
        }
        fun Game.checkPhasing(host: Obj, attachment: Obj, vararg predicates: It) {
            val fullStats = (1 + predicates.size) to (1 + predicates.size)
            for (predicate in predicates) {
                you.controls(static(ModifyStats(1, 1, GroupFilter(Filter.Creature.withStatePredicate(predicate)))))
                matching(predicate) shouldBe setOf(host)
            }
            host.stats shouldBe fullStats

            opponent.does(attachment) { Effects.PhaseOut(it) }
            for (predicate in predicates) matching(predicate) shouldBe emptySet()
            host.stats shouldBe (1 to 1)

            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            for (predicate in predicates) matching(predicate) shouldBe setOf(host)
            host.stats shouldBe fullStats
        }
        fact("an Aura stops counting toward its host's bonuses while phased out") {
            val host = you.controls(creature(1, 1))
            val charm = you.resolves(aura(), host)
            checkPhasing(host, charm, It.IsEnchanted, It.IsEnchantedByAura(ControllerPredicate.ControlledByYou), It.IsModified)
        }
        fact("phased-out Equipment leaves its host neither equipped nor modified") {
            val host = you.controls(creature(1, 1))
            val sword = you.controls(equipment())
            you.activates(sword, host)
            resolve()
            checkPhasing(host, sword, It.IsEquipped, It.IsModified)
        }
        fact("enchanted, equipped and modified") {
            val enchanted = you.controls(creature(1, 1))
            val equipped = you.controls(creature(1, 1))
            val grown = you.controls(creature(1, 1)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            you.controls(creature(1, 1))
            val aura = you.resolves(aura(), enchanted)
            val sword = you.controls(equipment())
            you.activates(sword, equipped)
            resolve()
            matching(It.IsEnchanted) shouldBe setOf(enchanted)
            matching(It.IsEquipped) shouldBe setOf(equipped)
            matching(It.IsModified) shouldBe setOf(enchanted, equipped, grown)
            matching(It.IsEnchantedByAura(ControllerPredicate.ControlledByYou)) shouldBe setOf(enchanted)
            matching(It.IsEnchantedByAura(ControllerPredicate.ControlledByOpponent)) shouldBe emptySet()
            matching(It.HasAttached(Filter.Artifact)) shouldBe setOf(equipped)
            matching(It.AttachedTo(Filter.Creature)) shouldBe setOf(aura, sword)
            matching(It.AttachedToCardType(CardType.CREATURE)) shouldBe setOf(aura, sword)
            matching(It.IsAttachedToSource, enchanted) shouldBe setOf(aura)
            matching(It.IsAttachedToBySource, aura) shouldBe setOf(enchanted)
        }
        rule("611.3a", "another Aura on the enchanted creature, not the one that asks") {
            val bear = you.controls(creature(2, 2))
            you.resolves(aura {
                staticAbility {
                    condition = Conditions.EnchantedPermanentMatches(Filter.Permanent.hasAttached(Filter.Any.withSubtype("Aura").notSourceItself()))
                    ability = GrantKeyword(Keyword.LIFELINK, GroupFilter.attachedCreature())
                }
            }, bear)
            bear.has(Keyword.LIFELINK) shouldBe false
            you.resolves(teaching(), bear)
            bear.has(Keyword.LIFELINK) shouldBe true
        }
        fact("the object an ability names") {
            val one = you.controls(creature(1, 1))
            val two = you.controls(creature(1, 1))
            matching(It.IsSource, one) shouldBe setOf(one)
            matching(It.IsTriggeringEntity, one, knowing = about(two)) shouldBe setOf(two)
            matching(It.IsEntity(EffectTarget.ContextTarget(0)), one, knowing = targeting(two)) shouldBe setOf(two)
        }
        fact("the permanent granting an ability") {
            val sword = you.controls(equipment())
            matching(It.IsGrantingPermanent, knowing = { copy(granterId = sword.id) }) shouldBe setOf(sword)
        }
    }

    section("Combat") {
        fact("attacking, blocking and blocked") {
            val blocked = you.controls(creature(2, 2, type = "Creature — Elf"))
            val loose = you.controls(creature(2, 2))
            val home = you.controls(creature(2, 2))
            val blocker = opponent.controls(creature(1, 5))
            attack(blocked, loose)
            matching(It.IsAttacking) shouldBe setOf(blocked, loose)
            matching(It.IsAttackingAlone) shouldBe emptySet()
            matching(It.IsAttackingAnOpponent) shouldBe setOf(blocked, loose)
            matching(It.IsAttackingYouOrYourPlaneswalkers, by = opponent) shouldBe setOf(blocked, loose)
            matching(It.IsAttackingYouOrYourPlaneswalkers) shouldBe emptySet()
            matching(It.IsAttackingPlayer(EffectTarget.ContextTarget(0)), knowing = targeting(opponent)) shouldBe setOf(blocked, loose)
            matching(It.IsAttackingDefenderOf(EffectTarget.Self), blocker, by = opponent) shouldBe setOf(blocked, loose)
            matching(It.InSameBandAsSource, loose) shouldBe setOf(loose)
            matching(ControllerPredicate.ControlledByDefendingPlayer) shouldBe setOf(blocker)
            block(blocker to blocked)
            matching(It.IsBlocking) shouldBe setOf(blocker)
            matching(It.IsBlocked) shouldBe setOf(blocked)
            matching(It.IsUnblocked) shouldBe setOf(loose)
            matching(It.IsBlockedBySource, blocker) shouldBe setOf(blocked)
            matching(It.IsBlockingSource, blocked) shouldBe setOf(blocker)
            matching(It.IsCombatPairedWithSource, blocker) shouldBe setOf(blocked)
            matching(It.IsBlockingEntity(EffectTarget.ContextTarget(0)), knowing = targeting(blocked)) shouldBe setOf(blocker)
            // "For each attacker, creatures blocking that creature get +0/+1."
            you.resolves(spell(ForEachInGroupEffect(
                GroupFilter(Filter.Creature.copy(statePredicates = listOf(It.IsAttacking))),
                Effects.ForEachInGroup(GroupFilter(Filter.Creature.copy(statePredicates = listOf(It.IsBlockingIterationEntity))),
                    Effects.ModifyStats(0, 1, EffectTarget.IterationEntity)),
            )))
            blocker.stats shouldBe (1 to 6)
            matching(It.AttackedThisCombat) shouldBe setOf(blocked, loose)
            matching(It.BlockedThisCombat) shouldBe setOf(blocker)
            combatDamage()
            matching(It.IsAttacking) shouldBe emptySet()
            matching(It.AttackedThisTurn) shouldBe setOf(blocked, loose)
            matching(It.AttackedYouThisTurn, by = opponent) shouldBe setOf(blocked, loose)
            matching(It.BlockedThisTurn) shouldBe setOf(blocker)
            matching(It.CombatSinceYourLastUpkeep(setOf(CombatDeed.BLOCKED, CombatDeed.WAS_BLOCKED))) shouldBe setOf(blocker, blocked)
            matching(It.CombatSinceYourLastUpkeep(setOf(CombatDeed.ATTACKED, CombatDeed.BLOCKED)), by = opponent) shouldBe setOf(blocked, loose, blocker)
            matching(It.BlockPairedWithEntity(EffectTarget.Self, BlockDirection.BLOCKED), blocked) shouldBe setOf(blocker)
            matching(It.BlockPairedWithMatchingThisTurn(Filter.Any.withSubtype("Elf"))) shouldBe setOf(blocker)
            (home in matching(It.AttackedThisTurn)) shouldBe false
        }
        fact("a creature attacking alone, and the turn after") {
            val lone = you.controls(creature(2, 2))
            attack(lone)
            matching(It.IsAttackingAlone) shouldBe setOf(lone)
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            matching(It.AttackedLastTurn) shouldBe setOf(lone)
        }
        fact("a creature that had no chance to attack") {
            val sick = you.resolves(creature(1, 1))
            val able = you.controls(creature(1, 1))
            advanceTo(Step.END, you)
            val couldNot = matching(It.CouldNotHaveAttackedThisTurn)
            (sick in couldNot) shouldBe true
            (able in couldNot) shouldBe false
        }
        fact("attacking a battle, and its protector") {
            val siege = you.resolves(CardDefinition.doubleFacedPermanent(
                frontFace = permanent("Battle — Siege") { startingDefense = 5 },
                backFace = creature(1, 1, cost = ""),
            ))
            matching(It.IsProtectedBy(ControllerPredicate.ControlledByOpponent)) shouldBe setOf(siege)
            val raider = you.controls(creature(2, 2))
            val other = you.controls(creature(2, 2))
            attackEach(raider to siege, other to opponent)
            matching(It.IsAttackingABattle) shouldBe setOf(raider)
            combatDamage()
            matching(It.AttackedABattleThisTurn) shouldBe setOf(raider)
        }
        fact("blocking or blocked by a creature") {
            val (attacker, idle) = List(2) { you.controls(creature(1, 9)) }
            val blocker = opponent.controls(creature(1, 9))
            attack(attacker)
            block(blocker to attacker)
            for ((of, found) in listOf(attacker to blocker, blocker to attacker)) {
                you.does(of) { Effects.Pipeline { run(Effects.TapCollection(gather(Filter.Creature.blockingOrBlockedBy(EffectTarget.ContextTarget(0))))) } }
                found.isTapped shouldBe true
            }
            idle.isTapped shouldBe false
        }
        fact("attacking the player this enchants", players = 3) {
            val curse = you.resolves(card("Curse") {
                manaCost = "{0}"; typeLine = "Enchantment — Aura Curse"; auraTarget = Targets.Player
                staticAbility { ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter(Filter.Creature.attackingEnchantedPlayer())) }
            }, opponent)
            curse.onBattlefield shouldBe true
            val (at, past) = List(2) { you.controls(creature(1, 1)) }
            attackEach(at to opponent, past to thirdPlayer)
            ((at has Keyword.TRAMPLE) to (past has Keyword.TRAMPLE)) shouldBe (true to false)
        }
    }

    section("Combat since your last upkeep") {
        fun Game.did(vararg deeds: CombatDeed, by: Seat = you) = matching(Filter.Any.didSinceYourLastUpkeep(*deeds), by = by)
        val bear = creature(2, 9)

        fact("attacked, blocked and was blocked, or any of them") {
            val (blocked, loose) = List(2) { you.controls(bear) }
            val (blocker, _) = List(2) { opponent.controls(bear) }
            attack(blocked, loose)
            block(blocker to blocked)
            did(CombatDeed.ATTACKED) shouldBe setOf(blocked, loose)
            did(CombatDeed.BLOCKED) shouldBe setOf(blocker)
            did(CombatDeed.WAS_BLOCKED) shouldBe setOf(blocked)
            did(CombatDeed.ATTACKED, CombatDeed.BLOCKED) shouldBe setOf(blocked, loose, blocker)
        }
        rule("508.4", "a creature put onto the battlefield attacking never attacked, though it was blocked") {
            val leader = you.controls(bear)
            val blocker = opponent.controls(bear)
            attack(leader)
            you.does(Effects.CreateToken(2, 9, creatureTypes = setOf("Bear"), tapped = true, attacking = true))
            val token = you.tokens.single()
            block(blocker to token)
            did(CombatDeed.ATTACKED) shouldBe setOf(leader)
            did(CombatDeed.WAS_BLOCKED) shouldBe setOf(token)
        }
        rule("509.4", "a creature put onto the battlefield blocking never blocked, one made to block did") {
            val attacker = you.controls(bear)
            val (entered, made) = List(2) { opponent.controls(bear) }
            attack(attacker)
            block()
            you.does(entered, attacker) { blocker, it -> Effects.BecomeBlocking(blocker, it, entering = true) }
            did(CombatDeed.BLOCKED) shouldBe emptySet()
            did(CombatDeed.WAS_BLOCKED) shouldBe setOf(attacker)
            you.does(made, attacker) { blocker, it -> Effects.BecomeBlocking(blocker, it) }
            did(CombatDeed.BLOCKED) shouldBe setOf(made)
        }
        fact("until your own upkeep is over, whoever controls the creature") {
            val attacker = you.controls(bear)
            attack(attacker)
            advanceTo(Step.UPKEEP, whose = opponent)
            did(CombatDeed.ATTACKED, by = opponent) shouldBe setOf(attacker)
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            did(CombatDeed.ATTACKED, by = opponent) shouldBe emptySet()
            opponent.does(attacker) { Effects.GainControl(it) }
            did(CombatDeed.ATTACKED) shouldBe setOf(attacker)
            advanceTo(Step.UPKEEP, whose = you)
            did(CombatDeed.ATTACKED) shouldBe setOf(attacker)
            advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            did(CombatDeed.ATTACKED) shouldBe emptySet()
        }
        rule("500.9", "not in an additional upkeep, which is a later one") {
            you.controls(enchantment {
                countsEach(Triggers.you.beginningOf(Step.UPKEEP))
                triggeredAbility {
                    trigger = Triggers.you.beginningOf(Step.UPKEEP)
                    interveningIf = Conditions.IsFirstUpkeepStepOfTurn
                    effect = Effects.AddAdditionalUpkeepSteps(1, afterThisStep = true)
                }
            })
            val attacker = you.controls(bear)
            attack(attacker)
            advanceTo(Step.UPKEEP, whose = you)
            resolve()
            did(CombatDeed.ATTACKED) shouldBe setOf(attacker)
            repeat(2) { pass() }
            // The second upkeep: its trigger is waiting.
            (step to stackSize) shouldBe (Step.UPKEEP to 1)
            did(CombatDeed.ATTACKED) shouldBe emptySet()
        }
        rule("500.11", "a skipped upkeep isn't your last one") {
            you.controls(static(SkipStepOrPhase(TurnPart.UPKEEP_STEP)))
            val attacker = you.controls(bear)
            attack(attacker)
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            did(CombatDeed.ATTACKED) shouldBe setOf(attacker)
        }
        fact("an upkeep cut short as the turn ends is") {
            val attacker = you.controls(bear)
            attack(attacker)
            advanceTo(Step.UPKEEP, whose = you)
            you.does(Effects.EndTheTurn)
            advanceTo(Step.UPKEEP, whose = opponent)
            did(CombatDeed.ATTACKED) shouldBe emptySet()
        }
        rule("400.7", "a creature that left and came back did none of it") {
            val attacker = you.controls(bear)
            attack(attacker)
            you.does(attacker) { Effects.Exile(it) then Effects.PutOntoBattlefieldUnderYourControl(it) }
            attacker.onBattlefield shouldBe true
            did(*CombatDeed.entries.toTypedArray()) shouldBe emptySet()
        }
    }

    section("Damage dealt and received") {
        fact("by whom and to whom") {
            val striker = you.controls(creature(2, 2))
            val wounded = opponent.controls(creature(1, 5))
            val untouched = opponent.controls(creature(1, 5))
            val idol = opponent.controls(artifact())
            attack(striker)
            combatDamage()
            matching(It.HasDealtDamage()) shouldBe setOf(striker)
            matching(It.HasDealtDamage(thisTurnOnly = true, combatOnly = true, recipient = DamageRecipientKind.Player)) shouldBe setOf(striker)
            matching(It.HasDealtDamage(recipient = DamageRecipientKind.Creature)) shouldBe emptySet()
            matching(It.DealtDamageToSourceControllerThisTurn, idol, by = opponent) shouldBe setOf(striker)
            matching(It.DealtCombatDamageToSourceControllerThisTurn, idol, by = opponent) shouldBe setOf(striker)
            matching(It.ControllerDealtCombatDamageBySourceThisTurn, striker) shouldBe setOf(wounded, untouched, idol)
            val pinger = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.Free
                    val victim = target(TargetFilter.Creature)
                    effect = Effects.DealDamage(1, victim)
                }
            })
            you.activates(pinger, wounded)
            resolve()
            matching(It.WasDealtDamageThisTurn()) shouldBe setOf(wounded)
            matching(It.WasDealtDamageThisTurn(DamageType.Combat)) shouldBe emptySet()
            matching(It.WasDealtDamageBySourceThisTurn, pinger) shouldBe setOf(wounded)
            matching(It.WasDealtDamageThisTurnBy(Filter.Creature)) shouldBe setOf(wounded)
            matching(It.DealtDamageToSourceThisTurn, wounded) shouldBe setOf(pinger)
            val byEnchanted = It.WasDealtDamageThisTurnBy(Filter.Any.attachedToBySource())
            matching(byEnchanted, you.resolves(aura(), pinger)) shouldBe setOf(wounded)
            matching(byEnchanted, you.resolves(aura(), wounded)) shouldBe emptySet()
        }
    }

    section("What happened this turn") {
        fact("entered, tapped, untapped and used") {
            val old = you.controls(creature(1, 1) { activatedAbility { cost = Costs.Tap; effect = gainLife() } })
            advanceToNextTurn()
            advanceTo(Step.PRECOMBAT_MAIN, you)
            val fresh = you.resolves(creature(1, 1))
            matching(It.EnteredThisTurn()) shouldBe setOf(fresh)
            matching(It.EnteredThisTurn(underYourControl = true, castByYou = true)) shouldBe setOf(fresh)
            matching(It.EnteredThisTurn(underYourControl = true), by = opponent) shouldBe emptySet()
            matching(It.EnteredSinceYourLastTurnEnded) shouldBe setOf(fresh)
            matching(It.StartedTurnUntapped) shouldBe setOf(old)
            matching(It.ControlledContinuouslySince(ControlMark.TURN_BEGAN)) shouldBe setOf(old)
            you.activates(old)
            resolve()
            matching(It.ActivatedThisTurn) shouldBe setOf(old)
            matching(It.BecameTappedOnlyOnceThisTurn) shouldBe setOf(old)
        }
        fact("received a counter") {
            val grown = you.controls(creature(1, 1))
            you.controls(creature(1, 1)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            you.resolves(targeting(TargetFilter.Creature) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it) }, grown)
            matching(It.ReceivedCounterThisTurn(CounterType.PLUS_ONE_PLUS_ONE, placedByController = true)) shouldBe setOf(grown)
            matching(It.ReceivedCounterThisTurn(CounterType.STUN)) shouldBe emptySet()
        }
        fact("drawn, discarded, milled or put into a graveyard") {
            val drawn = you.hasOnTopOfLibrary(creature(1, 1))
            you.resolves(spell(Effects.DrawCards(1)))
            matching(It.DrawnThisTurn) shouldBe setOf(drawn)
            you.resolves(spell(Effects.Discard(1)))
            matching(It.DiscardedThisTurn) shouldBe setOf(drawn)
            val milled = you.hasOnTopOfLibrary(creature(1, 1))
            you.resolves(spell(Patterns.Library.mill(1)))
            matching(It.MilledThisTurn) shouldBe setOf(milled)
            val died = you.controls(creature(1, 1))
            val old = you.hasInGraveyard(creature(1, 1))
            you.resolves(destroySpell, died)
            matching(It.PutIntoGraveyardFromBattlefieldThisTurn) shouldBe setOf(died)
            val today = matching(It.PutIntoGraveyardThisTurn)
            today shouldContainAll setOf(drawn, milled, died)
            (old in today) shouldBe false
            matching(It.PutIntoGraveyardThisCombat) shouldBe emptySet()
        }
        fact("put into a graveyard from a library, or by surveilling") {
            val milled = you.hasOnTopOfLibrary(creature(1, 1))
            you.does(Patterns.Library.mill(1))
            val surveilled = you.hasOnTopOfLibrary(creature(1, 1))
            you.does(Patterns.Library.surveil(1))
            choose(surveilled)
            matching(It.PutIntoGraveyardFromLibraryThisTurn) shouldBe setOf(milled, surveilled)
            matching(It.SurveilledThisTurn) shouldBe setOf(surveilled)
            advanceToNextTurn()
            matching(It.PutIntoGraveyardFromLibraryThisTurn) shouldBe emptySet()
            matching(It.SurveilledThisTurn) shouldBe emptySet()
        }
        fact("that fought or were turned face up") {
            val (mine, theirs) = you.controls(creature(1, 5)) to opponent.controls(creature(1, 5))
            you.does(mine, theirs) { one, other -> Effects.Fight(one, other) }
            matching(It.FoughtThisTurn) shouldBe setOf(mine, theirs)
            you.does(mine) { Effects.TurnFaceDown(it) }
            matching(It.TurnedFaceUpThisTurn) shouldBe emptySet()
            you.does(mine) { Effects.TurnFaceUp(it) }
            matching(It.TurnedFaceUpThisTurn) shouldBe setOf(mine)
        }
        fact("with doctor's companion") {
            val friend = you.controls(creature(1, 1) { keywordAbility(KeywordAbility.doctorsCompanion()) })
            you.controls(creature(1, 1) { keywordAbility(KeywordAbility.partner()) })
            matching(It.HasDoctorsCompanion) shouldBe setOf(friend)
        }
        fact("sharing a name with a spell cast this turn") {
            val twin = you.hasInGraveyard(creature(1, 1, name = "Echoing Bear"))
            you.hasInGraveyard(creature(1, 1))
            val cast = you.resolves(creature(1, 1, name = "Echoing Bear"))
            matching(It.SharesNameWithSpellCastThisTurn) shouldBe setOf(twin, cast)
        }
    }

    section("On the stack and in exile") {
        fact("a spell that was cast, with a single target") {
            val bear = opponent.controls(creature(1, 1))
            val bolt = you.casts(damageSpell(1), bear)
            val plain = you.casts(spell(gainLife()))
            matching(It.WasCast()) shouldBe setOf(bolt, plain)
            matching(It.WasCast(fromZone = Zone.GRAVEYARD)) shouldBe emptySet()
            matching(It.WasCast(nthSpellThisTurn = 2)) shouldBe setOf(plain)
            matching(It.HasSingleTarget) shouldBe setOf(bolt)
        }
        fact("a spell with targets, however many") {
            val bears = List(2) { opponent.controls(creature(1, 1)) }
            val volley = you.casts(instant { targets(TargetFilter.Creature, count = 2); effect = gainLife() }, *bears.toTypedArray())
            val plain = you.casts(spell(gainLife()))
            matching(It.HasTargets) shouldBe setOf(volley)
            val counter = targeting(TargetFilter.SpellOrAbilityOnStack.withTargets()) { Effects.Nothing }
            illegal { you.casts(counter, plain) }
            you.casts(counter, volley)
        }
        fact("exiled by you, or with this permanent") {
            val lens = you.resolves(artifact {
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    val victim = target(TargetFilter.Creature)
                    effect = Effects.ExileLinkedToSource(victim)
                }
            })
            // nothing to target yet, so the trigger was removed
            matching(It.ExiledWithSource, lens) shouldBe emptySet()
            val bear = opponent.controls(creature(1, 1))
            val lens2 = you.resolves(lens.printed)
            chooseTargets(bear)
            resolve()
            matching(It.ExiledWithSource, lens2) shouldBe setOf(bear)
            matching(It.ExiledByYou) shouldBe setOf(bear)
        }
        fact("foretold, suspended and warped cards") {
            val foretold = you.holds(sorcery("{5}", text = { keywordAbility(KeywordAbility.foretell("{1}")) }) { effect = gainLife() })
            you.takes("{2}") { ForetellCard(it, foretold.id, PaymentStrategy.FromPool) }
            val suspended = you.holds(creature(4, 4, cost = "{5}") { keywordAbility(KeywordAbility.suspend("{1}", 3)) })
            you.takes("{1}") { SuspendCardFromHand(it, suspended.id, PaymentStrategy.FromPool) }
            val warped = you.resolves(creature(3, 3, cost = "{5}") { warp = "{1}" }, paying = "{1}", with = via(AlternativeCostType.WARP))
            matching(It.IsForetold) shouldBe setOf(foretold)
            matching(It.IsSuspended) shouldBe setOf(suspended)
            matching(It.WasCastForWarp) shouldBe setOf(warped)
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            matching(It.IsWarpExiled) shouldBe setOf(warped)
        }
        fact("not yet the target of an ability from another permanent with this name") {
            val artisans = List(2) {
                creature(1, 1, name = "Artisans") {
                    activatedAbility {
                        cost = Costs.Free
                        target(TargetFilter(Filter.Artifact.notTargetedByAbilityFromSameNamedSource(), zone = Zone.STACK))
                        effect = Effects.CounterSpell()
                    }
                }
            }.map { you.controls(it) }
            val relic = you.casts(artifact())
            you.activates(artisans[0], relic)
            illegal { you.activates(artisans[1], relic) }
        }
    }

    section("Designations") {
        fact("monstrous, renowned and suspected") {
            fun after(effect: (EffectTarget) -> Effect) =
                you.controls(creature(1, 1)).also { you.resolves(targeting(TargetFilter.Creature, effect = effect), it) }
            val monster = after { Effects.BecomeMonstrous(it) }
            val renowned = after { Effects.BecomeRenowned(it) }
            val suspect = after { Effects.Suspect(it) }
            matching(It.IsMonstrous) shouldBe setOf(monster)
            matching(It.IsRenowned) shouldBe setOf(renowned)
            matching(It.IsSuspected) shouldBe setOf(suspect)
        }
        fact("a solved Case and a prepared creature") {
            val case = you.controls(permanent("Enchantment — Case") { toSolve(Conditions.YouControl(Filter.Creature)) })
            val scholar = you.controls(creature(1, 1) {
                prepare("Notes") { manaCost = "{1}"; typeLine = "Sorcery"; spell { effect = gainLife() } }
            })
            you.resolves(targeting(TargetFilter.Creature) { Effects.BecomePrepared(it) }, scholar)
            matching(It.IsPrepared) shouldBe setOf(scholar)
            matching(It.IsSolved) shouldBe emptySet()
            advanceToNextTurn()
            matching(It.IsSolved) shouldBe setOf(case)
        }
        fact("a Room with a locked door") {
            fun room() = card("Hall // Attic") {
                layout = CardLayout.SPLIT
                face("Hall") { manaCost = "{1}"; typeLine = "Enchantment — Room" }
                face("Attic") { manaCost = "{2}"; typeLine = "Enchantment — Room" }
            }
            val room = you.holds(room())
            you.casts(room, paying = "{1}") { copy(faceIndex = 0) }
            resolve()
            matching(It.HasLockedDoor) shouldBe setOf(room)
            you.takes("{2}") { UnlockRoomDoor(it, room.id, RoomFaceId("Attic"), PaymentStrategy.FromPool) }
            matching(It.HasLockedDoor) shouldBe emptySet()
        }
        fact("saddled and crewed") {
            val mount = you.controls(creature(2, 2, type = "Creature — Mount") { keywordAbility(KeywordAbility.saddle(1)) })
            val rider = you.controls(creature(1, 1))
            you.takes { SaddleMount(it, mount.id, listOf(rider.id)) }
            resolve()
            matching(It.IsSaddled) shouldBe setOf(mount)
            matching(It.CrewedOrSaddledSourceThisTurn, mount) shouldBe setOf(rider)
            matching(It.CrewedOrSaddledBySourceThisTurn, rider) shouldBe setOf(mount)
        }
        fact("paired by soulbond") {
            val friend = you.controls(creature(1, 1))
            val mage = you.casts(creature(2, 2) { soulbond() })
            resolve()
            if (decision is YesNoDecision) yes()
            if (decision is SelectCardsDecision) choose(friend)
            resolve()
            matching(It.IsPaired) shouldBe setOf(friend, mage)
            matching(It.IsPairedWith(Filter.Creature.powerAtLeast(2))) shouldBe setOf(friend)
        }
        fact("transformed, embalmed and carrying the Ring") {
            val wolf = you.resolves(CardDefinition.doubleFacedCreature(
                frontFace = creature(2, 2) { daybound() },
                backFace = creature(4, 4, cost = "") { nightbound() },
            ))
            matching(It.IsTransformed) shouldBe emptySet()
            you.resolves(spell(Effects.BecomeNight))
            matching(It.IsTransformed) shouldBe setOf(wolf)
            you.resolves(spell(Effects.TheRingTemptsYou()))
            if (decision is SelectCardsDecision) choose(wolf)
            matching(It.IsRingBearer) shouldBe setOf(wolf)
            val mummy = you.hasInGraveyard(creature(2, 3, type = "Creature — Human") { embalm("{1}") })
            you.activates(mummy, paying = "{1}")
            resolve()
            matching(It.IsEmbalmed) shouldBe you.tokens.toSet()
        }
        fact("a token made by this permanent") {
            val hive = you.controls(artifact {
                activatedAbility { cost = Costs.Free; effect = CreateTokenEffect(power = 1, toughness = 1, colors = emptySet(), creatureTypes = setOf("Insect"), stampCreator = true) }
            })
            you.activates(hive)
            resolve()
            matching(It.CreatedBySource, hive) shouldBe you.tokens.toSet()
        }
    }
})
