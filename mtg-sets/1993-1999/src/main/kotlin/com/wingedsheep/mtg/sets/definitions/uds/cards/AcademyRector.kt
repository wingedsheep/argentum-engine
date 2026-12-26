package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AcademyRector = card("Academy Rector") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 2
    oracleText = "When this creature dies, you may exile it. If you do, search your library for an enchantment " +
        "card, put that card onto the battlefield, then shuffle."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.May(
            Effects.IfYouDo(
                action = Effects.Exile(EffectTarget.Self),
                then = Patterns.Library.searchLibrary(
                    filter = GameObjectFilter.Enchantment,
                    destination = SearchDestination.BATTLEFIELD
                )
            ),
            sourceRequiredZone = Zone.GRAVEYARD
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/4/3/4367bc78-0912-4abd-8edd-bc792558d01a.jpg?1783946087"
        ruling("2005-08-01", "An enchantment card is any Enchantment card, including Auras.")
        ruling("2004-10-04", "You do not have to find an enchantment card if you do not want to, even if you have one in your library.")
    }
}
