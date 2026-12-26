package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val Bloodcurdler = card("Bloodcurdler") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "At the beginning of your upkeep, mill a card.\n" +
        "Threshold — As long as there are seven or more cards in your graveyard, this creature gets +1/+1 " +
        "and has \"At the beginning of your end step, exile two cards from your graveyard.\""

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Patterns.Library.mill(1)
    }

    staticAbility {
        condition = Conditions.CardsInGraveyardAtLeast(7)
        ability = ModifyStats(1, 1, GroupFilter.source())
    }

    staticAbility {
        condition = Conditions.CardsInGraveyardAtLeast(7)
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.you.beginningOf(Step.END)
                effect = Effects.Pipeline {
                    exile(chooseExactly(2, gather(Zone.GRAVEYARD, Player.You)))
                }
            },
            filter = GroupFilter.source()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "116"
        artist = "Adam Rex"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dd1452ff-cec6-4df3-8bdc-bfb7869553a1.jpg?1783945253"
    }
}
