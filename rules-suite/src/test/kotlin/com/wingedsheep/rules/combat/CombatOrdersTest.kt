package com.wingedsheep.rules.combat

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.mechanics.combat.CombatDeclarationControl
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

/** Orders given to creatures and players about combat: whom to attack, how many must block, and at what price. */
class CombatOrdersTest : RulesTest({
    val creatures = Filter.Creature
    val bear = creature(2, 2)
    fun Game.theirTurn() = advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)

    section("Whom a creature must attack") {
        rule("508.1d", "a player, not a planeswalker") {
            val walker = opponent.controls(planeswalker(3))
            val brute = you.controls(creature(2, 2) { staticAbility { ability = MustAttack(defender = MustAttackDefender.APlayer) } })
            illegal { attack() }
            illegal { attack(brute, defender = walker) }
            attack(brute)
        }
        rule("508.1d", "the controller of the enchanted creature", players = 3) {
            val hunter = you.controls(bear)
            you.resolves(aura { staticAbility { ability = MustAttack(Group(creatures), defender = MustAttackDefender.EnchantedCreatureController) } }, thirdPlayer.controls(bear))
            illegal { attack(hunter, defender = opponent) }
            attack(hunter, defender = thirdPlayer)
        }
        rule("508.1d", "a player other than you", players = 3) {
            you.does(Effects.MustAttackGroup(Group(creatures), MustAttackDefender.PlayerOtherThanYou, Duration.UntilYourNextTurn))
            theirTurn()
            val hunter = opponent.controls(bear)
            illegal { attack(hunter, defender = you) }
            attack(hunter, defender = thirdPlayer)
        }
        rule("508.1d", "this planeswalker") {
            val gideon = you.controls(planeswalker(6) {
                loyaltyAbility(+2) {
                    target(Targets.Opponent)
                    effect = Effects.MustAttackGroup(Group(creatures.targetOpponentControls()), MustAttackDefender.Source, Duration.DuringAffectedPlayersNextTurn)
                }
            })
            val hunter = opponent.controls(bear)
            you.activates(gideon, opponent)
            theirTurn()
            illegal { attack() }
            illegal { attack(hunter, defender = you) }
            attack(hunter, defender = gideon)
        }
        rule("508.1d", "an opponent with the most life, or any of them if they are tied", players = 3) {
            val herald = you.controls(creature(2, 2) { staticAbility { ability = MustAttack(defender = MustAttackDefender.OpponentWithMostLife) } })
            you.life = 30
            illegal { attack() }
            for (tied in listOf(opponent, thirdPlayer)) legal { attack(herald, defender = tied) }
            thirdPlayer.life = 21
            illegal { attack(herald, defender = opponent) }
            attack(herald, defender = thirdPlayer)
        }
        rule("508.1c", "not a player who won the roll against it, for this combat") {
            val dragon = you.controls(creature(4, 4))
            opponent.does(dragon) { Effects.GrantStaticAbility(CantAttackYou(coversPlaneswalkers = true), it, Duration.EndOfCombat, gainsAbility = false) }
            you.does(Effects.AddCombatPhase)
            illegal { attack(dragon) }
            advanceTo(Step.END_COMBAT)
            advanceTo(Step.BEGIN_COMBAT)
            attack(dragon)
        }
    }

    section("When it must attack") {
        rule("508.1d", "only if the source of the requirement does") {
            val leader = you.controls(creature(2, 2) {
                staticAbility { ability = MustAttack(Group.AllCreaturesYouControl, joins = JoinAttackOf.Source) }
            })
            val (one, other) = List(2) { you.controls(bear) }
            legal { attack(one) }
            illegal { attack(leader, one) }
            attack(leader, one, other)
        }
        rule("508.1d", "only if another of them does") {
            you.controls(static(MustAttack(Group(creatures), joins = JoinAttackOf.AnyMember)))
            val (one, other) = List(2) { you.controls(bear) }
            legal { attack() }
            illegal { attack(one) }
            attack(one, other)
        }
        /** "If a creature an opponent controls attacks, all creatures that opponent controls attack if able." */
        val opponentsAttackTogether = MustAttack(Group(creatures.opponentControls()), joins = JoinAttackOf.MemberWithSameController)
        rule("508.1d", "only if another creature that opponent controls does, abilities or not") {
            you.controls(static(opponentsAttackTogether))
            theirTurn()
            val (one, other) = List(2) { opponent.controls(bear) }
            opponent.does(other) { Effects.RemoveAllAbilities(it) }
            legal { attack() }
            illegal { attack(one) }
            illegal { attack(other) }
            attack(one, other)
        }
        rule("508.1d", "but the player whose opponents attack together may attack with one creature") {
            you.controls(static(opponentsAttackTogether))
            val (one, _) = List(2) { you.controls(bear) }
            attack(one)
        }
        rule("508.1d", "and creatures unable to attack stay home while the others attack together") {
            you.controls(static(opponentsAttackTogether))
            theirTurn()
            val (one, other) = List(2) { opponent.controls(bear) }
            opponent.controls(bear, tapped = true)
            opponent.controls(bear, summoningSick = true)
            opponent.controls(creature(0, 4) { keywords(Keyword.DEFENDER) })
            opponent.controls(creature(2, 2) { staticAbility { ability = CantAttack() } })
            illegal { attack(one) }
            attack(one, other)
        }
        rule("508.1d", "and nobody has to pay for the rest to attack together") {
            you.controls(static(opponentsAttackTogether))
            you.controls(static(AttackTax(Amount.Fixed(1))))
            theirTurn()
            val (one, _) = List(2) { opponent.controls(bear) }
            repeat(2) { opponent.controls(land("Basic Land — Forest")) }
            attack(one)
        }
        rule("508.1d", "during its controller's next combat, whenever that is") {
            opponent.controls(bear).let { you.does(it) { t -> Effects.MarkMustAttackNextCombat(t) } }
            theirTurn()
            illegal { attack() }
        }
        rule("508.1d", "during its controller's next turn") {
            val mine = you.controls(bear)
            you.does(mine) { Effects.MarkMustAttackNextTurn(it) }
            attack() // not this turn
            theirTurn()
            advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            illegal { attack() }
            attack(mine)
        }
        /** "{0}: Enchanted creature attacks this turn if able.", put on [host]. */
        fun Game.prodding(host: Obj) = you.resolves(aura { activatedAbility { cost = Costs.Free; effect = Effects.MarkMustAttackThisTurn(EffectTarget.EnchantedCreature) } }, host)
        rule("508.1d", "this turn, if it is the enchanted creature as the ability resolves") {
            val (host, other) = List(2) { you.controls(bear) }
            val aura = prodding(host)
            legal { attack() }
            you.activates(aura)
            resolve()
            illegal { attack() }
            illegal { attack(other) }
            attack(host)
            theirTurn()
            advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            attack() // only that turn
        }
        rule("608.2h", "this turn, though the Aura left before its ability resolved") {
            val host = you.controls(bear)
            val aura = prodding(host)
            you.activates(aura)
            opponent.casts(destroySpell, aura)
            resolveTop()
            aura.inGraveyard shouldBe true
            resolve()
            illegal { attack() }
            attack(host)
        }
        rule("400.7", "but not once the enchanted creature has left and come back") {
            val host = you.controls(creature(2, 2, Keyword.HASTE))
            you.activates(prodding(host))
            opponent.does(host) { Effects.Move(it, Zone.EXILE) then Effects.Move(it, Zone.BATTLEFIELD) }
            resolve()
            host.onBattlefield shouldBe true
            attack()
        }
        rule("508.1d", "this turn, if it is the equipped creature as the ability resolves") {
            val (first, second) = List(2) { you.controls(bear) }
            val prod = you.controls(equipment { activatedAbility { cost = Costs.Free; effect = Effects.MarkMustAttackThisTurn(EffectTarget.EquippedCreature) } })
            you.activates(prod, first)
            resolve()
            you.activates(prod, index = 1)
            resolve()
            you.activates(prod, second)
            resolve()
            illegal { attack(second) }
            attack(first)
        }
        rule("508.1d", "one player, this turn and until the end of your next", players = 3) {
            val mine = you.controls(bear)
            you.does(mine, thirdPlayer) { creature, player -> Effects.MarkMustAttackThroughYourNextTurn(creature, player) }
            repeat(2) {
                illegal { attack() }
                illegal { attack(mine, defender = opponent) }
                attack(mine, defender = thirdPlayer)
                theirTurn()
                advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            }
            attack()
        }
    }

    section("Who must block it") {
        val (one, two) = 0 to 1
        fun Section.blockedBy(words: String, quota: BlockerQuota, vararg legal: List<Int>) = rule("509.1c", words) {
            val unicorn = you.controls(creature(1, 9) { staticAbility { ability = MustBeBlocked(quota = quota) } })
            val walls = List(2) { opponent.controls(bear) }
            attack(unicorn)
            for (choice in listOf(emptyList(), listOf(one), listOf(one, two)) - legal.toSet()) illegal { block(*choice.map { walls[it] to unicorn }.toTypedArray()) }
            block(*legal.first().map { walls[it] to unicorn }.toTypedArray())
        }
        blockedBy("everything able to", BlockerQuota.EVERY, listOf(one, two))
        blockedBy("two or more if able", BlockerQuota.AT_LEAST_TWO, listOf(one, two))
        rule("509.1c", "one if able and two if able are independent requirements") {
            val prey = you.controls(creature(1, 9) {
                staticAbility { ability = MustBeBlocked() }
                staticAbility { ability = MustBeBlocked(quota = BlockerQuota.AT_LEAST_TWO) }
            })
            val lone = opponent.controls(bear)
            attack(prey)
            illegal { block() }
            block(lone to prey)
        }
        blockedBy("exactly one creature", BlockerQuota.EXACTLY_ONE, listOf(one))
        rule("509.1c", "at least one creature, this turn") {
            val prey = you.controls(creature(1, 9))
            you.does(prey) { Effects.MustBeBlocked(it, allCreatures = false) }
            val walls = List(2) { opponent.controls(bear) }
            attack(prey)
            illegal { block() }
            block(walls[1] to prey)
        }
        rule("509.1c", "but nobody has to do what they can't, such as block a creature with flying") {
            val hunter = you.controls(creature(3, 3, Keyword.FLYING))
            val wall = opponent.controls(creature(0, 4))
            you.does(hunter, wall) { attacker, blocker -> Effects.ForceBlock(blocker, attacker) }
            attack(hunter)
            advanceTo(Step.DECLARE_BLOCKERS)
            block()
            combatDamage()
            opponent.life shouldBe 17
        }
    }

    section("Given to the creature an Aura enchants, by its activated ability") {
        fun Game.order(host: Obj, effect: ActivatedAbilityBuilder.() -> Effect, vararg targets: Obj) {
            val aura = you.resolves(aura { activatedAbility { cost = Costs.Free; this.effect = effect() } }, host)
            you.activates(aura, *targets)
            resolve()
        }
        val enchanted = EffectTarget.EnchantedCreature
        rule("508.1c", "it can't attack") {
            val host = you.controls(bear)
            order(host, { Effects.CantAttack(enchanted) })
            illegal { attack(host) }
        }
        rule("701.15b", "it is goaded") {
            val host = you.controls(bear)
            order(host, { Effects.Goad(enchanted) })
            illegal { attack() }
            attack(host)
        }
        rule("702.3b", "it can attack as though it didn't have defender") {
            val host = you.controls(creature(2, 2, Keyword.DEFENDER))
            illegal { attack(host) }
            order(host, { Effects.CanAttackDespiteDefenderThisTurn(enchanted) })
            attack(host)
        }
        rule("508.1h", "it can't attack without paying for each creature of a type") {
            val host = you.controls(bear)
            order(host, { Effects.GrantAttackBlockTaxPerCreatureType(enchanted, "Bear", "{1}") })
            attack(host)
            declineToPay()
            combatDamage()
            opponent.life shouldBe 20
        }
        rule("509.1b", "it can't be blocked except by some creatures") {
            val host = you.controls(bear)
            val (wall, golem) = opponent.controls(bear) to opponent.controls(creature(1, 1, type = "Artifact Creature — Golem"))
            order(host, { Effects.GrantCantBeBlockedExceptBy(enchanted, Filter.Artifact) })
            attack(host)
            illegal { block(wall to host) }
            block(golem to host)
        }
        rule("509.1c", "it blocks a certain attacker") {
            val (one, two) = List(2) { you.controls(bear) }
            val host = opponent.controls(bear)
            order(host, { Effects.ForceBlock(enchanted, target(TargetFilter.Creature)) }, two)
            attack(one, two)
            illegal { block() }
            illegal { block(host to one) }
            block(host to two)
        }
        rule("509.1c", "at least one creature blocks it") {
            val host = you.controls(bear)
            order(host, { Effects.MustBeBlocked(enchanted, allCreatures = false) })
            val wall = opponent.controls(bear)
            attack(host)
            illegal { block() }
            block(wall to host)
        }
    }

    section("At a price") {
        val tapToFight = CantAttackOrBlockUnlessPay(Amount.Fixed(1), tapUndeclared = creatures)
        val fighter = creature(4, 4) { staticAbility { ability = tapToFight } }

        rule("508.1h", "tap an undeclared creature, even a summoning-sick one, to attack") {
            val attacker = you.controls(fighter)
            val guard = you.controls(creature(2, 2, Keyword.VIGILANCE))
            you.controls(bear, tapped = true)
            you.controls(artifact())
            opponent.controls(bear)
            illegal { attack(attacker, guard) }
            val helper = you.controls(creature(1, 1) { countsEach(Triggers.self.becomesTapped()) }, summoningSick = true)
            attack(attacker, guard)
            pending<SelectCardsDecision>().options shouldBe listOf(helper.id)
            illegal { choose(guard) }
            choose(helper)
            helper.isTapped shouldBe true
            guard.isTapped shouldBe false
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
            combatDamage()
            opponent.life shouldBe 14
        }
        rule("508.1j", "two attackers cannot use the same helper or strand a more restrictive tap cost") {
            val one = you.controls(fighter)
            val two = you.controls(creature(4, 4) {
                staticAbility { ability = tapToFight.copy(tapUndeclared = creatures.powerAtLeast(3)) }
            })
            val big = you.controls(creature(3, 3))
            illegal { attack(one, two) }
            val small = you.controls(bear)
            attack(one, two)
            pending<SelectCardsDecision>().options shouldBe listOf(small.id)
            choose(small)
            pending<SelectCardsDecision>().options shouldBe listOf(big.id)
            choose(big)
            small.isTapped shouldBe true
            big.isTapped shouldBe true
        }
        rule("508.1g", "an optional enlistment cannot consume the only helper for a mandatory cost") {
            val attacker = you.controls(fighter)
            val knight = you.controls(creature(2, 2) { staticAbility { ability = Enlist } })
            val helper = you.controls(bear)
            attack(attacker, knight)
            pending<SelectCardsDecision>().minSelections shouldBe 1
            choose(helper)
            helper.isTapped shouldBe true
            knight.power shouldBe 2
        }
        rule("508.1j", "cancelling the mana tax also cancels the reserved tap payment") {
            val attacker = you.controls(fighter)
            val helper = you.controls(bear)
            opponent.controls(static(AttackTax(Amount.Fixed(1))))
            attack(attacker)
            choose(helper)
            declineToPay()
            helper.isTapped shouldBe false
            attacker.isTapped shouldBe false
            attack()
        }
        rule("509.1d", "a block requires tapping an undeclared creature other than the blocker") {
            val attacker = you.controls(bear)
            val blocker = opponent.controls(fighter)
            val helper = opponent.controls(bear)
            attack(attacker)
            illegal { block(blocker to attacker, helper to attacker) }
            block(blocker to attacker)
            pending<SelectCardsDecision>().options shouldBe listOf(helper.id)
            illegal { choose(blocker) }
            choose(helper)
            helper.isTapped shouldBe true
            blocker.isTapped shouldBe false
            combatDamage()
            opponent.life shouldBe 20
        }
        rule("509.1f", "the helper stays untapped until the block's mana tax is confirmed") {
            you.controls(static(BlockTax(Amount.Fixed(1))))
            val attacker = you.controls(bear)
            val blocker = opponent.controls(fighter)
            val helper = opponent.controls(bear)
            attack(attacker)
            block(blocker to attacker)
            choose(helper)
            helper.isTapped shouldBe false
            payMana("{1}")
            helper.isTapped shouldBe true
            combatDamage()
            opponent.life shouldBe 20
        }
        rule("509.1c", "a requirement never forces the defender to pay the tap cost") {
            val attacker = you.controls(bear)
            val blocker = opponent.controls(fighter)
            val helper = opponent.controls(bear)
            you.does(attacker, blocker) { a, b -> Effects.ForceBlock(b, a) }
            attack(attacker)
            block()
            helper.isTapped shouldBe false
            combatDamage()
            opponent.life shouldBe 18
        }
        rule("508.1h", "an Aura counts its controller's hand when taxing the enchanted attacker") {
            val attacker = you.controls(bear)
            opponent.resolves(aura {
                keywords(Keyword.FLASH)
                staticAbility { ability = CantAttackOrBlockUnlessPay(DynamicAmounts.cardsInYourHand()) }
            }, attacker)
            repeat(2) { opponent.holds(land()) }
            attack(attacker)
            pending<SelectManaSourcesDecision>().requiredCost shouldBe "{2}"
            payMana("{2}")
        }
        rule("508.1d", "a tax to attack that isn't a tax to block, and the reverse") {
            fun creatureTaxed(attacking: Boolean) = creature(2, 2) {
                staticAbility { ability = CantAttackOrBlockUnlessPay(DynamicAmounts.fixed(3), appliesToAttacking = attacking, appliesToBlocking = !attacking) }
            }
            val (attacker, blocker) = listOf(true, false).map { opponent.controls(creatureTaxed(it)) }
            val raider = you.controls(bear)
            attack(raider)
            block(attacker to raider)
            decision shouldBe null
            combatDamage()
            theirTurn()
            attack(blocker)
            decision shouldBe null
        }
        rule("508.1h", "a tax on all attackers locks in X and counts each defender once", players = 3) {
            val source = you.controls(enchantment {
                activatedAbility {
                    cost = Costs.Mana("{X}")
                    effect = Effects.GrantStaticAbility(
                        AttackTax(DynamicAmounts.xValue(), coversAllDefenders = true), EffectTarget.Controller
                    )
                }
            })
            you.activates(source, x = 2, paying = "{X}")
            resolve()
            you.does(source) { Effects.Destroy(it) }
            val walker = thirdPlayer.controls(planeswalker(4))
            attackEach(you.controls(bear) to opponent, you.controls(bear) to walker)
            pending<SelectManaSourcesDecision>().requiredCost shouldBe "{4}"
            payMana("{4}")
        }
        rule("508.1d", "a creature required to attack may stay home under a cost of zero") {
            you.controls(creature(2, 2) { staticAbility { ability = MustAttack() } })
            you.does(Effects.GrantStaticAbility(
                AttackTax(DynamicAmounts.fixed(0), coversAllDefenders = true), EffectTarget.Controller
            ))
            attack()
        }
        for (x in 0..1) rule("509.1c", "a blocker may decline a granted cost of {$x} even when every creature must block") {
            val attacker = you.controls(creature(1, 9) {
                staticAbility { ability = MustBeBlocked(quota = BlockerQuota.EVERY) }
            })
            val blocker = opponent.controls(bear)
            val source = you.controls(enchantment {
                activatedAbility {
                    cost = Costs.Mana("{X}{R}")
                    effect = Effects.GrantStaticAbility(BlockTax(DynamicAmounts.xValue()), EffectTarget.Controller)
                }
            })
            you.activates(source, x = x, paying = "{X}{R}")
            resolve()
            you.does(source) { Effects.Destroy(it) }
            attack(attacker)
            block(blocker to attacker)
            pending<SelectManaSourcesDecision>().requiredCost shouldBe "{$x}"
            pending<SelectManaSourcesDecision>().autoPayable shouldBe (x == 0)
            declineToPay()
            legal {
                block()
                decision shouldBe null
                combatDamage()
                opponent.life shouldBe 19
            }
            block(blocker to attacker)
            if (x == 0) pay() else payMana("{1}")
            combatDamage()
            opponent.life shouldBe 20
        }
        rule("508.1d", "a tax to attack your planeswalkers too, or only you") {
            val walker = opponent.controls(planeswalker(3))
            opponent.controls(static(AttackTax(DynamicAmounts.fixed(1), coversPlaneswalkers = true)))
            attack(you.controls(bear), defender = walker)
            payMana("{1}")
        }
        rule("508.1h", "a tax in life, only for those attacking you, and only if they can pay") {
            opponent.controls(static(AttackTax(Amount.Fixed(0), lifePerAttacker = 3)))
            val walker = opponent.controls(planeswalker(9))
            val bears = List(3) { you.controls(bear) }
            attackEach(bears[0] to opponent, bears[1] to opponent, bears[2] to walker)
            if (decision is YesNoDecision) yes()
            you.life shouldBe 14
        }
        rule("119.4", "a tax in life can't be paid without enough of it") {
            opponent.controls(static(AttackTax(Amount.Fixed(0), lifePerAttacker = 3)))
            you.does(Effects.SetLifeTotal(5))
            val bears = List(2) { you.controls(bear) }
            illegal { attack(*bears.toTypedArray()); if (decision is YesNoDecision) yes() }
        }
        rule("508.1h", "a tax only while something is true, in colored mana too, for each attacking you") {
            opponent.controls(static(AttackTax(manaPerAttacker = ManaCost.parse("{W}"), condition = Conditions.YouControl(Filter.Artifact))))
            val walker = opponent.controls(planeswalker(9))
            val bears = List(2) { you.controls(bear) }
            legal { attackEach(bears[0] to opponent, bears[1] to walker) }
            opponent.controls(artifact())
            attackEach(bears[0] to opponent, bears[1] to walker)
            payMana("{W}")
        }
        rule("508.1d", "returning an enchantment to hand") {
            val serpent = you.controls(creature(4, 4) { staticAbility { ability = CantAttackUnlessPermanentCost(Filter.Enchantment, action = AttackPermanentCostAction.RETURN_TO_HAND) } })
            illegal { attack(serpent) }
            val charm = you.controls(enchantment())
            attack(serpent)
            if (decision != null) choose(charm)
            charm.zone shouldBe Zone.HAND
        }
        rule("508.1c", "it can't attack you or your planeswalkers") {
            val mine = opponent.controls(planeswalker(3))
            val vowed = you.controls(bear)
            opponent.controls(static(CantAttackYou(Group(creatures), coversPlaneswalkers = true)))
            illegal { attack(vowed) }
            illegal { attack(vowed, defender = mine) }
        }
        rule("508.1c", "it can't attack a player, but may attack their planeswalker") {
            val walker = opponent.controls(planeswalker(3))
            val hunter = you.controls(bear)
            you.controls(static(CantAttackUnless(Conditions.Not(Conditions.YouControl(anything)), filter = Group(creatures), coversPlaneswalkers = false)))
            illegal { attack(hunter) }
            attack(hunter, defender = walker)
        }
        rule("508.1d", "a tax to attack your planeswalkers, but not you") {
            val walker = opponent.controls(planeswalker(3))
            opponent.controls(static(AttackTax(DynamicAmounts.fixed(1), coversPlaneswalkers = true, coversPlayer = false)))
            val raider = you.controls(bear)
            legal {
                attack(raider)
                decision shouldBe null
            }
            attack(raider, defender = walker)
            payMana("{1}")
        }
        rule("508.1c", "it can't attack your battles either", players = 3) {
            val siege = you.casts(permanent("Battle — Siege") { startingDefense = 3 })
            resolveTop()
            chooseOption(1) // protected by the third player
            val vow = you.controls(static(CantAttackYou(Group(creatures), coversBattles = true)))
            val vowed = opponent.controls(bear)
            theirTurn()
            illegal { attack(vowed, defender = siege) }
            you.does(vow) { Effects.Destroy(it) }
            attack(vowed, defender = siege)
        }
        rule("508.1c", "it can't attack the same player twice in a turn", players = 3) {
            val thirster = you.controls(creature(6, 6) {
                staticAbility { ability = CantAttackYou(previouslyAttackedThisTurn = true) }
                triggeredAbility { trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer); effect = Effects.Untap(EffectTarget.Self) then Effects.AddCombatPhase }
            })
            attack(thirster, defender = opponent)
            advanceTo(Step.END_COMBAT); advanceTo(Step.BEGIN_COMBAT)
            illegal { attack(thirster, defender = opponent) }
            attack(thirster, defender = thirdPlayer)
        }
        rule("508.1h", "a tax that depends on the attacker, only for those attacking whoever asks for it", players = 3) {
            opponent.controls(static(AttackTax(DynamicAmounts.propertyOf(EffectTarget.IterationEntity, EntityNumericProperty.Power))))
            val (small, big) = you.controls(creature(1, 1)) to you.controls(creature(4, 4))
            attackEach(small to opponent, big to thirdPlayer)
            payMana("{1}")
            combatDamage()
            (opponent.life to thirdPlayer.life) shouldBe (19 to 16)
        }
    }

    section("Declared by someone else") {
        rule("508.1", "you choose which of their creatures attack") {
            val theirs = List(2) { opponent.controls(bear) }
            theirTurn()
            you.does(Effects.ChooseAttackersAndBlockersThisTurn())
            advanceTo(Step.DECLARE_ATTACKERS)
            CombatDeclarationControl.inputActorFor(state, opponent.id) shouldBe you.id
            attack(theirs[0])
            combatDamage()
            you.life shouldBe 18
        }
        rule("508.4", "a token enters attacking whoever its controller chooses", players = 3) {
            attack(you.controls(creature(1, 1) {
                triggeredAbility { trigger = Triggers.self.attacks(); effect = Effects.CreateToken(3, 3, creatureTypes = setOf("Bird"), tapped = true, attacking = true, attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES) }
            }))
            resolve()
            choose(thirdPlayer)
            combatDamage()
            seats.map { it.life } shouldBe listOf(20, 19, 17)
        }
        rule("508.4", "a token copy enters tapped and attacking") {
            attack(you.controls(creature(2, 2) {
                triggeredAbility { trigger = Triggers.self.attacks(); effect = Effects.CreateTokenCopyOfTarget(EffectTarget.Self, tapped = true, attacking = true) }
            }))
            resolve()
            you.tokens.single().isTapped shouldBe true
            combatDamage()
            opponent.life shouldBe 16
        }
    }

    section("Changed on the way") {
        val redirect = enchantment {
            keywords(Keyword.FLASH)
            triggeredAbility {
                trigger = Triggers.self.enters()
                triggerRestriction = Conditions.IsInStep(Step.DECLARE_ATTACKERS, yoursOnly = false)
                val player = target(Targets.Player)
                val attackers = targets(
                    TargetFilter(Filter.Creature.attacking().opponentOfTargetPlayerControls(player)),
                    unlimited = true, optional = true
                )
                effect = Effects.ForEachTargetOf(
                    attackers,
                    Effects.ReselectAttackDefender(EffectTarget.IterationEntity, defender = player)
                )
            }
        }
        rule("508.7", "several attackers change defender together without attacking again", players = 3) {
            val first = you.controls(creature(3, 3) {
                triggeredAbility { trigger = Triggers.self.attacks(); effect = Effects.GainLife(1) }
            })
            val second = you.controls(bear)
            attack(first, second)
            resolve()
            opponent.resolves(redirect)
            chooseTargets(thirdPlayer)
            chooseTargets(first, second)
            resolve()
            combatDamage()
            seats.map { it.life } shouldBe listOf(21, 20, 15)
        }
        rule("102.3", "a player's teammate cannot be made to attack them", players = 4, format = Format.TwoHeadedGiant()) {
            val attacker = you.controls(bear)
            attack(attacker, defender = seats[2])
            val change = instant {
                val player = target(Targets.Player)
                val creature = target(TargetFilter(Filter.Creature.attacking().opponentOfTargetPlayerControls(player)))
                effect = Effects.ReselectAttackDefender(creature, defender = player)
            }
            illegal { you.casts(change, seats[1], attacker) }
            legal { you.casts(change, seats[3], attacker) }
        }
        val shield = enchantment {
            triggeredAbility {
                trigger = Triggers.you.isAttacked()
                interveningIf = Conditions.CompareAmounts(
                    DynamicAmounts.countPlayersWith(
                        Player.EachOtherPlayer,
                        Conditions.All(
                            Conditions.PlayerIsOpponentOf(Player.You, Player.ActivePlayer),
                            Conditions.CompareAmounts(
                                DynamicAmounts.battlefield(
                                    Player.Each,
                                    Filter.Creature.attackingPlayer(EffectTarget.Controller)
                                ).count(),
                                ComparisonOperator.EQ, 0
                            )
                        )
                    ),
                    ComparisonOperator.GT, 0
                )
                effect = Effects.PreventDamage(combatOnly = true, duration = Duration.EndOfCombat)
            }
        }
        rule("603.4", "an attack spares another opponent", players = 3) {
            opponent.controls(shield)
            attack(you.controls(bear))
            resolve()
            combatDamage()
            opponent.life shouldBe 20
        }
        rule("603.4", "all opponents are attacked", players = 3) {
            opponent.controls(shield)
            attackEach(you.controls(bear) to opponent, you.controls(bear) to thirdPlayer)
            combatDamage()
            opponent.life shouldBe 18
        }
        for (legalTarget in listOf(true, false)) {
            rule("702.134c", "equipment notices an innate mentor ability only if it resolves (legal target $legalTarget)") {
                val gear = you.controls(equipment {
                    triggeredAbility {
                        trigger = Triggers.attached.mentors()
                        effect = Effects.AddCounters(CounterType.SHIELD, 1, EffectTarget.TriggeringEntity)
                    }
                })
                val teacher = you.controls(creature(3, 3) { mentor() })
                val student = you.controls(bear)
                you.activates(gear, teacher)
                resolve()
                attack(teacher, student)
                chooseTargets(student)
                if (!legalTarget) you.does(student) { Effects.ModifyStats(2, 2, it) }
                resolve()
                stackSize shouldBe 0
                student.counters(CounterType.SHIELD) shouldBe if (legalTarget) 1 else 0
            }
        }

        rule("508.7", "whom it attacks is reselected, among players", players = 3) {
            val goat = you.controls(creature(3, 3) { activatedAbility { cost = Costs.Free; effect = Effects.ReselectAttackDefender(EffectTarget.Self, AttackAssignment.RESELECT_PLAYER) } })
            opponent.controls(planeswalker(3))
            attack(goat)
            you.activates(goat)
            resolve()
            choose(thirdPlayer)
            combatDamage()
            seats.map { it.life } shouldBe listOf(20, 20, 17)
        }
        rule("506.4", "a creature joins an attack") {
            val pirate = you.controls(creature(5, 5), tapped = true)
            attack(you.controls(bear))
            you.does(pirate) { Effects.ReselectAttackDefender(it, AttackAssignment.JOIN_ATTACK) }
            if (decision != null) choose(opponent)
            combatDamage()
            opponent.life shouldBe 13
        }
        rule("509.1h", "a blocker leaves combat, and what only it blocked is unblocked after all") {
            for ((unblock, life) in listOf(false to 20, true to 18)) {
                val attacker = you.controls(bear)
                val efreet = opponent.controls(creature(3, 6))
                attack(attacker)
                block(efreet to attacker)
                you.does(efreet) { Effects.RemoveFromCombat(it, unblockSoleBlockedAttackers = unblock) }
                combatDamage()
                opponent.life shouldBe life
                advanceTo(Step.PRECOMBAT_MAIN, whose = opponent); advanceTo(Step.PRECOMBAT_MAIN, whose = you)
                you.does(Effects.DestroyAll(creatures))
            }
        }
        rule("509.4", "a token enters blocking") {
            val attacker = you.controls(bear)
            attack(attacker)
            block()
            opponent.does(attacker) { Effects.CreateToken(4, 4, creatureTypes = setOf("Wall")) then
                Effects.ForEachInCollection(CollectionSlot.CreatedTokens, Effects.BecomeBlocking(EffectTarget.IterationEntity, it, entering = true)) }
            combatDamage()
            attacker.onBattlefield shouldBe false
        }
        rule("510.1a", "assigns damage equal to its toughness, even when that is less") {
            you.controls(static(AssignDamageEqualToToughness(Group(creatures.youControl()), onlyWhenToughnessGreaterThanPower = false)))
            attack(you.controls(creature(5, 1)), you.controls(creature(1, 4)))
            combatDamage()
            opponent.life shouldBe 15
        }
        rule("701.43a", "exerted as it attacks, unless it already was this turn") {
            val celebrant = you.controls(creature(2, 2) {
                staticAbility { ability = ExertAsItAttacks(onlyIfNotExertedThisTurn = true) }
                triggeredAbility { trigger = Triggers.self.exertedAsItAttacks(); effect = Effects.Untap(EffectTarget.Self) then Effects.AddCombatPhase }
            })
            attack(celebrant)
            choose(celebrant)
            resolve()
            advanceTo(Step.END_COMBAT); advanceTo(Step.BEGIN_COMBAT)
            attack(celebrant)
            decision shouldBe null
        }
        rule("506.4", "a creature joins an attack against the player its ability's source attacks", players = 3) {
            val shuttle = you.controls(creature(1, 1) {
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    val stowaway = target(TargetFilter.CreatureYouControl)
                    effect = Effects.ReselectAttackDefender(stowaway, AttackAssignment.JOIN_AGAINST_DEFENDING_PLAYER)
                }
            })
            val stowaway = you.controls(creature(5, 5), tapped = true)
            attack(shuttle, defender = thirdPlayer)
            chooseTargets(stowaway)
            resolve()
            decision shouldBe null
            combatDamage()
            seats.map { it.life } shouldBe listOf(20, 20, 14)
        }
    }

    section("What it remembers") {
        fact("creatures it blocked, or was blocked by, this turn and this combat") {
            val (attacker, wall) = you.controls(creature(1, 9)) to opponent.controls(creature(1, 9))
            attack(attacker)
            block(wall to attacker)
            matching(creatures.wasBlockedByThisCombat(EffectTarget.Self), wall) shouldBe setOf(attacker)
            combatDamage()
            matching(creatures.wasBlockedByThisCombat(EffectTarget.Self), wall) shouldBe emptySet()
            matching(creatures.wasBlockedByThisTurn(EffectTarget.Self), wall) shouldBe setOf(attacker)
            matching(creatures.wasBlockedThisTurn()) shouldBe setOf(attacker)
            matching(creatures.blockedThisTurn()) shouldBe setOf(wall)
        }
    }
})
