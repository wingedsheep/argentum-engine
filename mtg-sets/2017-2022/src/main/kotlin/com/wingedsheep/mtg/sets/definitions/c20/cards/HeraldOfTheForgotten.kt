package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HeraldOfTheForgotten = card("Herald of the Forgotten") {
    manaCost = "{6}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Cat Beast"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "When this creature enters, if you cast it, return any number of target permanent cards with " +
        "cycling abilities from your graveyard to the battlefield."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouCastIt()
        targets(TargetFilter(GameObjectFilter.Permanent.withCycling().ownedByYou(), zone = Zone.GRAVEYARD), unlimited = true)
        effect = Effects.Pipeline {
            val permanents = gather(CardSource.ChosenTargets)
            move(permanents, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Antonio José Manzanedo"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3dba1c4-ee9a-4ea6-bf66-f639d38711cd.jpg?1783931224"
    }
}
