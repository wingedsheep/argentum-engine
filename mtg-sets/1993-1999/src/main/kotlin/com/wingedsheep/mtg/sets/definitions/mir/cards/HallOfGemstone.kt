package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceLandManaColor
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HallOfGemstone = card("Hall of Gemstone") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "World Enchantment"
    oracleText = "At the beginning of each player's upkeep, that player chooses a color. Until end of turn, lands " +
        "tapped for mana produce mana of the chosen color instead of any other color."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.ChooseColorThen(
            chooser = Chooser.TriggeringPlayer,
            then = Effects.GrantStaticAbility(
                ability = ReplaceLandManaColor(filter = GameObjectFilter.Land, coloredOnly = true),
                target = EffectTarget.Controller,
                duration = Duration.EndOfTurn,
                gainsAbility = false
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "221"
        artist = "David A. Cherry"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/18e4551f-9f6c-4421-ad66-a270df6d3463.jpg?1783947064"
        ruling("2016-08-23", "Any colorless mana that's produced isn't affected.")
        ruling("2008-10-01", "This has the supertype world. When a world permanent enters, any world permanents that were already on the battlefield are put into their owners' graveyards. This is a state-based action called the \"world rule.\" The new world permanent stays on the battlefield. If two world permanents enter at the same time, they're both put into their owners' graveyards.")
        ruling("2004-10-04", "Although the color may be altered, any restrictions on the use of the mana are not removed.")
        ruling("2004-10-04", "Will not affect lands that do not produce mana.")
    }
}
