package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/** Read individual abilities so an unrelated payoff elsewhere on the card cannot satisfy a check. */
class CommanderAbilityIntentTest : ScenarioTestBase() {
    private fun ability(name: String, index: Int = 0): Set<IntentTag> {
        val card = cardRegistry.requireCard(name)
        val slot = EffectWalker.slots(card.script)[index]
        return CardIntentAnalyzer.analyzeEffect(slot.effect, slot.targets, source = card).tags
    }

    init {
        test("plane changes, chaos and schemes have distinct payoffs") {
            ability("Spatial Merging") shouldContain IntentTag.PLANESWALK
            ability("Chaotic Aether") shouldContain IntentTag.PLANAR_RULE
            ability("The Fertile Lands of Saulvinia") shouldContain IntentTag.CHAOS
            ability("Plots That Span Centuries") shouldContain IntentTag.SCHEME_MOTION
            ability("Deadbeat Attendant") shouldContain IntentTag.OPEN_ATTRACTION
            ability("My Laughter Echoes") shouldContain IntentTag.ABANDON_SCHEME
            ability("The Cheetah Planet", 1) shouldContain IntentTag.COMBAT_ENHANCEMENT
        }

        test("claiming the crown differs from a draw or giving an opponent the crown") {
            val admiral = ability("Azure Fleet Admiral")
            admiral shouldContain IntentTag.BECOME_MONARCH
            admiral shouldNotContain IntentTag.DRAW
            ability("White Plume Adventurer") shouldContain IntentTag.TAKE_INITIATIVE
            val garland = ability("Garland, Royal Kidnapper")
            garland shouldContain IntentTag.GRANT_DESIGNATION
            garland shouldNotContain IntentTag.BECOME_MONARCH
        }

        test("suspending our spells and accelerating our countdown lead to a free cast") {
            for (name in listOf(
                "The Tenth Doctor", "Kang Prime", "Sibylline Soothsayer", "The Eleventh Doctor",
                "The Parting of the Ways", "Sinister Concierge",
            )) withClue(name) { ability(name) shouldContain IntentTag.FREE_SPELL }
            ability("Amy Pond", 1) shouldContain IntentTag.FREE_SPELL
            val graveyard = ability("Doom's Time Platform")
            graveyard shouldContain IntentTag.FREE_SPELL
            graveyard shouldContain IntentTag.RECURSION
            graveyard shouldNotContain IntentTag.GRAVEYARD_HATE
            ability("Delay") shouldNotContain IntentTag.FREE_SPELL
        }

        test("a counter that increases the source's printed stat bonus grows the creature") {
            val rose = ability("Rose Tyler")
            rose shouldContain IntentTag.PUMP
            rose shouldNotContain IntentTag.FREE_SPELL
        }

        test("an activated ability grant reads the activation available from our graveyard") {
            ability("Ghost Ark") shouldContain IntentTag.RECURSION
            ability("Araumi of the Dead Tide") shouldContain IntentTag.TOKEN_MAKER
            ability("Grell Philosopher") shouldContain IntentTag.BORROWED_ABILITIES
        }

        test("phasing protects chosen friendly permanents or clears a board locked out of phasing in") {
            val walkers = ability("Vronos, Masked Inquisitor")
            walkers shouldContain IntentTag.PROTECTION
            walkers shouldNotContain IntentTag.SWEEPER
            val locked = ability("Disciple of Caelus Nin")
            locked shouldContain IntentTag.NEUTRALIZE
            locked shouldContain IntentTag.SWEEPER
            locked shouldNotContain IntentTag.PROTECTION
        }

        test("aura tokens read their host effect or death payoff") {
            ability("Ellivere of the Wild Court") shouldContain IntentTag.PUMP
            ability("The Rani") shouldContain IntentTag.FORCED_ATTACK
            ability("Scriv, the Obligator") shouldContain IntentTag.DAMAGE_TO_PLAYERS
            ability("Selenia, the Cursed Heart") shouldContain IntentTag.DAMAGE_AMPLIFIER
            ability("Smoke Spirits' Aid") shouldContain IntentTag.TOKEN_MAKER
        }

        test("chosen players must attack each other and vehicle animation supplies combat bodies") {
            ability("The Brothers' War", 1) shouldContain IntentTag.FORCED_ATTACK
            ability("The Thanos-Copter") shouldContain IntentTag.COMBAT_ENHANCEMENT
            ability("Lux Artillery") shouldContain IntentTag.PUMP
        }

        test("clash reveals the top cards and lets us choose whether to keep ours") {
            val clash = ability("Marvo, Deep Operative")
            clash shouldContain IntentTag.HIDDEN_INFO
            clash shouldContain IntentTag.CARD_SELECTION
            clash shouldNotContain IntentTag.DRAW
        }
    }
}
