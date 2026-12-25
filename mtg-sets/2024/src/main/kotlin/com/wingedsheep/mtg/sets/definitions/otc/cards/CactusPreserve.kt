package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.values.LandControllerScope

val CactusPreserve = card("Cactus Preserve") {
    colorIdentity = ""
    typeLine = "Land — Desert"
    oracleText = "This land enters tapped.\n" +
        "{T}: Add one mana of any type that a land you control could produce.\n" +
        "{3}: Until end of turn, this land becomes an X/X green Plant creature with reach, where X is the " +
        "greatest mana value among your commanders. It's still a land."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfColorLandsCouldProduce(LandControllerScope.YOU)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.YouControl(GameObjectFilter.Land.couldProduceColorlessMana())))
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.BecomeCreature(
            power = DynamicAmounts.commanderMaxManaValue(),
            toughness = DynamicAmounts.commanderMaxManaValue(),
            colors = setOf("GREEN"),
            creatureTypes = setOf("Plant"),
            keywords = setOf(Keyword.REACH)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Jonas De Ro"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad9d426f-5870-42bb-a589-9218f7e35d62.jpg?1783911961"
        ruling("2024-04-12", "Desert is a land subtype with no special meaning. It doesn’t grant the land an intrinsic mana ability. Other cards may care about which lands are Deserts.")
        ruling("2024-04-12", "Any change to a land’s type or abilities gained by a land can affect the types of mana a land can produce.")
        ruling("2024-04-12", "The types of mana are white, blue, black, red, green, and colorless.")
        ruling("2024-04-12", "If Cactus Preserve becomes a creature but you haven’t controlled it continuously since your most recent turn began, you won’t be able to activate its mana ability or attack with it that turn.")
        ruling("2024-04-12", "It doesn’t matter where your commander is (or commanders are, if you have more than one because of the partner ability or similar). The value of X will be calculated using your commander’s current characteristics. (Mana value typically doesn’t change, but your commander may become a copy of something else.)")
        ruling("2024-04-12", "Cactus Preserve’s second ability checks the effects of all mana-producing abilities of lands you control, but it doesn’t check their costs or legality. For example, Spire of Industry says “{T}, Pay 1 life: Add one mana of any color. Activate only if you control an artifact.” If you control Spire of Industry and Cactus Preserve, you can tap Cactus Preserve for any color of mana. It doesn’t matter whether you control an artifact, whether you can pay 1 life, or whether Spire of Industry is untapped.")
        ruling("2024-04-12", "Cactus Preserve doesn’t care about any restrictions or riders your lands put on the mana they produce, such as that of Bucolic Ranch or the ability granted by Discreet Retreat. It just produces one mana of the appropriate type, with no restrictions or riders.")
    }
}
