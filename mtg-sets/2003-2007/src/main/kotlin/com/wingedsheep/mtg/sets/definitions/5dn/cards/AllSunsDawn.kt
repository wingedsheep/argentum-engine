package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

val AllSunsDawn = card("All Suns' Dawn") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "For each color, return up to one target card of that color from your graveyard to your hand. " +
        "Exile All Suns' Dawn."

    spell {
        // Lock each card to its announced color, even if it has several colors.
        val graveyard = TargetFilter.CardInGraveyard.ownedByYou()
        for ((index, color) in Color.entries.withIndex()) {
            val card = TargetObject(filter = graveyard.withColor(color, fixedColor = true), optional = true)
            target(if (index == 0) card else TargetOther(card, excludeSource = false))
        }
        effect = Effects.Pipeline { toHand(gather(CardSource.ChosenTargets)) }
        selfExile()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Glen Angus"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/cefabea5-b6f0-46f4-a1a5-037c2482b979.jpg?1783944392"
        ruling("2004-12-01", "All Suns’ Dawn can have from zero to five targets, one for each color.")
        ruling("2004-12-01", "You can target two blue-and-white multicolored cards by choosing one as the blue card and one as the white card.")
        ruling("2004-12-01", "You choose the color each target must be when you choose it as a target, so if the card you targeted as a blue card is red when All Suns’ Dawn resolves, the card is an illegal target, even if the spell doesn’t target another red card.")
    }
}
