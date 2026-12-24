package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TotalCap

val ReunionOfTheHouse = card("Reunion of the House") {
    manaCost = "{5}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Return any number of target creature cards with total power 10 or less from your graveyard to the " +
        "battlefield. Exile Reunion of the House."

    spell {
        targets(
            TargetFilter.CreatureInYourGraveyard,
            unlimited = true,
            totalAtMost = TotalCap.power(DynamicAmounts.fixed(10))
        )
        effect = Effects.Pipeline {
            val creatures = gather(CardSource.ChosenTargets)
            move(creatures, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
        selfExile()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Quintin Gleim"
        flavorText = "\"We stand or fall as a family. All of us.\"\n—Betor"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71e4a360-89dd-4f25-9b85-75d0b131e208.jpg?1783907183"
        ruling("2025-04-04", "Reunion of the House can return any combination of creature cards whose powers total 10 or less. For example, it could target ten 1/1 creature cards, two 5/5 creature cards, and so on. Regardless of what other creature cards you choose as targets, you can also choose any number of creature cards with power 0 as targets.")
        ruling("2025-04-04", "If the power of the target creature cards changes while in your graveyard, most likely because one has a characteristic-defining ability that defines a * in its power, the total power of the creature cards may become greater than 10. If this happens, the entire selection of targets is illegal. In this case, Reunion of the House won’t resolve and none of its effects will happen. Nothing will be returned to the battlefield, and Reunion of the House will be put into its owner’s graveyard.")
        ruling("2025-04-04", "Use the power of the creature cards as they exist in your graveyard to determine whether they can be the targets of Reunion of the House. For example, a 0/0 creature card that will enter the battlefield as a copy of a 15/15 creature can be returned, as can five 0/0 creature cards that will each enter the battlefield with three +1/+1 counters on them.")
    }
}
