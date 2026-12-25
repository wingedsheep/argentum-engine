package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val KamberThePlunderer = card("Kamber, the Plunderer") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Vampire Rogue"
    power = 3
    toughness = 4
    oracleText = "Partner with Laurine, the Diversion (When this creature enters, target player may put Laurine " +
        "into their hand from their library, then shuffle.)\n" +
        "Lifelink\n" +
        "Whenever a creature an opponent controls dies, you gain 1 life and create a Blood token. (It's an " +
        "artifact with \"{1}, {T}, Discard a card, Sacrifice this token: Draw a card.\")"

    keywordAbility(KeywordAbility.partnerWith("Laurine, the Diversion"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.ForEachPlayer(
            player.asPlayer,
            Effects.May(
                Patterns.Library.searchLibrary(
                    filter = GameObjectFilter.Any.named("Laurine, the Diversion"),
                    count = 1,
                    destination = SearchDestination.HAND,
                    reveal = true,
                    shuffleAfter = true
                )
            )
        )
    }

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.opponentControls()).dies()
        effect = Effects.GainLife(1) then Effects.CreateBlood()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Andrey Kuzinskiy"
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c2e932f7-1a72-44e7-89f7-b853eada74f0.jpg?1783925004"
        ruling("2025-01-24", "Some triggered abilities trigger \"whenever you sacrifice a Blood token.\" These abilities trigger regardless of why you sacrificed that Blood token.")
        ruling("2025-01-24", "If an effect refers to a Blood token, it means any artifact token with the subtype Blood, even if it has gained other subtypes.")
        ruling("2025-01-24", "You can't sacrifice a Blood token to pay multiple costs.")
    }
}
