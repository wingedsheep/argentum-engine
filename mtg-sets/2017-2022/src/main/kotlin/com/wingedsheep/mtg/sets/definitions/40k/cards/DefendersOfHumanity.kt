package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter

val DefendersOfHumanity = card("Defenders of Humanity") {
    manaCost = "{X}{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, create X 2/2 white Astartes Warrior creature tokens with vigilance.\n" +
        "{X}{2}{W}, Exile this enchantment: Create X 2/2 white Astartes Warrior creature tokens with " +
        "vigilance. Activate only if you control no creatures and only during your turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = DynamicAmounts.castX(),
            creatureTypes = setOf("Astartes", "Warrior"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.VIGILANCE),
            imageUri = "https://cards.scryfall.io/normal/front/2/0/2077e1c1-744b-4379-b4ab-220642873c2d.jpg?1783920668"
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{2}{W}"), Costs.ExileSelf)
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = DynamicAmounts.xValue(),
            creatureTypes = setOf("Astartes", "Warrior"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.VIGILANCE),
            imageUri = "https://cards.scryfall.io/normal/front/2/0/2077e1c1-744b-4379-b4ab-220642873c2d.jpg?1783920668"
        )
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.All(Conditions.IsYourTurn, Conditions.YouControl(GameObjectFilter.Creature, negate = true))))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/495c6b21-3e2b-417c-9387-6747993cbffe.jpg?1783920947"
        ruling("2022-10-07", "X in the first ability is always calculated separately from X in the second ability, even if you activate second ability in response to the first ability.")
    }
}
