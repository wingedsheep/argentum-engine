package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.values.LandControllerScope

val HorizonOfProgress = card("Horizon of Progress") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{T}, Pay 1 life: Add one mana of any type that a land you control could produce.\n" +
        "{3}, {T}: You may put a land card from your hand onto the battlefield tapped.\n" +
        "{1}, {T}, Sacrifice this land: Draw a card."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.PayLife(1))
        effect = Effects.AddManaOfColorLandsCouldProduce(LandControllerScope.YOU)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.PayLife(1))
        effect = Effects.AddColorlessMana(1)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.YouControl(GameObjectFilter.Land.couldProduceColorlessMana())))
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Patterns.Hand.putFromHand(filter = GameObjectFilter.Land, entersTapped = true)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "78"
        artist = "Julian Kok Joon Wen"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5ae3a9c8-194e-421b-b77d-9c8784442651.jpg?1783911415"
        ruling("2024-06-07", "Any change to a land's type or abilities gained by a land can affect the types of mana that land can produce.")
        ruling("2024-06-07", "The types of mana are white, blue, black, red, green, and colorless.")
        ruling("2024-06-07", "Horizon of Progress's first ability checks the effects of all mana-producing abilities of lands you control, but it doesn't check their costs or legality. For example, Spire of Industry says \"{T}, Pay 1 life: Add one mana of any color. Activate only if you control an artifact.\" If you control Spire of Industry and Horizon of Progress, Horizon of Progress's first ability can generate any color of mana. It doesn't matter whether you control an artifact or whether Spire of Industry is untapped.")
    }
}
