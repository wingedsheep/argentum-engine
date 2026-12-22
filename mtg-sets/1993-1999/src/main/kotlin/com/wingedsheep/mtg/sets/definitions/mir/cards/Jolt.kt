package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Jolt = card("Jolt") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "You may tap or untap target artifact, creature, or land.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val permanent = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land))
        effect = Effects.May(
            Effects.Modal(
                modes = listOf(Mode.noTarget(Effects.Tap(permanent)), Mode.noTarget(Effects.Untap(permanent))),
                countsAsModalSpell = false
            )
        ) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "70"
        artist = "John Matson"
        flavorText = "\"There's nothing like a sudden shock to clarify one's thoughts.\"\n—Pashad ibn Asim, Suq'Ata trader"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e0c085a-e17d-4003-bb58-f97555365fcf.jpg?1783947108"
    }
}
