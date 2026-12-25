package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination

val Repopulate = card("Repopulate") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Shuffle all creature cards from target player's graveyard into that player's library.\n" +
        "Cycling {2} ({2}, Discard this card: Draw a card.)"

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val creatures = gather(Zone.GRAVEYARD, t.asPlayer, GameObjectFilter.Creature)
            move(creatures, CardDestination.ToZone(Zone.LIBRARY, t.asPlayer))
            run(Effects.ShuffleLibrary(t))
        }
    }

    keywordAbility(KeywordAbility.cycling("{2}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "111"
        artist = "Una Fricker"
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aac77869-97bc-4976-9ee0-3d60e162b78a.jpg?1783946228"
        ruling("2008-10-01", "Cycling is an activated ability. Effects that interact with activated abilities (such as Stifle or Rings of Brighthearth) will interact with cycling. Effects that interact with spells (such as Remove Soul or Faerie Tauntings) will not.")
    }
}
