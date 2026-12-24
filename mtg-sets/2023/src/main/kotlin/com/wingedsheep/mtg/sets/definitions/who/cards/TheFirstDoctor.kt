package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TheFirstDoctor = card("The First Doctor") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Time Lord Doctor"
    power = 2
    toughness = 2
    oracleText = "When The First Doctor enters, search your library and/or graveyard for a card named TARDIS, " +
        "reveal it, and put it into your hand. If you search your library this way, shuffle.\n" +
        "Whenever you cast a spell with cascade, put a +1/+1 counter on target artifact or creature."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Library.searchLibraryAndOrGraveyard(
            filter = GameObjectFilter.Any.named("TARDIS"), destination = SearchDestination.HAND,
            reveal = true, optional = true
        )
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withKeyword(Keyword.CASCADE))
        val t = target(TargetFilter(GameObjectFilter.CreatureOrArtifact))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "128"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b0b4d7db-56b1-4110-b4e4-11748201caf9.jpg?1783914634"
        ruling("2023-10-13", "You choose the target for The First Doctor's last ability before revealing any cards for cascade.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
    }
}
