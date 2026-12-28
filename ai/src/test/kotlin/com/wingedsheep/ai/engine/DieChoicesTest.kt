package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.DiceRollContinuation
import com.wingedsheep.engine.core.DiceStep
import com.wingedsheep.engine.core.DieChoice
import com.wingedsheep.engine.core.RollGroup
import com.wingedsheep.engine.core.RolledDie
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.components.battlefield.StoredDie
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.RollDiceEffect
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class DieChoicesTest : FunSpec({
    val player = EntityId("roller")
    val frame = DiceRollContinuation(
        RollDiceEffect(), EffectContext(sourceId = null, controllerId = player),
        listOf(RollGroup(player, 1, 6)), modifier = 0,
        step = DiceStep.IGNORE, dice = listOf(RolledDie(2, 2), RolledDie(5, 5)),
        choices = listOf(DieChoice("one", 0), DieChoice("two", 1))
    )

    test("ignore a low roll of your own and a high roll of the opponent's") {
        DieChoices.choose(frame, player, 20) shouldBe 0
        DieChoices.choose(frame, EntityId("other"), 20) shouldBe 1
    }

    test("keep matching stored dice and stop after selecting every other die") {
        val stored = frame.copy(
            step = DiceStep.STORED,
            stored = listOf(StoredDie(6, 4), StoredDie(6, 1), StoredDie(6, 4)),
            choices = listOf(DieChoice("confirm")) + List(3) { DieChoice("toggle", it) }
        )
        DieChoices.choose(stored, player, 20) shouldBe 2
        DieChoices.choose(stored.copy(selected = setOf(1)), player, 20) shouldBe 0
    }
})
