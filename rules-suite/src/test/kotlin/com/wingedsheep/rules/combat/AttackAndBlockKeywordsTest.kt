package com.wingedsheep.rules.combat

import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.matchers.shouldBe

/** Keywords that do something when a creature attacks, blocks, becomes blocked or connects. */
class AttackAndBlockKeywordsTest : RulesTest({
    section("Combat damage assignment") {
        rule("510.1c", "the defending player can divide an attacker's damage freely between blockers") {
            opponent.controls(enchantment { flags(AbilityFlag.DEFENDER_ASSIGNS_ATTACKER_DAMAGE) })
            val attacker = you.controls(creature(4, 6))
            val (first, second) = List(2) { opponent.controls(creature(1, 3)) }
            attack(attacker)
            block(first to attacker, second to attacker)
            advanceToDecision()
            decision!!.playerId shouldBe opponent.id
            assign((attacker to first) to 2, (attacker to second) to 2)
            combatDamage()
            first.onBattlefield shouldBe true
            second.onBattlefield shouldBe true
        }
        rule("702.19b", "the defending player also divides a trampler's damage from its only blocker") {
            opponent.controls(enchantment { flags(AbilityFlag.DEFENDER_ASSIGNS_ATTACKER_DAMAGE) })
            val attacker = you.controls(creature(4, 6, Keyword.TRAMPLE))
            val blocker = opponent.controls(creature(1, 1))
            attack(attacker)
            block(blocker to attacker)
            advanceToDecision()
            decision!!.playerId shouldBe opponent.id
            assign((attacker to blocker) to 4, (attacker to opponent) to 0)
            combatDamage()
            opponent.life shouldBe 20
        }
        rule("510.1c", "its controller still assigns the damage of a creature attacking a planeswalker") {
            opponent.controls(enchantment { flags(AbilityFlag.DEFENDER_ASSIGNS_ATTACKER_DAMAGE) })
            val walker = opponent.controls(planeswalker(3))
            val attacker = you.controls(creature(4, 6))
            val (first, second) = List(2) { opponent.controls(creature(1, 3)) }
            attack(attacker, defender = walker)
            block(first to attacker, second to attacker)
            advanceToDecision()
            decision!!.playerId shouldBe you.id
        }
    }

    keyword(Keyword.EXALTED) {
        rule("702.83b", "a creature attacking alone gets +1/+1 for each instance you control") {
            val squire = you.controls(creature(1, 1, Keyword.EXALTED))
            you.controls(creature(0, 1, Keyword.EXALTED))
            attack(squire)
            resolve()
            squire.stats shouldBe (3 to 3)
        }
        rule("702.83b", "an instance gained counts beside a printed one") {
            val squire = you.controls(creature(1, 1, Keyword.EXALTED))
            you.does(squire) { Effects.GrantKeyword(Keyword.EXALTED, it) }
            attack(squire)
            resolve()
            squire.stats shouldBe (3 to 3)
        }
        rule("613.1f", "a counter gives it back to a creature that lost its abilities") {
            val squire = you.controls(creature(1, 1, Keyword.EXALTED))
            you.does(squire) { Effects.RemoveAllAbilities(it) }
            squire.withCounters(CounterType.EXALTED, 1)
            attack(squire)
            resolve()
            squire.stats shouldBe (2 to 2)
        }
        rule("702.83b", "doesn't trigger when two creatures attack") {
            val squire = you.controls(creature(1, 1, Keyword.EXALTED))
            attack(squire, you.controls(creature(2, 2)))
            stackSize shouldBe 0
        }
    }

    keyword(Keyword.FLANKING) {
        rule("702.25a", "a blocker without flanking gets -1/-1, one with it doesn't") {
            val knight = you.controls(creature(2, 2, Keyword.FLANKING))
            val bear = opponent.controls(creature(2, 2))
            val theirKnight = opponent.controls(creature(2, 2, Keyword.FLANKING))
            attack(knight)
            block(bear to knight, theirKnight to knight)
            resolve()
            bear.stats shouldBe (1 to 1)
            theirKnight.stats shouldBe (2 to 2)
        }
    }

    keyword(Keyword.BUSHIDO) {
        rule("702.45a", "gets +N/+N whether it blocks or becomes blocked") {
            val attacker = you.controls(creature(2, 2) { keywordAbility(KeywordAbility.bushido(1)) })
            val blocker = opponent.controls(creature(2, 2) { keywordAbility(KeywordAbility.bushido(2)) })
            attack(attacker)
            block(blocker to attacker)
            resolve()
            attacker.stats shouldBe (3 to 3)
            blocker.stats shouldBe (4 to 4)
        }
        rule("702.45a", "or +X/+X, counted as the ability resolves") {
            val samurai = you.controls(creature(2, 2) {
                keywordAbility(KeywordAbility.bushido(DynamicAmounts.battlefield(Player.You, Filter.Artifact).count()))
            })
            val bear = opponent.controls(creature(2, 2))
            repeat(3) { you.controls(artifact()) }
            attack(samurai)
            block(bear to samurai)
            resolve()
            samurai.stats shouldBe (5 to 5)
        }
    }

    keyword(Keyword.RAMPAGE) {
        rule("702.23a", "gets +N/+N for each blocker beyond the first") {
            val beast = you.controls(creature(3, 3) { rampage(2) })
            val blockers = List(3) { opponent.controls(creature(1, 1)) }
            attack(beast)
            block(*blockers.map { it to beast }.toTypedArray())
            resolve()
            beast.stats shouldBe (7 to 7)
        }
    }

    keyword(Keyword.AFFLICT) {
        rule("702.130a", "the defending player loses N life when it becomes blocked") {
            val demon = you.controls(creature(2, 2) { afflict(2) })
            val bear = opponent.controls(creature(2, 2))
            attack(demon)
            block(bear to demon)
            resolve()
            opponent.life shouldBe 18
        }
    }

    keyword(Keyword.PROVOKE) {
        rule("702.39a", "untaps a creature the defender controls, which must block this creature") {
            val beast = you.controls(creature(2, 2, Keyword.PROVOKE) {
                triggeredAbility {
                    val chosen = target(TargetFilter.CreatureOpponentControls)
                    trigger = Triggers.self.attacks()
                    optional = true
                    effect = Effects.Provoke(chosen)
                }
            })
            val bear = opponent.controls(creature(2, 2), tapped = true)
            attack(beast)
            chooseTargets(bear)
            resolve()
            yes()
            bear.isTapped shouldBe false
            illegal { block() }
            block(bear to beast)
        }
        fun Section.excused(words: String, by: Game.(Obj) -> Unit) = rule("509.1c", words) {
            val beast = you.controls(creature(2, 2) { activatedAbility { cost = Costs.Free; val it = target(TargetFilter.Creature); effect = Effects.Provoke(it) } })
            val bear = opponent.controls(creature(2, 2))
            attack(beast)
            you.activates(beast, bear)
            resolve()
            by(bear)
            block()
        }
        excused("unless it was tapped since") { bear -> you.does(bear) { Effects.Tap(it) } }
        excused("unless you control it by now") { bear -> you.does(bear) { Effects.GainControl(it) } }
    }

    keyword(Keyword.ANNIHILATOR) {
        rule("702.86a", "the defending player sacrifices N permanents") {
            val titan = you.controls(creature(8, 8) {
                keywordAbility(KeywordAbility.annihilator(2))
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    effect = Effects.Sacrifice(
                        Filter.Permanent, 2,
                        com.wingedsheep.sdk.scripting.targets.EffectTarget.PlayerRef(
                            com.wingedsheep.sdk.scripting.references.Player.DefendingPlayer
                        ),
                    )
                }
            })
            val lands = List(3) { opponent.controls(land()) }
            attack(titan)
            resolve()
            choose(lands[0], lands[1])
            opponent.battlefield shouldBe listOf(lands[2])
        }
    }

    keyword(Keyword.MYRIAD) {
        rule("702.116a", "attacks each other opponent with a token copy that is exiled at end of combat", players = 3) {
            val warrior = you.controls(creature(2, 2, Keyword.MYRIAD))
            attack(warrior, defender = opponent)
            resolve()
            yes()
            you.tokens.size shouldBe 1
            combatDamage()
            opponent.life shouldBe 18
            thirdPlayer.life shouldBe 18
            you.tokens shouldBe emptyList()
        }
        rule("702.116b", "each instance triggers separately", players = 3) {
            val warrior = you.controls(creature(2, 2) { repeat(2) { keywordAbility(KeywordAbility.Simple(Keyword.MYRIAD)) } })
            attack(warrior, defender = opponent)
            stackSize shouldBe 2
        }
    }

    keyword(Keyword.MENTOR) {
        rule("702.134a", "puts a +1/+1 counter on an attacking creature with lesser power") {
            val mentor = you.controls(creature(3, 3) { mentor() })
            val pupil = you.controls(creature(1, 1))
            attack(mentor, pupil)
            chooseTargets(pupil)
            resolve()
            pupil.counters() shouldBe 1
        }
    }

    keyword(Keyword.TRAINING) {
        rule("702.149a", "gets a +1/+1 counter when it attacks with a creature with greater power") {
            val trainee = you.controls(creature(1, 1) { training() })
            attack(trainee, you.controls(creature(3, 3)))
            resolve()
            trainee.counters() shouldBe 1
        }
    }

    keyword(Keyword.MOBILIZE) {
        rule("702.181a", "creates attacking Warriors that are sacrificed at the next end step") {
            val leader = you.controls(creature(1, 1) { mobilize(2) })
            attack(leader)
            resolve()
            you.tokens.size shouldBe 2
            combatDamage()
            opponent.life shouldBe 17
            advanceTo(Step.END)
            resolve()
            you.tokens shouldBe emptyList()
        }
        rule("702.181a", "for a number counted as it attacks") {
            val leader = you.controls(creature(1, 1) { mobilize(DynamicAmounts.battlefield(Player.You, Filter.Artifact).count(), "a number of") })
            repeat(3) { you.controls(artifact()) }
            attack(leader)
            resolve()
            you.tokens.size shouldBe 3
        }
    }

    keyword(Keyword.FIREBENDING) {
        rule("702.189a", "adds N red mana that lasts until end of combat") {
            val bender = you.controls(creature(1, 1) { firebending(2) })
            attack(bender)
            resolve()
            advanceTo(Step.DECLARE_BLOCKERS)
            you.floatingMana shouldBe 2
            combatDamage()
            you.floatingMana shouldBe 0
        }
    }

    keyword(Keyword.INGEST) {
        rule("702.115a", "combat damage to a player exiles the top card of their library") {
            val drone = you.controls(creature(1, 1, Keyword.INGEST))
            val top = opponent.hasOnTopOfLibrary(creature(1, 1))
            attack(drone)
            combatDamage()
            top.zone shouldBe Zone.EXILE
        }
    }

    keyword(Keyword.RENOWN) {
        rule("702.112a", "the first combat damage to a player adds N counters, later damage doesn't") {
            val knight = you.controls(creature(2, 2) { keywordAbility(KeywordAbility.renown(1)) })
            attack(knight)
            combatDamage()
            knight.counters() shouldBe 1
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            attack(knight)
            combatDamage()
            knight.counters() shouldBe 1
        }
    }

    keyword(Keyword.DECAYED) {
        rule("702.147a", "can't block, and is sacrificed at end of combat when it attacks") {
            val zombie = you.controls(creature(2, 2) { decayed() })
            val theirs = opponent.controls(creature(2, 2) { decayed() })
            attack(zombie)
            illegal { block(theirs to zombie) }
            combatDamage()
            opponent.life shouldBe 18
            zombie.inGraveyard shouldBe true
        }
        rule("122.1b", "a decayed counter gives it") {
            val zombie = you.controls(creature(2, 2)).withCounters(CounterType.DECAYED, 1)
            (zombie has Keyword.DECAYED) shouldBe true
            attack(zombie)
            combatDamage()
            zombie.inGraveyard shouldBe true
        }
    }

    keyword("Enlist") {
        rule("702.154a", "taps a nonattacking creature to add its power") {
            val knight = you.controls(creature(2, 2) { staticAbility { ability = Enlist } })
            val helper = you.controls(creature(3, 3))
            attack(knight)
            choose(helper)
            resolve()
            helper.isTapped shouldBe true
            knight.power shouldBe 5
        }
    }

    keyword(Keyword.BANDING) {
        rule("702.22h", "blocking one member of the band blocks them all") {
            val bander = you.controls(creature(1, 1, Keyword.BANDING))
            val flyer = you.controls(creature(3, 3, Keyword.FLYING))
            val bear = opponent.controls(creature(2, 2))
            attackEach(bander to opponent, flyer to opponent, bands = listOf(setOf(bander, flyer)))
            block(bear to bander)
            combatDamage()
            opponent.life shouldBe 20
            bear.inGraveyard shouldBe true
        }
        rule("702.22c", "it takes two") {
            val bander = you.controls(creature(1, 1, Keyword.BANDING))
            illegal { attackEach(bander to opponent, bands = listOf(setOf(bander))) }
        }
        rule("702.22c", "at most one creature without banding may join") {
            val bander = you.controls(creature(1, 1, Keyword.BANDING))
            val two = List(2) { you.controls(creature(2, 2)) }
            illegal {
                attackEach(
                    bander to opponent, two[0] to opponent, two[1] to opponent,
                    bands = listOf(setOf(bander, two[0], two[1])),
                )
            }
        }
        rule("702.22b", "\"bands with other legendary creatures\" needs another of them") {
            fun legend() = you.controls(creature(1, 1, type = "Legendary Creature — Bear") { keywordAbility(KeywordAbility.bandsWithOther(Supertype.LEGENDARY)) })
            val (one, two) = legend() to legend()
            val bear = you.controls(creature(2, 2))
            illegal { attackEach(one to opponent, bear to opponent, bands = listOf(setOf(one, bear))) }
            attackEach(one to opponent, two to opponent, bands = listOf(setOf(one, two)))
        }
        rule("702.22k", "the band's controller assigns the damage of creatures blocking it") {
            val bander = you.controls(creature(1, 1, Keyword.BANDING))
            val dragon = you.controls(creature(3, 3))
            val giant = opponent.controls(creature(3, 5))
            attackEach(bander to opponent, dragon to opponent, bands = listOf(setOf(bander, dragon)))
            block(giant to dragon)
            assign((giant to bander) to 3)
            combatDamage()
            bander.inGraveyard shouldBe true
            dragon.onBattlefield shouldBe true
        }
    }
})
