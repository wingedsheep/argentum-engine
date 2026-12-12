package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.effects.EmitSurveiledEventEffect
import com.wingedsheep.sdk.scripting.effects.GatherCardsEffect
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.effects.SelectFromCollectionEffect
import com.wingedsheep.sdk.scripting.effects.SelectionMode
import com.wingedsheep.sdk.scripting.effects.ShuffleLibraryEffect
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class LibraryPatternTest : FunSpec({
    test("reused patterns keep published names and leave the caller's slot counter alone") {
        val pipeline = Effects.Pipeline {
            repeat(2) { run(Patterns.Library.mill(2)) }
            mill(1)
        }.shouldBeInstanceOf<CompositeEffect>()
        val first = pipeline.effects[0].shouldBeInstanceOf<CompositeEffect>()
        first shouldBe pipeline.effects[1]
        first.effects.first().shouldBeInstanceOf<GatherCardsEffect>().storeAs shouldBe Patterns.Library.milled.key
        val gather = pipeline.effects[2].shouldBeInstanceOf<GatherCardsEffect>()
        gather.storeAs shouldBe "gathered2"
        gather.source shouldBe CardSource.TopOfLibrary(1, isMill = true)
        pipeline.effects.last().shouldBeInstanceOf<MoveCollectionEffect>().from shouldBe gather.storeAs
    }

    test("surveil tracks what moved separately from the cards looked at") {
        val steps = Patterns.Library.surveil(2, storeGraveyardAs = "moved").effects
        val looked = steps.first().shouldBeInstanceOf<GatherCardsEffect>()
        val pick = steps[1].shouldBeInstanceOf<SelectFromCollectionEffect>()
        pick.selection shouldBe SelectionMode.ChooseAnyNumber
        val moved = steps[2].shouldBeInstanceOf<MoveCollectionEffect>()
        moved.from shouldBe pick.storeSelected
        moved.storeMovedAs shouldBe "moved"
        steps[3].shouldBeInstanceOf<MoveCollectionEffect>().from shouldBe pick.storeRemainder
        steps.last().shouldBeInstanceOf<EmitSurveiledEventEffect>().gatherCollection shouldBe looked.storeAs
    }

    test("a tracked surveil can write the cards moved back to the selected slot") {
        val steps = Patterns.Library.surveil(1, storeGraveyardAs = "toGraveyard").effects
        val pick = steps[1].shouldBeInstanceOf<SelectFromCollectionEffect>()
        val move = steps[2].shouldBeInstanceOf<MoveCollectionEffect>()
        move.storeMovedAs shouldBe pick.storeSelected
    }

    test("search destination determines both the move and when the library shuffles") {
        for (destination in SearchDestination.entries) {
            val library = Patterns.Library.searchLibrary(GameObjectFilter.Land, destination = destination, entersTapped = true)
            val combined = Patterns.Library.searchMultipleZones(
                listOf(Zone.LIBRARY, Zone.GRAVEYARD), GameObjectFilter.Land, destination = destination, entersTapped = true
            )
            for (steps in listOf(library.effects, combined.effects)) {
                val pick = steps[1].shouldBeInstanceOf<SelectFromCollectionEffect>()
                val onTop = destination == SearchDestination.TOP_OF_LIBRARY
                steps[if (onTop) 2 else 3].shouldBeInstanceOf<ShuffleLibraryEffect>()
                val move = steps[if (onTop) 3 else 2].shouldBeInstanceOf<MoveCollectionEffect>()
                move.from shouldBe pick.storeSelected
                val to = move.destination.shouldBeInstanceOf<CardDestination.ToZone>()
                if (onTop) to.placement shouldBe ZonePlacement.Top
                if (destination == SearchDestination.BATTLEFIELD) to.placement shouldBe ZonePlacement.Tapped
                steps.last() shouldBe EmitLibrarySearchedEventEffect
            }
        }
    }

    test("a search without a shuffle still reports a library search") {
        val steps = Patterns.Library.searchLibrary(shuffleAfter = false).effects
        steps.none { it is ShuffleLibraryEffect } shouldBe true
        steps.last() shouldBe EmitLibrarySearchedEventEffect
    }
})
