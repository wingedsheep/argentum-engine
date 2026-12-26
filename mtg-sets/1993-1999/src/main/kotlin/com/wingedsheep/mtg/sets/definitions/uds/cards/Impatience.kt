package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Impatience = card("Impatience") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's end step, if that player didn't cast a spell this turn, this " +
        "enchantment deals 2 damage to that player."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.spellsCastThisTurn(Player.ActivePlayer), ComparisonOperator.EQ, 0
        )
        effect = Effects.DealDamage(2, EffectTarget.PlayerRef(Player.ActivePlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "88"
        artist = "Mark Brill"
        flavorText = "Ask a Keldon to hold his temper and you'll be left holding your guts."
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d39c8166-9e63-4b02-af7b-4caf14ca73ac.jpg?1783946066"
        ruling("2004-10-04", "If a spell is countered, it still counts as having been cast.")
    }
}
