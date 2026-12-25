package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player

val ReturnOfTheMoleMan = card("Return of the Mole Man") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Landfall — Whenever a land you control enters, you may mill two cards.\n" +
        "{5}{G}, Sacrifice this enchantment: Create X 1/1 green Minion creature tokens named Moloid, where " +
        "X is the number of permanent cards in your graveyard. The tokens have \"Whenever this token " +
        "attacks, you may mill a card.\" Activate only as a sorcery."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        effect = Effects.May(Patterns.Library.mill(2))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{5}{G}"), Costs.SacrificeSelf)
        effect = Effects.CreatePredefinedToken("Moloid", DynamicAmounts.zone(Player.You, Zone.GRAVEYARD, GameObjectFilter.Permanent).count())
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "729"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe75cfa6-614a-43f7-9088-ec8ab00a8738.jpg?1783903035"
    }
}
