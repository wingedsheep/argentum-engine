package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

/**
 * "Move target Aura attached to a creature onto another creature" (Autumn-Tail, Kitsune Sage),
 * "attach target Aura to another permanent" (Enchantment Alteration) and "attach all Auras
 * enchanting target permanent to another permanent with the same controller" (Glamer Spinners):
 * an `AttachToChosenHostEffect` re-hosts attachments onto a permanent picked at resolution. The
 * moved Aura may be a gift or a curse on either side's permanent, so the targeted slot — the Aura
 * itself, or the permanent the gathered Auras hang off — reads [TargetPolarity.FLEXIBLE], and the
 * re-host needs no intent tag of its own: the simulation prices the Aura on its new host.
 */
class AuraRehostPolarityAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.requireCard(name)

    init {
        test("Glamer Spinners' gathered-Auras slot is open to either side, and the card reads fully") {
            val spinners = card("Glamer Spinners")
            val trigger = spinners.script.triggeredAbilities.single()
            TargetPolarityAnalyzer.forRequirements(trigger.effect, trigger.allTargetRequirements, source = spinners) shouldBe
                listOf(TargetPolarity.FLEXIBLE)
            AiReadingAudit.read(spinners).readFully shouldBe true
        }

        test("a single targeted Aura moved to a chosen host is open to either side") {
            for (name in listOf("Autumn-Tail, Kitsune Sage", "Enchantment Alteration")) {
                val definition = card(name)
                val (effect, requirements) = definition.script.activatedAbilities.firstOrNull()
                    ?.let { it.effect to it.targetRequirements }
                    ?: (definition.script.spellEffect!! to definition.script.targetRequirements)
                TargetPolarityAnalyzer.forRequirements(effect, requirements, source = definition) shouldBe
                    listOf(TargetPolarity.FLEXIBLE)
                AiReadingAudit.read(definition).readFully shouldBe true
            }
        }

        test("a re-host limited to the current host's controller reads the same: finding that player is plumbing") {
            val guildmage = card("Simic Guildmage")
            val ability = guildmage.script.activatedAbilities[1]
            TargetPolarityAnalyzer.forAbility(guildmage, ability) shouldBe listOf(TargetPolarity.FLEXIBLE)
            AiReadingAudit.read(guildmage).readFully shouldBe true
        }
    }
}
