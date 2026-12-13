package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

class ScriptDeclarationsTest : FunSpec({
    test("whole cards and faces build the same conditional spell and resolution destination") {
        fun ScriptDeclarations.declareSpell() = spell {
            condition = Conditions.IsYourTurn
            effect = Effects.DrawCards(1)
            selfExile()
        }
        val whole = card("Whole") {
            typeLine = "Sorcery"
            declareSpell()
        }
        val face = CardFaceBuilder("Half").apply {
            typeLine = "Sorcery"
            declareSpell()
        }.build()

        face.script shouldBe whole.script
        face.script.spellEffect shouldBe Effects.If(Conditions.IsYourTurn, Effects.DrawCards(1))
        face.script.selfExileOnResolve shouldBe true
    }

    test("cards and faces share printed fields and snapshot their own keywords") {
        fun ScriptDeclarations.printed() {
            typeLine = "Artifact"
            oracleText = "Flash"
            keywords(Keyword.FLASH)
        }

        val whole = card("Whole") { printed() }
        val builder = CardFaceBuilder("Half").apply { printed() }
        val face = builder.build()
        builder.keywords(Keyword.INDESTRUCTIBLE)

        face.typeLine shouldBe whole.typeLine
        face.oracleText shouldBe whole.oracleText
        face.manaCost shouldBe ManaCost.ZERO
        whole.manaCost shouldBe ManaCost.ZERO
        face.keywords shouldBe setOf(Keyword.FLASH)
        whole.keywords shouldBe face.keywords
        builder.build().keywords shouldBe setOf(Keyword.FLASH, Keyword.INDESTRUCTIBLE)
    }

    test("a face still rejects suspend counters") {
        shouldThrow<IllegalArgumentException> {
            CardFaceBuilder("Half").apply {
                typeLine = "Sorcery"
                spell { selfExile(timeCounters = 2) }
            }.build()
        }.message shouldContain "Half: selfExile(timeCounters)"
    }

    test("Class levels snapshot their own triggers in declaration order") {
        val definition = card("Example Class") {
            typeLine = "Enchantment — Class"
            triggeredAbility { effect = Effects.DrawCards(1) }
            classLevel(2, "{1}") {
                triggeredAbility { effect = Effects.DrawCards(2) }
                val first = build()
                triggeredAbility { effect = Effects.DrawCards(3) }
                first.triggeredAbilities.size shouldBe 1
            }
        }

        definition.script.triggeredAbilities.single().effect shouldBe Effects.DrawCards(1)
        definition.script.classLevels.single().triggeredAbilities.map { it.effect } shouldBe
            listOf(Effects.DrawCards(2), Effects.DrawCards(3))
    }
})
