package com.wingedsheep.rules.effects

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.view.ClientEventTransformer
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
import com.wingedsheep.sdk.scripting.predicates.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** Conjuring: a real card that wasn't in anybody's deck. */
class ConjureTest : RulesTest({
    section("Conjuring") {
        fact("makes a card, which stays one wherever it goes") {
            register(creature(2, 2, name = "Conjured Bear"))
            you.does(Effects.Conjure("Conjured Bear"))
            val bear = you.hand.single()
            you.resolves(bear)
            (bear.onBattlefield to bear.isToken) shouldBe (true to false)
            opponent.resolves(destroySpell, bear)
            bear.inGraveyard shouldBe true
        }
        fact("into a hand is named only to the player who holds it") {
            register(creature(2, 2, name = "Conjured Secret"))
            you.does(Effects.Conjure("Conjured Secret"))
            val conjured = driver.events.filterIsInstance<ZoneChangeEvent>().filter { it.fromZone == null && it.toZone == Zone.HAND }
            fun log(viewer: Seat) = ClientEventTransformer.transform(conjured, viewer.id, state).single().description
            log(you) shouldContain "Conjured Secret"
            log(opponent) shouldNotContain "Conjured Secret"
        }
        fact("may put it onto the battlefield, where it enters like any other") {
            register(creature(2, 2, name = "Conjured Pilgrim") { triggeredAbility { trigger = Triggers.self.enters(); effect = gainLife() } })
            you.does(Effects.Conjure("Conjured Pilgrim", Zone.BATTLEFIELD, count = 2))
            you.creatures.map { it.isToken } shouldBe listOf(false, false)
            you.life shouldBe 22
            illegal { attack(you.creatures.first()) }
        }
    }
})
