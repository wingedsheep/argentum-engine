package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeepAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.TextWordCategory
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BalduvianShaman = card("Balduvian Shaman") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Cleric Shaman"
    power = 1
    toughness = 1
    oracleText = "{T}: Change the text of target white enchantment you control that doesn't have cumulative upkeep " +
        "by replacing all instances of one color word with another. (For example, you may change \"black " +
        "creatures can't attack\" to \"blue creatures can't attack.\") That enchantment gains \"Cumulative " +
        "upkeep {1}.\" (At the beginning of its controller's upkeep, that player puts an age counter on it, " +
        "then sacrifices it unless they pay its upkeep cost for each age counter on it.)"

    activatedAbility {
        cost = Costs.Tap
        val enchantment = target(
            TargetFilter.Enchantment.youControl().withColor(Color.WHITE).withoutKeyword(Keyword.CUMULATIVE_UPKEEP)
        )
        effect = Effects.ChangeWordInText(setOf(TextWordCategory.COLOR_WORD), enchantment, Duration.Permanent) then
            Effects.GrantKeyword(Keyword.CUMULATIVE_UPKEEP, enchantment, Duration.Permanent) then
            Effects.GrantTriggeredAbility(cumulativeUpkeepAbility(ManaCost.parse("{1}")), enchantment, Duration.Permanent)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "59"
        artist = "Quinton Hoover"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74859723-8ddf-4ee6-a0a7-87192c84e8ad.jpg?1783947518"
        ruling("2004-10-04", "Alters all occurrences of the chosen word in the text box and the type line of the given card.")
        ruling("2004-10-04", "Can target a card with no appropriate words on it, or even one with no words at all.")
        ruling("2004-10-04", "It can’t change a word to the same word. It must be a different word.")
        ruling("2004-10-04", "It only changes what is printed on the card (or set on a token when it was created or set by a copy effect). It will not change any effects that are on the permanent.")
        ruling("2004-10-04", "You choose the words to change on resolution.")
    }
}
