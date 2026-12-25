package com.wingedsheep.rules.casting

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

private typealias Aim = com.wingedsheep.rules.support.Target

/** What each kind of "target ..." accepts, and what it doesn't. */
class TargetKindsTest : RulesTest({

    /** A creature, a planeswalker and an artifact the opponent controls, and an opponent's spell on the stack. */
    class Things(game: Game) {
        val you = game.you
        val opponent = game.opponent
        val creature = opponent.controls(creature(1, 9))
        val planeswalker = opponent.controls(planeswalker(3) {})
        val artifact = opponent.controls(artifact())
        val spell = opponent.casts(instant { effect = gainLife() })
        val ability = game.run {
            opponent.activates(opponent.controls(land { activatedAbility { cost = Costs.Free; effect = gainLife() } }))
            obj(state.stack.last())
        }
        val all = listOf<Aim>(you, opponent, creature, planeswalker, artifact, spell, ability)
    }

    fun Section.accepts(words: String, requirement: TargetRequirement, accepted: Things.() -> List<Aim>) = rule("115.1", words) {
        val things = Things(this)
        val aimed = instant { target(requirement); effect = gainLife() }
        val legal = things.all.filter { runCatching { you.casts(aimed, it) }.isSuccess }
        legal shouldBe things.accepted()
    }

    section("Target") {
        accepts("creature or planeswalker", TargetCreatureOrPlaneswalker()) { listOf(creature, planeswalker) }
        accepts("creature or player", TargetCreatureOrPlayer()) { listOf(you, opponent, creature) }
        accepts("player or planeswalker", TargetPlayerOrPlaneswalker()) { listOf(you, opponent, planeswalker) }
        accepts("opponent or planeswalker", TargetOpponentOrPlaneswalker()) { listOf(opponent, planeswalker) }
        accepts("permanent or player", TargetPermanentOrPlayer()) { listOf(you, opponent, creature, planeswalker, artifact) }
        accepts("artifact or opponent", TargetPermanentOrPlayer(permanentFilter = TargetFilter.Artifact, opponentsOnly = true)) { listOf(opponent, artifact) }
        accepts("spell or permanent", TargetSpellOrPermanent()) { listOf(creature, planeswalker, artifact, spell) }
        accepts("creature or spell", TargetObject(filter = TargetFilter.Creature.or(TargetFilter.SpellOnStack))) { listOf(creature, spell) }
        fact("another creature, or another card in a graveyard: never the source itself") {
            val medic = creature(1, 1) {
                for (from in listOf(Zone.BATTLEFIELD, Zone.GRAVEYARD)) activatedAbility {
                    cost = Costs.Free
                    activateFromZone = from
                    val it = target(TargetFilter(Filter.Creature, zone = from).other())
                    effect = Effects.Exile(it)
                }
            }
            val (one, other) = List(2) { you.controls(medic) }
            illegal { you.activates(one, one) }
            you.activates(one, other)
            val (buried, neighbor) = List(2) { you.hasInGraveyard(medic) }
            illegal { you.activates(buried, buried, index = 1) }
            you.activates(buried, neighbor, index = 1)
            resolve()
            listOf(other, neighbor).map { it.zone } shouldBe List(2) { Zone.EXILE }
        }
        rule("115.3", "another target can't be the first one again") {
            val (one, other) = List(2) { opponent.controls(creature(1, 9)) }
            val trail = instant {
                val first = target(Targets.Any)
                val second = target(TargetOther(Targets.Any))
                effect = Effects.DealDamage(2, first) then Effects.DealDamage(1, second)
            }
            illegal { you.casts(trail, one, one) }
            you.resolves(trail, one, other)
            (one.damage to other.damage) shouldBe (2 to 1)
        }
        rule("115.6", "an opponent, or a permanent or player, only if you want one") {
            for (kind in listOf<(Boolean) -> TargetRequirement>({ TargetOpponent(optional = it) }, { TargetPermanentOrPlayer(optional = it) })) {
                fun aimed(optional: Boolean) = instant { target(kind(optional)); effect = gainLife() }
                val before = you.life
                illegal { you.casts(aimed(optional = false)) }
                you.resolves(aimed(optional = true))
                you.resolves(aimed(optional = true), opponent)
                you.life - before shouldBe 2
            }
        }
        rule("115.1", "on the battlefield or in a graveyard, or one of each") {
            val exiling = instant {
                target(TargetObject(count = 2, filter = TargetFilter.Creature.or(TargetFilter.CreatureInGraveyard)))
                effect = Effects.ForEachTarget(Effects.Exile(EffectTarget.ContextTarget(0)))
            }
            val (bear, corpse) = opponent.controls(creature(2, 2)) to opponent.hasInGraveyard(creature(2, 2))
            val (rock, scroll) = opponent.controls(artifact()) to opponent.hasInGraveyard(artifact())
            for (wrong in listOf(rock, scroll)) illegal { you.casts(exiling, bear, wrong) }
            you.resolves(exiling, bear, corpse)
            listOf(bear, corpse).map { it.zone } shouldBe listOf(Zone.EXILE, Zone.EXILE)
        }
    }
})
