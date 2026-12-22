package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BoneHarvest = card("Bone Harvest") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Put any number of target creature cards from your graveyard on top of your library.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        targets(TargetFilter.CreatureInYourGraveyard, unlimited = true)
        effect = Effects.Pipeline {
            toLibraryTop(gather(CardSource.ChosenTargets))
        } then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "108"
        artist = "Greg Simanson"
        flavorText = "\"Only fools believe they will face my armies but once.\"\n—Kaervek"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1cfde1ca-52f9-477d-a36e-6e4f7ca2e4d8.jpg?1783947097"
        ruling("2004-10-04", "You have to show which creature cards you put on top of your library, but not the order you put them there.")
    }
}
