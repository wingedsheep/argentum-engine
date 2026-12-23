package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

val IsolatedWatchtower = card("Isolated Watchtower") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{2}, {T}: Scry 1, then you may reveal the top card of your library. If a basic land card is " +
        "revealed this way, put it onto the battlefield tapped. Activate only if an opponent controls at " +
        "least two more lands than you."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.Scry(1) then Effects.May(
            Effects.Pipeline {
                val top = gather(CardSource.TopOfLibrary(1), revealed = true)
                move(filter(top, GameObjectFilter.BasicLand), CardDestination.ToZone(Zone.BATTLEFIELD, Player.You, ZonePlacement.Tapped))
            },
            prompt = "Reveal the top card of your library?",
        )
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(
            Conditions.CompareAmounts(
                DynamicAmounts.greatestControlledBySinglePlayer(GameObjectFilter.Land, Player.EachOpponent),
                ComparisonOperator.GTE, DynamicAmounts.landsYouControl() + 2,
            ),
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Alexander Forssberg"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9ee3c4f0-ec6b-48cd-b1be-4620aea337d6.jpg?1783934323"
        ruling("2018-07-13", "You can activate Isolated Watchtower’s ability if you control more lands than an opponent, as long as at least one opponent also controls two or more lands than you.")
    }
}
