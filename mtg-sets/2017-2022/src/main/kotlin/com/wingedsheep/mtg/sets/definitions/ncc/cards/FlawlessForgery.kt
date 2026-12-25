package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FlawlessForgery = card("Flawless Forgery") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Casualty 3 (As you cast this spell, you may sacrifice a creature with power 3 or greater. When " +
        "you do, copy this spell and you may choose a new target for the copy.)\n" +
        "Exile target instant or sorcery card from an opponent's graveyard. Copy that card. You may cast " +
        "the copy without paying its mana cost."

    keywordAbility(KeywordAbility.casualty(3))

    spell {
        val t = target(TargetFilter(GameObjectFilter.InstantOrSorcery.ownedByOpponent(), zone = Zone.GRAVEYARD))
        effect = Effects.Exile(t) then
            Effects.Pipeline {
            castOneForFree(copyCard(t))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Durion"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c808629-ee2b-4f3e-a316-7182fbc38d34.jpg?1783923371"
        ruling("2022-04-29", "After Flawless Forgery resolves, the exiled card remains exiled.")
        ruling("2022-04-29", "Casualty N means “As an additional cost to cast this spell, you may sacrifice a creature with power N or greater.” and “When you cast this spell, if a casualty cost was paid for it, copy it. If the spell has any targets, you may choose new targets for the copy.”")
        ruling("2022-04-29", "If you pay the casualty cost of a spell, the copy will resolve before the original spell.")
        ruling("2022-04-29", "The copy of the spell is created on the stack, so it's not “cast.” Abilities that trigger when a player casts a spell won't trigger.")
        ruling("2022-04-29", "You may sacrifice only one creature to pay a spell's casualty cost, and you copy the spell only once.")
    }
}
