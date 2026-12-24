package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetChooser

val EchoChamber = card("Echo Chamber") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{4}, {T}: An opponent chooses target creature they control. Create a token that's a copy of that " +
        "creature. That token gains haste until end of turn. Exile the token at the beginning of the next " +
        "end step. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        val t = target(TargetFilter.CreatureOpponentControls, chooser = TargetChooser.ControllingOpponent)
        effect = Effects.CreateTokenCopyOfTarget(
            t,
            addedKeywords = setOf(Keyword.HASTE),
            exileAtStep = Step.END
        )
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "282"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06425615-6c10-4766-8128-a1a09a35649d.jpg?1783946606"
        ruling("2008-04-01", "The effect only grants Haste until the end of the current turn. If the creature somehow manages to stick around until a later turn, it will no longer have Haste.")
        ruling("2004-10-04", "The token enters as the creature it is copying. This triggers its own and any other appropriate \"enters\" abilities.")
    }
}
