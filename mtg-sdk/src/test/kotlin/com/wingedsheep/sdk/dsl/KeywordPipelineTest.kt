package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.Madness
import com.wingedsheep.sdk.scripting.Miracle
import com.wingedsheep.sdk.scripting.Suspend
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.CastFromCollectionWithoutPayingCostEffect
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.GatherCardsEffect
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class KeywordPipelineTest : FunSpec({
    fun GatedEffect.castStep(collection: String): CastFromCollectionWithoutPayingCostEffect {
        val steps = then.shouldBeInstanceOf<CompositeEffect>().effects
        val gather = steps.first().shouldBeInstanceOf<GatherCardsEffect>()
        gather.source shouldBe CardSource.Entity(EffectTarget.Self)
        gather.storeAs shouldBe collection
        val cast = steps[1].shouldBeInstanceOf<CastFromCollectionWithoutPayingCostEffect>()
        cast.from shouldBe gather.storeAs
        return cast
    }

    test("miracle announces the keyword cost only while the card remains in hand") {
        val offer = Miracle.castAbility(ManaCost.parse("{U}")).effect.shouldBeInstanceOf<GatedEffect>()
        offer.gate.shouldBeInstanceOf<Gate.MayDecide>().sourceRequiredZone shouldBe Zone.HAND
        val cast = offer.castStep(Miracle.CAST_COLLECTION)
        cast.payManaCost shouldBe true
        cast.castUsing shouldBe Keyword.MIRACLE
    }

    test("madness uses the price in exile and the fallback move only applies from exile") {
        val ability = Madness.castAbility(ManaCost.parse("{R}"))
        val steps = ability.effect.shouldBeInstanceOf<CompositeEffect>().effects
        val cast = steps.first().shouldBeInstanceOf<GatedEffect>().castStep(Madness.CAST_COLLECTION)
        cast.payManaCost shouldBe true
        cast.castUsing shouldBe null
        steps.last() shouldBe MoveToZoneEffect(EffectTarget.Self, Zone.GRAVEYARD, fromZone = Zone.EXILE)
    }

    test("suspend records the free cast separately from the card in exile") {
        val offer = Suspend.lastCounterCastAbility.effect.shouldBeInstanceOf<GatedEffect>()
        val cast = offer.castStep(Suspend.PLAY_COLLECTION)
        cast.payManaCost shouldBe false
        cast.storeCastTo shouldBe Suspend.CAST_COLLECTION
    }
})
