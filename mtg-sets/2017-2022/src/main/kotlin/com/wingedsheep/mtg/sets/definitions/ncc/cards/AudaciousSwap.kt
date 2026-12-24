package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val AudaciousSwap = card("Audacious Swap") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Casualty 2 (As you cast this spell, you may sacrifice a creature with power 2 or greater. When " +
        "you do, copy this spell and you may choose a new target for the copy.)\n" +
        "The owner of target nonenchantment permanent shuffles it into their library, then exiles the top " +
        "card of their library. If it's a land card, they put it onto the battlefield. Otherwise, they may " +
        "cast it without paying its mana cost."

    keywordAbility(KeywordAbility.casualty(2))

    spell {
        val t = target(TargetFilter(GameObjectFilter.Permanent and GameObjectFilter.Nonenchantment))
        effect = Effects.Pipeline {
            run(Effects.ShuffleIntoLibrary(t))
            forEachPlayer(Player.OwnerOf("target permanent", t)) {
                val card = gather(CardSource.TopOfLibrary(1))
                exile(card)
                val (land, spell) = filterSplit(card, GameObjectFilter.Land)
                move(land, CardDestination.ToZone(Zone.BATTLEFIELD))
                castOneForFree(spell)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Igor Grechanyi"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/816cb69f-8c9f-4a1e-90d4-8c304501876c.jpg?1783923364"
        ruling("2022-04-29", "The copy of the spell is created on the stack, so it's not “cast.” Abilities that trigger when a player casts a spell won't trigger.")
        ruling("2022-04-29", "Casualty N means “As an additional cost to cast this spell, you may sacrifice a creature with power N or greater.” and “When you cast this spell, if a casualty cost was paid for it, copy it. If the spell has any targets, you may choose new targets for the copy.”")
        ruling("2022-04-29", "If you pay the casualty cost of a spell, the copy will resolve before the original spell.")
        ruling("2022-04-29", "You may sacrifice only one creature to pay a spell's casualty cost, and you copy the spell only once.")
    }
}
