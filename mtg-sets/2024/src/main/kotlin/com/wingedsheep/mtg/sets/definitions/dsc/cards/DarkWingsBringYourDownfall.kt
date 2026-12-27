package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender

val DarkWingsBringYourDownfall = card("Dark Wings Bring Your Downfall") {
    colorIdentity = ""
    typeLine = "Ongoing Scheme"
    oracleText = "(An ongoing scheme remains face up until it's abandoned.)\nWhenever you attack, create a 5/5 black Demon creature token with flying that's tapped and attacking.\nAt the beginning of each end step, if two or more creatures died under your control this turn, abandon this scheme."

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Effects.CreateToken(
            power = 5,
            toughness = 5,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Demon"),
            keywords = setOf(Keyword.FLYING),
            tapped = true,
            attacking = true,
            attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES
        )
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.creaturesDiedThisTurn(), ComparisonOperator.GTE, 2)
        effect = VariantEffects.abandonScheme()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "332"
        artist = "Miklós Ligeti"
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60d9e943-5475-41de-95fa-65555257268b.jpg?1783909561"
        ruling("2024-09-20", "If one or fewer creatures have died under your control during the turn by the time that turn's end step begins, Dark Wings Bring Your Downfall's last ability won't trigger at all. Causing creatures to die during the end step won't cause the ability to trigger.")
    }
}
