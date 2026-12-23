package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Infuse = card("Infuse") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Untap target artifact, creature, or land.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val permanent = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land))
        effect = Effects.Untap(permanent) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "80"
        artist = "Randy Gallegos"
        flavorText = "\"The potential for change lies in all things. Know a thing's nature, know its possibilities, and know it anew.\"\n—Gustha Ebbasdotter, Kjeldoran Royal Mage"
        imageUri = "https://cards.scryfall.io/normal/front/2/2/223287b6-224c-4e00-946c-e7ac5539bd45.jpg?1783947512"
        ruling("2009-10-01", "You may target any artifact, creature, or land, not just a tapped one. If the targeted permanent is already untapped as Infuse resolves, Infuse won’t affect it, but you’ll still draw a card at the beginning of the next turn’s upkeep.")
    }
}
