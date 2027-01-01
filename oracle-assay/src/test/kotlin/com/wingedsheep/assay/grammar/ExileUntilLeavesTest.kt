package com.wingedsheep.assay.grammar

import com.wingedsheep.assay.syntax.ParseOutcome
import com.wingedsheep.assay.syntax.parseLine
import com.wingedsheep.assay.syntax.printLine
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers as SdkTriggers
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.MoveUntilSourceLeavesEffect
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * The exile-until-leaves band: "exile target creature until ~ leaves the battlefield", one printed
 * sentence that is one ability, whose return is part of the effect (CR 610.3).
 */
class ExileUntilLeavesTest : StringSpec({

    fun fragment(line: String): CardFragment =
        Grammar.abilityLine.parseLine(line).shouldBeInstanceOf<ParseOutcome.Accepted<CardFragment>>().value

    fun roundTrips(line: String) {
        Grammar.abilityLine.printLine(fragment(line)) shouldBe line
    }

    "an enters trigger reads as one ability" {
        val ability = fragment(
            "When ~ enters, exile target tapped creature an opponent controls until ~ leaves the battlefield."
        ).script.triggeredAbilities.single()

        ability.effect.shouldBeInstanceOf<MoveUntilSourceLeavesEffect>().destination shouldBe Zone.EXILE
    }

    "the singular quantifiers and a trailing sentence round-trip" {
        roundTrips("When ~ enters, exile target creature until ~ leaves the battlefield.")
        roundTrips(
            "When ~ enters, exile up to one target nonland permanent an opponent controls until ~ leaves " +
                "the battlefield. You gain 2 life."
        )
        roundTrips("When ~ enters, exile up to one other target creature you control until ~ leaves the battlefield.")
    }

    "an activated ability needs no leaves trigger either" {
        val script = fragment(
            "{2}{W}, {T}: Exile target creature until ~ leaves the battlefield."
        ).script

        script.activatedAbilities.single().effect.shouldBeInstanceOf<MoveUntilSourceLeavesEffect>()
        script.triggeredAbilities.shouldBeEmpty()
        roundTrips("{2}{W}, {T}: Exile target creature until ~ leaves the battlefield.")
    }

    // Fail-closed: a linked exile with a return trigger is Journey to Nowhere's two printed
    // abilities, whose return is lost with the trigger, so it must not print as the "until" line.
    "a linked exile with a return trigger does not print" {
        val parsed = fragment("When ~ enters, exile target creature until ~ leaves the battlefield.")
        val enters = parsed.script.triggeredAbilities.single()
        val exile = enters.effect.shouldBeInstanceOf<MoveUntilSourceLeavesEffect>()
        val leaves = SdkTriggers.self.leaves()
        val twoAbilities = parsed.copy(
            script = CardScript(
                triggeredAbilities = listOf(
                    enters.copy(effect = Effects.ExileLinkedToSource(exile.target)),
                    TriggeredAbility(
                        id = AbilityId("return"),
                        trigger = leaves.event,
                        binding = leaves.binding,
                        effect = Effects.ReturnLinkedExileUnderOwnersControl(),
                    ),
                )
            )
        )
        Grammar.abilityLine.printLine(twoAbilities).shouldBeNull()
    }
})
