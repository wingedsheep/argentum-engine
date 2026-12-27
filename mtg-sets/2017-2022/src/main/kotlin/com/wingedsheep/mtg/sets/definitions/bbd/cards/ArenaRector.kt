package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArenaRector = card("Arena Rector") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 2
    oracleText = "When this creature dies, you may exile it. If you do, search your library for a planeswalker card, put it onto the battlefield, then shuffle."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.May(
            Effects.IfYouDo(
                action = Effects.Exile(EffectTarget.Self),
                then = Patterns.Library.searchLibrary(
                    filter = GameObjectFilter.Planeswalker,
                    destination = SearchDestination.BATTLEFIELD
                )
            ),
            sourceRequiredZone = Zone.GRAVEYARD
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "23"
        artist = "Ryan Pancoast"
        flavorText = "\"I see something special in you—a bright ember that yearns to dance among the stars.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60a24826-55fc-4b1b-98bf-3204ad852765.jpg?1783934872"
        ruling("2018-06-08", "If Arena Rector leaves your graveyard before its triggered ability resolves, perhaps because it’s a token and ceased to exist, you can’t exile it and won’t be able to search your library for a planeswalker card.")
    }
}
