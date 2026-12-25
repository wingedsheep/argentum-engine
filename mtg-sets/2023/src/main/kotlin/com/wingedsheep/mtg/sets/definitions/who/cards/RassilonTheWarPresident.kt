package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RassilonTheWarPresident = card("Rassilon, the War President") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Time Lord Noble"
    power = 3
    toughness = 4
    oracleText = "At the beginning of your upkeep, you lose 2 life and exile the top card of your library. You may " +
        "play that card for as long as it remains exiled.\n" +
        "Each noncreature spell you cast from exile has conspire. (As you cast that spell, you may tap two " +
        "untapped creatures you control that share a color with it. When you do, copy it and you may " +
        "choose new targets for the copy.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.LoseLife(2, EffectTarget.Controller) then Patterns.Exile.impulse(1, MayPlayExpiry.Permanent)
    }

    staticAbility {
        ability = GrantKeywordToOwnSpells(Keyword.CONSPIRE, spellFilter = GameObjectFilter.Noncreature, fromZone = Zone.EXILE)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "150"
        artist = "Filipe Pagliuso"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/564120cb-dbe5-4a28-947c-d79ad3123152.jpg?1783914627"
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "You must pay all costs and follow all normal timing rules for playing a card exiled this way. For example, you may play a land this way only during your main phase while the stack is empty.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
    }
}
