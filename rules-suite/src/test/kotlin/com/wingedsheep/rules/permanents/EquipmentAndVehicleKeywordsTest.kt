package com.wingedsheep.rules.permanents

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.view.ClientEvent
import com.wingedsheep.engine.view.ClientEventTransformer
import com.wingedsheep.engine.view.ClientStateTransformer
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*

/** Keywords of the permanents that need creatures to do anything: Equipment, Vehicles, Mounts. */
class EquipmentAndVehicleKeywordsTest : RulesTest({

    /** An Equipment that arrives with its own creature. */
    fun RulesTest.Section.bringsItsOwnBearer(cr: String, stats: Pair<Int, Int>, type: String, ability: CardBuilder.() -> Unit) =
        rule(cr, "creates a ${stats.first}/${stats.second} $type and equips it") {
            you.resolves(equipment { ability(); staticAbility { this.ability = ModifyStats(1, 1, Filters.EquippedCreature) } })
            val bearer = you.tokens.single()
            bearer.stats shouldBe (stats.first + 1 to stats.second + 1)
            bearer.subtypes shouldContain type
        }

    keyword("Living weapon") { bringsItsOwnBearer("702.92a", 0 to 0, "Germ") { livingWeapon() } }
    keyword(Keyword.FOR_MIRRODIN) { bringsItsOwnBearer("702.163a", 2 to 2, "Rebel") { forMirrodin() } }
    keyword(Keyword.JOB_SELECT) { bringsItsOwnBearer("702.182a", 1 to 1, "Hero") { jobSelect() } }

    rule("301.5c", "an Equipment creature without reconfigure never attaches, even briefly") {
        val bear = you.controls(creature(2, 2))
        val blade = you.controls(creature(1, 3, type = "Artifact Creature — Equipment") {
            equipAbility("{0}")
            triggeredAbility {
                trigger = Triggers.self.becomesAttached()
                effect = Effects.GainLife(1)
            }
        })
        you.activates(blade, bear)
        resolve()
        you.life shouldBe 20
    }

    keyword(Keyword.RECONFIGURE) {
        rule("702.151b", "stops being a creature while attached") {
            val bear = you.controls(creature(2, 2))
            val gauntlet = you.controls(creature(2, 2, type = "Artifact Creature — Equipment Leech") {
                staticAbility { ability = ModifyStats(2, 2, Filters.EquippedCreature) }
                reconfigure("{1}")
            })
            you.activates(gauntlet, bear, index = 0, paying = "{1}")
            resolve()
            bear.stats shouldBe (4 to 4)
            gauntlet.isCreature shouldBe false
            you.activates(gauntlet, index = 1, paying = "{1}")
            resolve()
            bear.stats shouldBe (2 to 2)
            gauntlet.isCreature shouldBe true
        }
    }

    keyword(Keyword.CREW) {
        rule("702.122a", "a temporary Vehicle keeps its supertype and crew does not restore its old subtypes") {
            val pilot = you.controls(creature(2, 2))
            val vehicle = you.controls(creature(1, 1, Keyword.FLYING, cost = "{2}{W}", type = "Legendary Creature — Bird"))
            you.does(vehicle) {
                val value = DynamicAmounts.manaValueOf(it as EffectTarget.SingleEntity)
                Effects.BecomeArtifact(
                    it, subtypes = setOf("Vehicle"), colors = null,
                    loseAllAbilities = false, duration = Duration.EndOfTurn
                ) then Effects.SetBasePowerAndToughness(value, value, it) then Effects.GrantCrew(2, it)
            }
            vehicle.isCreature shouldBe false
            vehicle.types shouldContain "LEGENDARY"
            vehicle.has(Keyword.FLYING) shouldBe true
            you.takes { CrewVehicle(it, vehicle.id, listOf(pilot.id)) }
            resolve()
            vehicle.isCreature shouldBe true
            vehicle.subtypes shouldBe setOf("Vehicle")
            vehicle.stats shouldBe (3 to 3)
            advanceToNextTurn()
            vehicle.stats shouldBe (1 to 1)
            vehicle.subtypes shouldBe setOf("Bird")
        }
        rule("702.122a", "a temporary crew grant lets a smaller pilot crew the Vehicle this turn") {
            val vehicle = you.controls(creature(4, 4, type = "Artifact — Vehicle") { keywordAbility(KeywordAbility.crew(3)) })
            val pilot = you.controls(creature(1, 1))
            fun crew() = you.takes { CrewVehicle(it, vehicle.id, listOf(pilot.id)) }
            illegal { crew() }
            you.does(vehicle) { Effects.GrantCrew(1, it) }
            crew()
            resolve()
            vehicle.isCreature shouldBe true
            pilot.isTapped shouldBe true
            advanceToNextTurn()
            vehicle.isCreature shouldBe false
        }
        rule("702.122a", "becomes a creature when creatures of enough power are tapped, even new ones") {
            val vehicle = you.controls(creature(4, 4, type = "Artifact — Vehicle") { keywordAbility(KeywordAbility.crew(3)) })
            val pilot = you.controls(creature(2, 2), summoningSick = true)
            val helper = you.controls(creature(1, 1))
            vehicle.isCreature shouldBe false
            illegal { you.takes { CrewVehicle(it, vehicle.id, listOf(pilot.id)) } }
            you.takes { CrewVehicle(it, vehicle.id, listOf(pilot.id, helper.id)) }
            resolve()
            vehicle.isCreature shouldBe true
            pilot.isTapped shouldBe true
            advanceToNextTurn()
            vehicle.isCreature shouldBe false
        }
        rule("602.2", "only by its controller, as a Mount is saddled") {
            val vehicle = opponent.controls(creature(4, 4, type = "Artifact — Vehicle") { keywordAbility(KeywordAbility.crew(1)) })
            val mount = opponent.controls(creature(2, 2, type = "Creature — Mount") { keywordAbility(KeywordAbility.saddle(1)) })
            val pilot = you.controls(creature(2, 2))
            illegal { you.takes { CrewVehicle(it, vehicle.id, listOf(pilot.id)) } }
            illegal { you.takes { SaddleMount(it, mount.id, listOf(pilot.id)) } }
        }
        fact("everybody is told who crewed, saddled or stationed what, and for how much") {
            val car = you.controls(creature(4, 4, name = "Car", type = "Artifact — Vehicle") { keywordAbility(KeywordAbility.crew(3)) })
            val mount = you.controls(creature(2, 2, name = "Mount", type = "Creature — Mount") { keywordAbility(KeywordAbility.saddle(1)) })
            val ship = you.controls(card("Ship") { manaCost = "{0}"; typeLine = "Artifact"; station() })
            val (driver1, rider, captain) = List(3) { you.controls(creature(3, 3, name = "Hand")) }
            you.takes { CrewVehicle(it, car.id, listOf(driver1.id)) }
            resolve()
            you.takes { SaddleMount(it, mount.id, listOf(rider.id)) }
            resolve()
            you.activates(ship, with = { copy(costPayment = costs(tapping = listOf(captain))) })
            resolve()
            val told = ClientEventTransformer.transform(driver.events, opponent.id, state)
            // The harness tries each action in other ways too, and their events are among these.
            val hands = setOf(driver1.id, rider.id, captain.id)
            told.filterIsInstance<ClientEvent.CreatureLentPower>().filter { it.creatureId in hands }
                .map { Triple(it.creatureId, it.description, it.power) }.distinct() shouldBe listOf(
                Triple(driver1.id, "Hand crews Car", 3),
                Triple(rider.id, "Hand saddles Mount", 3),
                Triple(captain.id, "Hand stations Ship", 3),
            )
            told.filterIsInstance<ClientEvent.PermanentCrewed>().map { it.permanentId }.distinct() shouldBe listOf(car.id)
        }
        fact("everybody sees what it takes to crew a Vehicle, whether it is crewed, and a permanent's station levels") {
            val car = you.controls(creature(4, 4, type = "Artifact — Vehicle") { keywordAbility(KeywordAbility.crew(3)) })
            val ship = you.controls(artifact { oracleText = "Station\n2+ | Flying\n12+ | Lifelink"; station() })
            val pilot = you.controls(creature(3, 3))
            fun seen(card: Obj) = ClientStateTransformer(driver.cardRegistry, predicateEvaluator = PredicateEvaluator(cardRegistry = null))
                .transform(state, opponent.id).cards.getValue(card.id)
            seen(car).let { it.crewRequirement to it.isCrewed } shouldBe (3 to false)
            seen(pilot).let { it.crewRequirement to it.stationLevels } shouldBe (null to emptyList())
            seen(ship).stationLevels shouldBe listOf(2, 12)
            you.takes { CrewVehicle(it, car.id, listOf(pilot.id)) }
            seen(car).isCrewed shouldBe false
            resolve()
            seen(car).let { it.isCrewed to it.activeEffects } shouldBe (true to emptyList())
            advanceToNextTurn()
            seen(car).let { it.crewRequirement to it.isCrewed } shouldBe (3 to false)
        }
    }

    keyword(Keyword.SADDLE) {
        rule("702.171a", "is saddled for the turn, by other creatures, at sorcery speed") {
            val mount = you.controls(creature(2, 2, type = "Creature — Mount") {
                keywordAbility(KeywordAbility.saddle(1))
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    triggerRestriction = Conditions.SourceIsSaddled
                    effect = gainLife()
                }
            })
            val rider = you.controls(creature(1, 1))
            illegal { you.takes { SaddleMount(it, mount.id, listOf(mount.id)) } }
            you.takes { SaddleMount(it, mount.id, listOf(rider.id)) }
            resolve()
            attack(mount)
            resolve()
            you.life shouldBe 21
        }
    }

    keyword(Keyword.CRAFT) {
        rule("702.167a", "exiles itself and its materials, and returns transformed") {
            val landmark = you.controls(
                CardDefinition.doubleFacedPermanent(
                    frontFace = artifact { craft(GameObjectFilter.Artifact, "{2}", count = 1) },
                    backFace = creature(4, 4, cost = "", type = "Artifact Creature — Golem"),
                )
            )
            val material = you.hasInGraveyard(artifact())
            you.activates(landmark, paying = "{2}") { copy(costPayment = costs(exiling = listOf(material))) }
            resolve()
            you.creatures.single().stats shouldBe (4 to 4)
            material.zone shouldBe Zone.EXILE
        }
        rule("702.167a", "takes exactly as many materials as it says") {
            val landmark = you.controls(CardDefinition.doubleFacedPermanent(
                frontFace = artifact { craft(GameObjectFilter.Artifact, "{2}", count = 2) },
                backFace = creature(4, 4, cost = "", type = "Artifact Creature — Golem"),
            ))
            val materials = List(3) { you.hasInGraveyard(artifact()) }
            for (count in listOf(1, 3)) illegal {
                you.activates(landmark, paying = "{2}") { copy(costPayment = costs(exiling = materials.take(count))) }
            }
        }
    }

    keyword(Keyword.COMPLEATED) {
        rule("702.150a", "enters with two fewer loyalty for each symbol paid with life") {
            val tamiyo = planeswalkerOf("{1}{G/P}")
            val withMana = you.casts(tamiyo, paying = "{1}{G}")
            resolve()
            withMana.counters(CounterType.LOYALTY) shouldBe 5
            val withLife = opponent.also { advanceTo(Step.PRECOMBAT_MAIN, it) }.casts(tamiyo, paying = "{1}") {
                copy(paymentStrategy = PaymentStrategy.Explicit(emptyList(), phyrexianLifePayments = listOf(Color.GREEN)))
            }
            resolve()
            withLife.counters(CounterType.LOYALTY) shouldBe 3
            opponent.life shouldBe 18
        }
    }
})

private fun planeswalkerOf(cost: String) = permanent("Legendary Planeswalker — Tamiyo", cost) {
    startingLoyalty = 5
    keywords(Keyword.COMPLEATED)
}
