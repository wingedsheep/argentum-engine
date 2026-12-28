package com.wingedsheep.rules.designations

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import io.kotest.matchers.*
import io.kotest.matchers.collections.*

/** Keywords that give a player, or the whole game, a designation. */
class DesignationKeywordsTest : RulesTest({

    keyword(Keyword.SPACE_SCULPTOR) {
        rule("702.158c", "assigns non-sculptors first and keeps assignments on changes of controller") {
            val mine = you.controls(creature(1, 1))
            val theirs = opponent.controls(creature(2, 2))
            val source = you.resolves(enchantment { keywords(Keyword.SPACE_SCULPTOR) })
            pending<ChooseOptionDecision>().playerId shouldBe opponent.id
            chooseOption("Alpha")
            pending<ChooseOptionDecision>().playerId shouldBe you.id
            chooseOption("Beta")
            matching(GameObjectFilter.Creature.inSector(Sector.ALPHA)) shouldBe setOf(theirs)
            matching(GameObjectFilter.Creature.inSector(Sector.BETA)) shouldBe setOf(mine)
            you.does(theirs) { Effects.GainControl(it) }
            decision shouldBe null
            matching(GameObjectFilter.Creature.inSector(Sector.ALPHA)) shouldBe setOf(theirs)
            you.resolves(destroySpell, source)
            state.sectors.size shouldBe 0
        }

        rule("702.158b", "keeps sectors through an ability paid for with the last loyalty counter") {
            val creature = you.controls(creature(2, 2))
            val walker = you.resolves(planeswalker(1) {
                keywords(Keyword.SPACE_SCULPTOR)
                loyaltyAbility(-1) {
                    effect = Effects.ChooseAction(Sector.entries.map { sector ->
                        EffectChoice(sector.label, Effects.DestroyAll(GameObjectFilter.Creature.inSector(sector)))
                    })
                }
            })
            chooseOption("Gamma")
            you.activates(walker)
            walker.inGraveyard shouldBe true
            decision shouldBe null
            resolve()
            chooseOption("Gamma")
            creature.inGraveyard shouldBe true
            state.sectors.size shouldBe 0
        }

        rule("702.158e", "a same-sector blocking restriction also covers later arrivals") {
            val attacker = you.controls(creature(2, 2))
            val other = opponent.controls(creature(1, 1))
            you.resolves(enchantment { keywords(Keyword.SPACE_SCULPTOR) })
            chooseOption("Alpha")
            chooseOption("Beta")
            you.does(Effects.RestrictBlockingToSameSector())
            val same = opponent.resolves(creature(1, 1, Keyword.FLASH))
            chooseOption("Beta")
            attack(attacker)
            illegal { block(other to attacker) }
            block(same to attacker)
        }
    }

    keyword(Keyword.ASCEND) {
        rule("702.131b", "gives the city's blessing at ten permanents, for the rest of the game") {
            val winder = you.controls(creature(2, 3, Keyword.ASCEND) {
                staticAbility {
                    ability = ConditionalStaticAbility(ModifyStats(1, 1, GroupFilter.source()), Conditions.YouHaveCitysBlessing)
                }
            })
            val lands = List(8) { you.controls(land()) }
            you.resolves(artifact()).onBattlefield shouldBe true
            winder.stats shouldBe (3 to 4)
            opponent.resolves(destroySpell, lands[0])
            winder.stats shouldBe (3 to 4)
        }
    }

    keyword(Keyword.STORIED) {
        rule("702.195a", "gives an enduring story at three artifacts, Sagas or legends") {
            you.controls(creature(2, 2) {
                storied()
                staticAbility { ability = ConditionalStaticAbility(ModifyStats(3, 3, GroupFilter.source()), Conditions.YouHaveEnduringStory) }
            })
            you.controls(artifact())
            you.controls(creature(1, 1, type = "Legendary Creature — Dwarf"))
            you.creatures.first().stats shouldBe (2 to 2)
            val saga = you.resolves(permanent("Enchantment — Saga") {
                sagaChapter(1) { effect = gainLife() }
                sagaChapter(2) { effect = gainLife() }
            })
            you.creatures.first().stats shouldBe (5 to 5)
            opponent.resolves(destroySpell, saga)
            you.creatures.first().stats shouldBe (5 to 5)
        }
    }

    keyword(Keyword.START_YOUR_ENGINES) {
        rule("702.179d", "speeds up once on each of your turns when an opponent loses life") {
            you.controls(creature(1, 1) { startYourEngines(); staticAbility { ability = speedometer } })
            val car = you.creatures.single()
            you.resolves(spell(Effects.Composite(emptyList()))) // state-based actions set the speed to 1
            car.power shouldBe 2
            repeat(2) { you.resolves(damageSpell(1), opponent) }
            car.power shouldBe 3
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            you.resolves(damageSpell(1), opponent)
            car.power shouldBe 3
        }
        rule("702.179b", "a player with no speed gets none by having it reduced, and nobody drops below the floor") {
            val slower = Effects.ReduceSpeed()
            fun speed() = count(DynamicAmounts.speed())
            you.does(slower)
            speed() shouldBe 0
            you.controls(creature(1, 1) { startYourEngines() })
            you.does(Effects.Nothing)
            you.does(Effects.IncreaseSpeed(DynamicAmounts.fixed(1)))
            repeat(2) { you.does(slower) }
            speed() shouldBe 1
        }
    }

    keyword(Keyword.MAX_SPEED) {
        rule("702.178a", "has its ability only at speed 4") {
            val racer = you.controls(creature(3, 3) { startYourEngines(); maxSpeed { keywords(Keyword.LIFELINK) } })
            you.resolves(spell(Effects.IncreaseSpeed(DynamicAmounts.fixed(2))))
            (racer has Keyword.LIFELINK) shouldBe false
            you.resolves(spell(Effects.IncreaseSpeed()))
            (racer has Keyword.LIFELINK) shouldBe true
        }
    }

    fun werewolf() = CardDefinition.doubleFacedCreature(
        frontFace = creature(2, 2) { daybound() },
        backFace = creature(4, 4, cost = "") { nightbound() },
    )

    keyword(Keyword.DAYBOUND) {
        rule("702.145d", "makes it day, and night follows a turn without spells") {
            val wolf = you.resolves(werewolf())
            wolf.stats shouldBe (2 to 2)
            advanceToNextTurn() // you cast a spell this turn, so it stays day
            wolf.stats shouldBe (2 to 2)
            advanceToNextTurn() // the opponent did not
            wolf.stats shouldBe (4 to 4)
        }
        rule("702.145b", "enters transformed at night") {
            you.resolves(spell(Effects.BecomeNight))
            you.resolves(werewolf()).stats shouldBe (4 to 4)
        }
    }

    keyword(Keyword.NIGHTBOUND) {
        rule("732.2b", "turns back when the active player casts two spells in a turn") {
            val wolf = you.controls(werewolf())
            you.resolves(spell(Effects.BecomeNight))
            wolf.stats shouldBe (4 to 4)
            advanceToNextTurn()
            repeat(2) { opponent.resolves(spell(Effects.Composite(emptyList()))) }
            advanceToNextTurn()
            wolf.stats shouldBe (2 to 2)
        }
    }
}) {
    private companion object {
        /** "This creature gets +1/+0 for each point of your speed." */
        val speedometer = GrantDynamicStats(GroupFilter.source(), DynamicAmounts.speed(), DynamicAmounts.fixed(0))
    }
}
