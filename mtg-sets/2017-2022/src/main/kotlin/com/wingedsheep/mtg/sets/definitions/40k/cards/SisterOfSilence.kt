package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate

val SisterOfSilence = card("Sister of Silence") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Knight"
    power = 3
    toughness = 3
    oracleText = "Flash\n" +
        "Psychic Abomination — When this creature enters, counter target instant spell, sorcery spell, " +
        "activated ability, or triggered ability."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        target(TargetFilter(
            GameObjectFilter.InstantOrSorcery or GameObjectFilter.Any.withCardPredicate(CardPredicate.IsActivatedOrTriggeredAbility),
            zone = Zone.STACK
        ))
        effect = Effects.CounterSpellOrAbility()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26★"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05054314-b8d9-4bd9-b21d-5484e1633e89.jpg?1783920934"
    }
}
