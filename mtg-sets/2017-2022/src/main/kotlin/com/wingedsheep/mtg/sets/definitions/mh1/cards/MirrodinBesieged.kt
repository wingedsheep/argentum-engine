package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModeOption
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.conditions.SourceChosenModeIs
import com.wingedsheep.sdk.scripting.references.Player

val MirrodinBesieged = card("Mirrodin Besieged") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, choose Mirran or Phyrexian.\n" +
        "• Mirran — Whenever you cast an artifact spell, create a 1/1 colorless Myr artifact creature token.\n" +
        "• Phyrexian — At the beginning of your end step, draw a card, then discard a card. Then if there are fifteen or more artifact cards in your graveyard, target opponent loses the game."

    replacementEffect(
        EntersWithChoice(
            choiceType = ChoiceType.MODE,
            modeOptions = listOf(
                ModeOption("mirran", "Mirran", "Make a Myr when you cast an artifact spell."),
                ModeOption("phyrexian", "Phyrexian", "Draw and discard at your end step. With fifteen artifacts in your graveyard, target opponent loses.")
            )
        )
    )

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Artifact)
        triggerRestriction = SourceChosenModeIs("mirran")
        effect = Effects.CreateToken(power = 1, toughness = 1, creatureTypes = setOf("Myr"), artifactToken = true)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        triggerRestriction = SourceChosenModeIs("phyrexian")
        val opponent = target(Targets.Opponent)
        effect = Patterns.Hand.loot() then Effects.If(
            Conditions.CompareAmounts(DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Artifact), ComparisonOperator.GTE, 15),
            Effects.LoseGame(opponent)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Bram Sels"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d8423d8d-744a-4bbe-a853-8ad756451bdb.jpg?1794586170"
        ruling("2019-06-14", "In a Two-Headed Giant game, if one player on a team loses the game, that team loses the game.")
        ruling("2019-06-14", "If you support the Phyrexians, you must choose a target opponent as your end step begins. Whether that player loses the game is determined only as the ability resolves. This means that the card you discard may be the fifteenth artifact card that causes the target player to lose the game, but it also means that if there is no legal target opponent, you won’t draw or discard.")
        ruling("2019-06-14", "If you support the Mirrans, Mirrodin Besieged’s ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered.")
        ruling("2019-06-14", "If you somehow control Mirrodin Besieged and no choice was made for it, it has neither of the two triggered abilities.")
    }
}
