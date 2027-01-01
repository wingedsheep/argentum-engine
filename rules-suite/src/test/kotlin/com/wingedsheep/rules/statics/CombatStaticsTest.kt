package com.wingedsheep.rules.statics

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

/** Static abilities about combat: evasion, restrictions, requirements, limits, costs and combat damage. */
class CombatStaticsTest : RulesTest({

    val creatures = Filter.Creature
    val yours = Group.AllCreaturesYouControl
    val vanilla = creature(2, 2)
    fun having(ability: StaticAbility, power: Int = 3, toughness: Int = 3, type: String = "Creature — Bear") =
        creature(power, toughness, type = type) { staticAbility { this.ability = ability } }

    section("Evasion") {
        /** An attacker with [ability] can be blocked by [can], and not by [cant] until it loses that ability. */
        fun Section.evades(words: String, ability: StaticAbility, cant: CardDefinition, can: CardDefinition?, given: Game.() -> Unit = {}) =
            fact(words) {
                given()
                val attacker = you.controls(having(ability))
                val (no, yes) = opponent.controls(cant) to can?.let { opponent.controls(it) }
                attack(attacker)
                illegal { block(no to attacker) }
                yes?.let { legal { block(it to attacker) } }
                you.does(attacker) { Effects.RemoveAllAbilities(it) }
                block(no to attacker)
            }
        val (big, small) = creature(5, 5) to creature(1, 1)
        val (red, green) = creature(1, 1, cost = "{R}") to creature(1, 1, cost = "{G}")

        evades("can't be blocked", CantBeBlocked(), vanilla, null)
        evades("by some creatures", CantBeBlockedBy(creatures.withColor(Color.RED)), red, green)
        evades("except by some creatures", CantBeBlockedExceptBy(creatures.withColor(Color.RED)), green, red)
        evades("by creatures with less power", CantBeBlockedByCreaturesWithLessPower(), small, big)
        evades("if you cast a creature spell this turn", CantBeBlockedIfCastSpellType(creatures), vanilla, null) { you.resolves(vanilla) }
        evades("if the defending player controls an artifact", CantBeBlockedIfDefenderControls(Filter.Artifact), vanilla, null) { opponent.controls(artifact()) }
        evades("except by two or more creatures", CantBeBlockedByFewerThan(2), vanilla, null)
        evades("unless every defender blocks it", CantBeBlockedUnlessAllDefendersBlock(), vanilla, null) { opponent.controls(vanilla) }
        evades("while its power is small", CantBeBlockedWhilePropertyAtMost(3, filter = Group.source()), vanilla, null)
        evades("unless the defender's creatures share a type", CantBeBlockedUnlessDefenderSharesCreatureType(2), vanilla, null)
        rule("205.3m", "a land type is no creature type for creatures to share") {
            val attacker = you.controls(having(CantBeBlockedUnlessDefenderSharesCreatureType(2)))
            val forests = List(2) { opponent.controls(creature(2, 2, type = "Land Creature — Forest")) }
            attack(attacker)
            illegal { block(forests.first() to attacker) }
            repeat(2) { opponent.controls(creature(2, 2, type = "Creature — Bear")) }
            block(forests.first() to attacker)
        }
        rule("509.1b", "evasion for a group checks the defender and the permanent granting it") {
            val guide = you.controls(having(CantBeBlockedIfDefenderControls(Filter.Artifact and Filter.Land, filter = yours)))
            val ally = you.controls(vanilla)
            val blocker = opponent.controls(vanilla)
            val artifactLand = opponent.controls(land("Artifact Land"))
            opponent.controls(artifact())
            opponent.controls(land())
            attack(guide, ally)
            illegal { block(blocker to guide) }
            illegal { block(blocker to ally) }
            you.does(ally) { Effects.RemoveAllAbilities(it) }
            illegal { block(blocker to ally) }
            you.resolves(destroySpell, artifactLand)
            block(blocker to ally)
        }
        fact("by more than one creature") {
            val attacker = you.controls(having(CantBeBlockedByMoreThan(1)))
            val (one, two) = List(2) { opponent.controls(vanilla) }
            attack(attacker)
            illegal { block(one to attacker, two to attacker) }
            block(one to attacker)
        }
        rule("702.14c", "landwalk of a chosen kind") {
            opponent.controls(land("Land — Desert"))
            val (guide, wall) = you.controls(creature(2, 2)) to opponent.controls(creature(0, 4))
            you.does(guide) { target ->
                Effects.Pipeline {
                    val type = chooseOption(OptionType.LAND_TYPE)
                    run(Effects.GrantStaticAbility(CantBeBlockedIfDefenderControls(Filter.Land.withSubtypeFromVariable(type), landwalk = true), target))
                }
            }
            chooseOption("Desert")
            attack(guide)
            illegal { block(wall to guide) }
        }
    }

    section("Blocking") {
        /** A creature with [ability] can't block [cant], but can block [can]. */
        fun Section.blocks(words: String, ability: StaticAbility, cant: CardDefinition?, can: CardDefinition?, given: Game.() -> Unit = {}) =
            fact(words) {
                val blocker = opponent.controls(having(ability, 2, 2))
                given()
                val attackers = listOfNotNull(cant, can).map { you.controls(it) }
                attack(*attackers.toTypedArray())
                cant?.let { illegal { block(blocker to attackers.first()) } }
                can?.let { block(blocker to attackers.last()) }
            }
        val flyer = creature(1, 1, Keyword.FLYING)
        blocks("only some creatures", CanOnlyBlockCreaturesWith(creatures.withSubtype("Rat")), vanilla, creature(1, 1, type = "Creature — Rat"))
        blocks("not those with greater power", CantBlockCreaturesWithGreaterPower(), creature(3, 3), vanilla)
        blocks("not unless a condition holds", CantBlockUnless(Conditions.YouControl(Filter.Artifact)), vanilla, null)
        fact("a co-blocker must have greater power than the restricted blocker") {
            val attacker = you.controls(vanilla)
            val restricted = opponent.controls(having(CantBlockUnlessCoBlocker(creatures.powerGreaterThanEntity(EffectTarget.Self))))
            val equal = opponent.controls(creature(3, 3))
            val stronger = opponent.controls(creature(4, 4))
            attack(attacker)
            illegal { block(restricted to attacker, equal to attacker) }
            block(restricted to attacker, stronger to attacker)
        }
        blocks("not alone", CantBlockUnlessCoBlocker(creatures), vanilla, null)
        blocks("flyers, as though it had reach",
            CanBlockAsThough(creatures.withKeyword(Keyword.FLYING), BlockingAssumption.BlockerHas(Keyword.REACH)), null, flyer)
        blocks("shadow, as though the attacker didn't have it",
            CanBlockAsThough(creatures, BlockingAssumption.AttackerLacks(Keyword.SHADOW)), null, creature(1, 1, Keyword.SHADOW))
        val pastLandwalk = CanBlockAsThough(creatures, BlockingAssumption.AttackerLacks(Keyword.LANDWALK), Group.attachedCreature())
        for ((walk, land) in listOf(
            Keyword.SWAMPWALK to "Basic Land — Swamp",
            Keyword.NONBASIC_LANDWALK to "Land",
            Keyword.LEGENDARY_LANDWALK to "Legendary Land",
            Keyword.SNOW_FORESTWALK to "Basic Snow Land — Forest",
        )) {
            rule("702.14c", "a creature with ${walk.displayName.lowercase()}, as though it had no landwalk, while enchanted") {
                val walker = you.controls(creature(2, 2, walk))
                val (enchanted, other) = List(2) { opponent.controls(vanilla) }
                opponent.controls(land(land))
                val savvy = you.resolves(aura { staticAbility { ability = pastLandwalk } }, enchanted)
                attack(walker)
                illegal { block(other to walker) }
                illegal { block(enchanted to walker, other to walker) }
                legal { block(enchanted to walker) }
                you.does(savvy) { Effects.Destroy(it) }
                illegal { block(enchanted to walker) }
            }
        }
        rule("702.14c", "a creature with a landwalk that has no keyword, as though it had no landwalk") {
            val snow = CantBeBlockedIfDefenderControls(Filter.Land.snow(), landwalk = true)
            val artifacts = CantBeBlockedIfDefenderControls(Filter.Artifact)
            val (musher, spy) = you.controls(having(snow)) to you.controls(having(artifacts))
            val scout = opponent.controls(having(pastLandwalk.copy(filter = Group.source())))
            val bear = opponent.controls(vanilla)
            opponent.controls(land("Basic Snow Land — Island"))
            opponent.controls(artifact())
            attack(musher, spy)
            illegal { block(bear to musher) }
            illegal { block(scout to spy) }
            block(scout to musher)
        }
        rule("702.14d", "only the landwalks named, and no other evasion ability") {
            val scout = opponent.controls(having(CanBlockAsThough(creatures, BlockingAssumption.AttackerLacks(Keyword.SWAMPWALK))))
            val swampwalker = you.controls(creature(2, 2, Keyword.SWAMPWALK))
            val twoWalks = you.controls(creature(2, 2, Keyword.SWAMPWALK, Keyword.FORESTWALK))
            val flyingWalker = you.controls(creature(2, 2, Keyword.SWAMPWALK, Keyword.FLYING))
            opponent.controls(land("Basic Land — Swamp"))
            opponent.controls(land("Basic Land — Forest"))
            attack(swampwalker, twoWalks, flyingWalker)
            illegal { block(scout to twoWalks) }
            illegal { block(scout to flyingWalker) }
            block(scout to swampwalker)
        }
        rule("702.111b", "a landwalker with menace, together with another creature that may") {
            val walker = you.controls(creature(2, 2, Keyword.SWAMPWALK, Keyword.MENACE))
            val scouts = List(2) { opponent.controls(having(pastLandwalk.copy(filter = Group.source()))) }
            val bear = opponent.controls(vanilla)
            opponent.controls(land("Basic Land — Swamp"))
            attack(walker)
            illegal { block(scouts[0] to walker) }
            illegal { block(scouts[0] to walker, bear to walker) }
            block(scouts[0] to walker, scouts[1] to walker)
        }
        rule("612.2", "\"landwalk abilities\" names no land type to change, a named landwalk does") {
            val (all, forest) = List(2) { opponent.controls(vanilla) }
            fun permission(walks: Set<Keyword>) =
                aura { staticAbility { ability = pastLandwalk.copy(assumption = BlockingAssumption.AttackerLacks(walks)) } }
            for (scout in listOf(all to Keyword.LANDWALK, forest to setOf(Keyword.FORESTWALK))) {
                val text = you.resolves(permission(scout.second), scout.first)
                you.does(text) { Effects.ChangeWordInText(setOf(TextWordCategory.BASIC_LAND_TYPE), it) }
                changeWord("Forest", "Swamp")
            }
            val (forestwalker, swampwalker) = you.controls(creature(2, 2, Keyword.FORESTWALK)) to you.controls(creature(2, 2, Keyword.SWAMPWALK))
            opponent.controls(land("Basic Land — Forest"))
            opponent.controls(land("Basic Land — Swamp"))
            attack(forestwalker, swampwalker)
            illegal { block(forest to forestwalker) }
            legal { block(all to swampwalker, forest to swampwalker) }
            block(all to forestwalker, forest to swampwalker)
        }
        fact("while tapped") {
            val blocker = opponent.controls(having(CanBlockAsThoughUntapped()), tapped = true)
            val attacker = you.controls(vanilla)
            attack(attacker)
            block(blocker to attacker)
        }
        fact("any number of creatures") {
            val blocker = opponent.controls(having(CanBlockAnyNumber(), 0, 9))
            val attackers = List(3) { you.controls(vanilla) }
            attack(*attackers.toTypedArray())
            block(*attackers.map { blocker to it }.toTypedArray())
            combatDamage()
            blocker.damage shouldBe 6
        }
        rule("509.1c", "if able") {
            opponent.controls(having(MustBlock()))
            attack(you.controls(vanilla))
            illegal { block() }
        }
        rule("509.1c", "each attacker, as separate requirements") {
            opponent.controls(having(MustBlockEachAttacker()))
            attack(you.controls(vanilla), you.controls(vanilla))
            illegal { block() }
        }
        fact("no more than some number of creatures in all") {
            val (one, two) = List(2) { opponent.controls(vanilla) }
            opponent.controls(static(BlockerCountLimit(1)))
            val (a, b) = List(2) { you.controls(vanilla) }
            attack(a, b)
            illegal { block(one to a, two to b) }
            block(one to a)
        }
        fact("for a price") {
            val blocker = opponent.controls(vanilla)
            you.controls(static(BlockTax(lifePerBlocker = 2)))
            val attacker = you.controls(vanilla)
            attack(attacker)
            block(blocker to attacker)
            pay()
            combatDamage()
            opponent.life shouldBe 18
        }
    }

    section("Attacking") {
        for ((words, ability) in listOf(
            "not at all" to CantAttack(),
            "only sometimes" to CantAttackUnless(Conditions.YouControl(Filter.Artifact)),
            "not alone" to CantAttackUnlessCoAttacker(creatures),
        )) {
            fact("$words, until it loses the ability") {
                val pacifist = you.controls(having(ability))
                illegal { attack(pacifist) }
                you.does(pacifist) { Effects.RemoveAllAbilities(it) }
                legal { attack(pacifist) }
            }
        }
        fact("an attack restriction granted to a creature evaluates from its controller's perspective") {
            val bound = you.controls(vanilla)
            val free = you.controls(vanilla)
            opponent.controls(artifact())
            opponent.does(bound) { Effects.GrantStaticAbility(CantAttackUnless(Conditions.YouControl(Filter.Artifact)), it) }
            illegal { attack(bound) }
            legal { attack(free) }
            you.controls(artifact())
            legal { attack(bound) }
        }
        fact("a co-attacker must have greater power than the restricted attacker") {
            val restricted = you.controls(having(CantAttackUnlessCoAttacker(creatures.powerGreaterThanEntity(EffectTarget.Self))))
            val equal = you.controls(creature(3, 3))
            val stronger = you.controls(creature(4, 4))
            illegal { attack(restricted, equal) }
            attack(restricted, stronger)
        }
        fact("not alone, only for the enchanted creature") {
            val (bound, free) = List(2) { you.controls(vanilla) }
            you.resolves(aura { staticAbility { ability = CantAttackUnlessCoAttacker(creatures, Group.attachedCreature()) } }, bound)
            illegal { attack(bound) }
            attack(free)
        }
        fact("only alone") {
            val loner = you.controls(having(CanOnlyAttackAlone()))
            val friend = you.controls(vanilla)
            illegal { attack(loner, friend) }
            attack(loner)
        }
        rule("508.1c", "not alone, but with a friend") {
            val pack = you.controls(having(CantAttackUnlessCoAttacker(creatures)))
            attack(pack, you.controls(vanilla))
        }
        fact("not you, or not you with some creatures") {
            val roof = opponent.controls(static(CantBeAttackedBy(creatures.withKeyword(Keyword.FLYING))))
            val bird = you.controls(creature(1, 1, Keyword.FLYING))
            illegal { attack(bird) }
            legal {
                you.does(roof) { Effects.TurnFaceDown(it) }
                attack(bird)
            }
            opponent.controls(static(CantAttackYou(Group(creatures.withSubtype("Rat")))))
            illegal { attack(you.controls(creature(1, 1, type = "Creature — Rat"))) }
            attack(you.controls(vanilla))
        }
        fact("despite defender, or as though hasty") {
            val wall = you.controls(creature(3, 3, Keyword.DEFENDER))
            val fresh = you.controls(vanilla, summoningSick = true)
            you.controls(static(CanAttackDespiteDefender(filter = yours)))
            you.controls(static(CanAttackAsThoughHasty(yours)))
            attack(wall, fresh)
        }
        rule("506.4a", "despite defender only while something is true, which no longer matters once it attacks") {
            val shade = you.controls(creature(3, 3, Keyword.DEFENDER) { staticAbility { ability = CanAttackDespiteDefender(condition = Conditions.EmptyHand) } })
            you.holds(land())
            illegal { attack(shade) }
            you.does(Effects.Discard(1))
            attack(shade)
            you.holds(land())
            combatDamage()
            opponent.life shouldBe 17
        }
        rule("302.6", "as though hasty, but only at the opponents of whoever allows it", players = 3) {
            opponent.controls(static(CanAttackAsThoughHasty(Group.AllCreatures, defendingPlayers = Player.EachOpponent)))
            val fresh = you.controls(vanilla, summoningSick = true)
            illegal { attack(fresh, defender = opponent) }
            attack(fresh, defender = seats[2])
        }
        fact("despite defender this turn, creatures that join you later too") {
            fun wall() = you.controls(creature(3, 3, Keyword.DEFENDER))
            val walls = Group(Filter.Creature.youControl().withKeyword(Keyword.DEFENDER))
            you.does(Effects.GrantStaticAbility(CanAttackDespiteDefender(filter = walls), target = EffectTarget.Controller, duration = Duration.EndOfTurn))
            val late = wall()
            legal { attack(late) }
            advanceTo(Step.UPKEEP, whose = opponent)
            advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            illegal { attack(late) }
        }
        fact("with no more than some number") {
            opponent.controls(static(AttackerCountLimit(1)))
            val (a, b) = List(2) { you.controls(vanilla) }
            illegal { attack(a, b) }
            attack(a)
        }
        rule("701.15b", "goaded creatures attack each combat if able") {
            you.resolves(aura { staticAbility { ability = Goaded() } }, opponent.controls(vanilla))
            advanceTo(Step.BEGIN_COMBAT, opponent)
            illegal { attack() }
        }
        rule("508.1d", "opponents must attack you with something") {
            opponent.controls(vanilla)
            you.controls(static(OpponentsMustAttackYou()))
            advanceTo(Step.BEGIN_COMBAT, opponent)
            illegal { attack() }
        }
        fact("for a price in mana or permanents") {
            val payer = you.controls(having(CantAttackOrBlockUnlessPay(Amount.Fixed(2))))
            attack(payer)
            declineToPay()
            combatDamage()
            opponent.life shouldBe 20
            advanceToNextTurn()
            advanceToNextTurn()
            val devourer = you.controls(having(CantAttackUnlessPermanentCost(Filter.Land)))
            illegal { attack(devourer) }
        }
        fact("exerting as it attacks") {
            val glory = you.controls(having(ExertAsItAttacks()))
            attack(glory)
            if (decision is YesNoDecision) yes()
            if (decision is SelectCardsDecision) choose(glory)
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            glory.isTapped shouldBe true
        }
        rule("508.1d", "opponents must attack someone with something", players = 3) {
            val brute = opponent.controls(vanilla)
            you.controls(static(OpponentsMustAttackYou(anyDefender = true)))
            advanceTo(Step.BEGIN_COMBAT, opponent)
            illegal { attack() }
            attack(brute, defender = thirdPlayer)
        }
    }

    section("Combat damage") {
        rule("702.19a", "assigned as though it weren't blocked") {
            val attacker = you.controls(having(AssignCombatDamageAsUnblocked()))
            val wall = opponent.controls(creature(0, 5))
            attack(attacker)
            block(wall to attacker)
            advanceToDecision()
            yes()
            combatDamage()
            opponent.life shouldBe 17
        }
        val past = AssignCombatDamageAsUnblocked(optional = false)
        /** "You may have it assign its combat damage this turn as though it weren't blocked." */
        fun Game.sendsPast(it: Obj) = you.does(it) { t ->
            Effects.May(Effects.GrantStaticAbility(past, t, Duration.EndOfTurn, gainsAbility = false))
        }
        rule("510.1b", "as though it weren't blocked, with nothing left to choose") {
            val attacker = you.controls(having(past))
            val walls = List(2) { opponent.controls(creature(1, 2)) }
            attack(attacker)
            block(*walls.map { it to attacker }.toTypedArray())
            combatDamage()
            listOf(opponent.life, attacker.damage) + walls.map { it.damage } shouldBe listOf(17, 2, 0, 0)
        }
        rule("608.2d", "a choice made as an ability resolves isn't asked again at combat damage") {
            val (sent, kept) = List(2) { you.controls(creature(3, 3)) }
            val (first, second) = List(2) { opponent.controls(creature(0, 5)) }
            attack(sent, kept)
            block(first to sent, second to kept)
            sendsPast(sent)
            yes()
            sendsPast(kept)
            no()
            combatDamage()
            listOf(opponent.life, first.damage, second.damage) shouldBe listOf(17, 0, 3)
        }
        rule("510.4", "as though it weren't blocked in both combat damage steps") {
            val attacker = you.controls(creature(3, 3, Keyword.DOUBLE_STRIKE) { staticAbility { ability = past } })
            val wall = opponent.controls(creature(0, 2))
            attack(attacker)
            block(wall to attacker)
            combatDamage()
            (opponent.life to wall.damage) shouldBe (14 to 0)
        }
        rule("509.1h", "still as though it weren't blocked once every blocker is gone") {
            val attacker = you.controls(having(past))
            val wall = opponent.controls(creature(0, 5))
            attack(attacker)
            block(wall to attacker)
            you.resolves(destroySpell, wall)
            combatDamage()
            opponent.life shouldBe 17
        }
        rule("510.1b", "to the planeswalker it's attacking, or to nothing once that is gone") {
            val (one, other) = List(2) { you.controls(having(past)) }
            val (walker, doomed) = List(2) { opponent.controls(planeswalker(5)) }
            val walls = List(2) { opponent.controls(creature(0, 5)) }
            attackEach(one to walker, other to doomed)
            block(walls[0] to one, walls[1] to other)
            you.resolves(destroySpell, doomed)
            combatDamage()
            walker.counters(CounterType.LOYALTY) shouldBe 2
            listOf(opponent.life) + walls.map { it.damage } shouldBe listOf(20, 0, 0)
        }
        rule("702.22j", "a blocker with banding has no choice to take over") {
            val attacker = you.controls(having(past))
            val bander = opponent.controls(creature(0, 5, Keyword.BANDING))
            attack(attacker)
            block(bander to attacker)
            combatDamage()
            (opponent.life to bander.damage) shouldBe (17 to 0)
        }
        fact("one with no choice beats one with a choice, whoever has it") {
            you.controls(static(AssignCombatDamageAsUnblocked(yours, optional = false)))
            val attacker = you.controls(having(AssignCombatDamageAsUnblocked()))
            val wall = opponent.controls(creature(0, 5))
            attack(attacker)
            block(wall to attacker)
            combatDamage()
            opponent.life shouldBe 17
        }
        rule("510.1a", "a creature with no power still assigns none") {
            val attacker = you.controls(having(past, power = 0))
            val wall = opponent.controls(creature(0, 5))
            attack(attacker)
            block(wall to attacker)
            combatDamage()
            opponent.life shouldBe 20
        }
        rule("510.1d", "a blocker still assigns to what it blocks") {
            val attacker = opponent.controls(creature(1, 5))
            val blocker = you.controls(having(past))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            attack(attacker)
            block(blocker to attacker)
            combatDamage()
            listOf(attacker.damage, opponent.life, you.life) shouldBe listOf(3, 20, 20)
        }
        /** A creature blocking two attackers, neither of which leaves anything to choose about its own damage. */
        fun Section.dividesItsOwn(words: String, attacker: CardDefinition, given: Game.() -> Unit = {}) = rule("510.1d", words) {
            val (one, other) = List(2) { you.controls(attacker) }
            val blocker = opponent.controls(having(CanBlockAnyNumber(), power = 5, toughness = 9))
            attack(one, other)
            block(blocker to one, blocker to other)
            advanceToDecision()
            given()
            val asked = pending<CombatResolutionDecision>()
            (asked.playerId to asked.attackers.map { it.toughness }) shouldBe (opponent.id to listOf(9, 9))
            asked.edges.map { it.sourceId }.distinct() shouldBe listOf(blocker.id)
            assign(blocker to one to 1, blocker to other to 4)
            combatDamage()
            (one.damage to other.damage) shouldBe (1 to 4)
        }
        dividesItsOwn("a blocker still divides its own among attackers that go past it", having(past, toughness = 9))
        dividesItsOwn("or that may, and do", having(AssignCombatDamageAsUnblocked(), toughness = 9)) { repeat(2) { yes() } }
        dividesItsOwn("or that have only it to assign to", creature(3, 9))
        dividesItsOwn("or that have no power", creature(0, 9))
        dividesItsOwn("or that assign no combat damage", creature(3, 9) { flags(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE) })
        dividesItsOwn("or that divide theirs freely", having(DivideCombatDamageFreely(), toughness = 9)) { repeat(2) { distribute(opponent to 3) } }
        rule("510.4", "or that have already dealt theirs, in the first combat damage step") {
            val (one, other) = List(2) { you.controls(creature(2, 9, Keyword.FIRST_STRIKE)) }
            val blocker = opponent.controls(having(CanBlockAnyNumber(), power = 5, toughness = 9))
            attack(one, other)
            block(blocker to one, blocker to other)
            advanceTo(Step.COMBAT_DAMAGE)
            assign(blocker to one to 1, blocker to other to 4)
            combatDamage()
            listOf(one, other, blocker).map { it.damage } shouldBe listOf(1, 4, 4)
        }
        rule("510.4", "but not in a combat damage step it deals none in, whatever the attackers divide then") {
            val (one, other) = List(2) { you.controls(creature(2, 9, Keyword.FIRST_STRIKE, Keyword.TRAMPLE)) }
            val blocker = opponent.controls(having(CanBlockAnyNumber(), power = 5, toughness = 9))
            attack(one, other)
            block(blocker to one, blocker to other)
            advanceToDecision()
            pending<CombatResolutionDecision>().edges.map { it.sourceId }.toSet() shouldBe setOf(one.id, other.id)
            assign(one to blocker to 2, other to blocker to 2)
            advanceTo(Step.COMBAT_DAMAGE)
            pending<CombatResolutionDecision>().edges.map { it.sourceId }.toSet() shouldBe setOf(blocker.id)
            assign(blocker to one to 1, blocker to other to 4)
            combatDamage()
            listOf(one, other, blocker).map { it.damage } shouldBe listOf(1, 4, 4)
        }
        rule("113.12", "that a creature assigns this way isn't an ability it can lose, and ends with the turn") {
            val attacker = you.controls(creature(3, 9))
            val wall = opponent.controls(creature(0, 9))
            sendsPast(attacker)
            yes()
            you.does(attacker) { Effects.RemoveAllAbilities(it) }
            attack(attacker)
            block(wall to attacker)
            combatDamage()
            (opponent.life to wall.damage) shouldBe (17 to 0)
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            attack(attacker)
            block(wall to attacker)
            combatDamage()
            (opponent.life to wall.damage) shouldBe (17 to 3)
        }
        rule("510.1", "one that turns face up as it would assign damage does so with no blocker left") {
            val masked = you.holds(creature(5, 5, cost = "{5}"))
            val wall = opponent.controls(creature(0, 9))
            you.does(Effects.Pipeline {
                run(Effects.CastFaceDownFromCollection(gather(Zone.HAND, filter = creatures), turnsFaceUpInstead = true))
            })
            resolve()
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            sendsPast(masked)
            yes()
            attack(masked)
            block(wall to masked)
            you.resolves(destroySpell, wall)
            combatDamage()
            (masked.stats to opponent.life) shouldBe ((5 to 5) to 15)
        }
        val bypass = Effects.May(Effects.GrantStaticAbility(
            AssignCombatDamageAsUnblocked(yours, optional = false), EffectTarget.Controller, gainsAbility = false
        ))
        fact("one choice covers all blocked attackers, including those entering later") {
            val first = you.controls(vanilla)
            you.does(bypass)
            yes()
            val second = you.controls(creature(3, 3))
            val (one, two) = List(2) { opponent.controls(creature(1, 5)) }
            attack(first, second)
            block(one to first, two to second)
            combatDamage()
            opponent.life shouldBe 15
            listOf(one.damage, two.damage, first.damage, second.damage) shouldBe listOf(0, 0, 1, 1)
        }
        fact("declining the turn-wide choice leaves the normal blocker assignment") {
            val attacker = you.controls(vanilla)
            you.does(bypass)
            no()
            val wall = opponent.controls(creature(0, 5))
            attack(attacker)
            block(wall to attacker)
            combatDamage()
            listOf(opponent.life, wall.damage) shouldBe listOf(20, 2)
        }
        fact("divided as you choose among anything it fights") {
            val attacker = you.controls(having(DivideCombatDamageFreely(), power = 4))
            val (blocker, bystander) = List(2) { opponent.controls(creature(0, 9)) }
            attack(attacker)
            block(blocker to attacker)
            advanceToDecision()
            distribute(blocker to 1, bystander to 1, opponent to 2)
            combatDamage()
            listOf(blocker.damage, bystander.damage, 20 - opponent.life) shouldBe listOf(1, 1, 2)
        }
        rule("510.1b", "divided as you choose by one that also assigns as though it weren't blocked, with its blocker gone or not") {
            for (gone in listOf(false, true)) {
                val attacker = you.controls(having(DivideCombatDamageFreely(), power = 4, toughness = 9))
                val (blocker, bystander) = List(2) { opponent.controls(creature(0, 9)) }
                val before = opponent.life
                sendsPast(attacker)
                yes()
                attack(attacker)
                block(blocker to attacker)
                if (gone) you.resolves(destroySpell, blocker)
                advanceToDecision()
                distribute(bystander to 1, opponent to 3)
                combatDamage()
                listOf(blocker.damage, bystander.damage, before - opponent.life) shouldBe listOf(0, 1, 3)
                advanceTo(Step.PRECOMBAT_MAIN, opponent)
                advanceTo(Step.PRECOMBAT_MAIN, you)
            }
        }
        /** An attacker that divides its 4 damage freely and may assign it as though it weren't blocked. */
        fun Section.dividesOrPasses(words: String, gone: Boolean, dealt: List<Int>, answer: Game.() -> Unit = {}) = rule("510.1b", words) {
            val attacker = you.controls(creature(4, 9) {
                staticAbility { ability = DivideCombatDamageFreely() }
                staticAbility { ability = AssignCombatDamageAsUnblocked() }
            })
            val (blocker, bystander) = List(2) { opponent.controls(creature(0, 9)) }
            attack(attacker)
            block(blocker to attacker)
            if (gone) you.resolves(destroySpell, blocker)
            advanceToDecision()
            answer()
            if (decision != null) distribute(bystander to 1, opponent to 3)
            combatDamage()
            listOf(blocker.damage, bystander.damage, 20 - opponent.life) shouldBe dealt
        }
        dividesOrPasses("or by one that may assign that way, which its division already lets it do", gone = false, listOf(0, 1, 3))
        dividesOrPasses("and with its blocker gone, once it does", gone = true, listOf(0, 1, 3)) { yes() }
        dividesOrPasses("but nothing if it doesn't", gone = true, listOf(0, 0, 0)) { no() }
        /** An attacker that divides its 4 damage freely, with [alsoHas], blocked by a creature with banding. */
        fun Section.bandingDivides(words: String, alsoHas: StaticAbility? = null) = rule("702.22j", words) {
            val attacker = you.controls(creature(4, 9) {
                staticAbility { ability = DivideCombatDamageFreely() }
                alsoHas?.let { staticAbility { ability = it } }
            })
            val (bander, bystander) = opponent.controls(creature(0, 9, Keyword.BANDING)) to opponent.controls(creature(0, 9))
            attack(attacker)
            block(bander to attacker)
            advanceToDecision()
            pending<DistributeDecision>().playerId shouldBe opponent.id
            distribute(bander to 4)
            combatDamage()
            listOf(bander.damage, bystander.damage, opponent.life) shouldBe listOf(4, 0, 20)
        }
        bandingDivides("divided as the defending player chooses once a creature with banding blocks it")
        bandingDivides("even if it may assign as though it weren't blocked", AssignCombatDamageAsUnblocked())
        bandingDivides("or has to", AssignCombatDamageAsUnblocked(optional = false))
        rule("702.22j", "but as its controller chooses again once the creature with banding is gone") {
            val attacker = you.controls(creature(4, 9) {
                staticAbility { ability = DivideCombatDamageFreely() }
                staticAbility { ability = AssignCombatDamageAsUnblocked(optional = false) }
            })
            val (bander, bystander) = opponent.controls(creature(0, 9, Keyword.BANDING)) to opponent.controls(creature(0, 9))
            attack(attacker)
            block(bander to attacker)
            you.resolves(destroySpell, bander)
            advanceToDecision()
            pending<DistributeDecision>().playerId shouldBe you.id
            distribute(bystander to 1, opponent to 3)
            combatDamage()
            (bystander.damage to opponent.life) shouldBe (1 to 17)
        }
        fact("dealt to a creature by an unblocked attacker") {
            val attacker = you.controls(having(AssignUnblockedCombatDamageToDefendingCreature()))
            val idle = opponent.controls(creature(0, 9))
            attack(attacker)
            block()
            advanceToDecision()
            choose(idle)
            combatDamage()
            listOf(idle.damage, opponent.life) shouldBe listOf(3, 20)
        }
        fact("lethal by power rather than toughness") {
            you.controls(static(LethalDamageDeterminedByPower()))
            val wall = you.controls(creature(1, 5))
            opponent.resolves(damageSpell(1), wall)
            wall.inGraveyard shouldBe true
        }
        rule("514.2", "damage that stays through cleanup") {
            val scarred = you.controls(having(DamagePersistsThroughCleanup, toughness = 5))
            you.resolves(damageSpell(2), scarred)
            advanceToNextTurn()
            scarred.damage shouldBe 2
        }
        fact("as though its source had infect, or were colorless") {
            opponent.controls(static(DamageAsThoughSourceHad(Keyword.INFECT)))
            you.resolves(damageSpell(3), opponent)
            opponent.counters(CounterType.POISON) shouldBe 3
            opponent.life shouldBe 20
            val knight = you.controls(creature(1, 9) { keywordAbility(KeywordAbility.protectionFrom(Color.RED)) })
            opponent.controls(static(ColorlessDamageSources(setOf(Color.RED))))
            you.does(Effects.Composite(listOf(gainLife())))
            you.resolves(spell(Patterns.Group.dealDamageToAll(1, Group(creatures)), "{R}"))
            knight.counters(CounterType.MINUS_ONE_MINUS_ONE) + knight.damage shouldBe 1
        }
        fact("a creature it damaged can't regenerate, and is exiled if it dies") {
            val slayer = you.controls(vanilla)
            you.does(slayer) { Effects.GrantStaticAbility(CreaturesDamagedBySourceAreDoomed(), it) }
            val troll = opponent.controls(creature(1, 2))
            opponent.does(troll) { Effects.Regenerate(it) }
            attack(slayer)
            block(troll to slayer)
            combatDamage()
            troll.zone shouldBe Zone.EXILE
        }
        fact("a noncombat bonus") {
            you.controls(static(NoncombatDamageBonus(2)))
            you.resolves(damageSpell(1), opponent)
            opponent.life shouldBe 17
        }
        fact("a noncombat bonus for other sources only, whomever they damage") {
            val pinger = you.controls(artifact {
                staticAbility { ability = NoncombatDamageBonus(2, excludeSelf = true, opponentsOnly = false) }
                activatedAbility { cost = Costs.Free; val it = target(Targets.Any); effect = Effects.DealDamage(1, it) }
            })
            you.activates(pinger, opponent)
            resolve()
            opponent.life shouldBe 19
            you.resolves(damageSpell(1), you)
            you.life shouldBe 17
        }
    }
})
