package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter

val TheMasterFormedAnew = card("The Master, Formed Anew") {
    manaCost = "{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Time Lord Rogue"
    power = 0
    toughness = 1
    oracleText = "Body Thief — When you cast this spell, you may exile a creature you control and put a takeover " +
        "counter on it.\n" +
        "You may have The Master enter as a copy of a creature card in exile with a takeover counter on it."

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.Pipeline {
            val choice = chooseUpTo(1, gather(GameObjectFilter.Creature.youControl()), useTargetingUI = true)
            ifNotEmpty(choice) { run(Effects.Exile(choice.asTarget, addCounterType = CounterType.TAKEOVER)) }
        }
    }

    replacementEffect(EntersAsCopy(
        copyFilter = GameObjectFilter.Creature.withCounter(CounterType.TAKEOVER),
        copyFromZone = Zone.EXILE
    ))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "143"
        artist = "Simon Dominic"
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a85edffb-37ce-45ca-b8d2-ddbbbee3b571.jpg?1783914628"
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
    }
}
