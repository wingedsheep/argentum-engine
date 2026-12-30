package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val TheFourteenthDoctor = card("The Fourteenth Doctor") {
    manaCost = "{R/G}{W}{U}"
    colorIdentity = "WURG"
    typeLine = "Legendary Creature — Time Lord Doctor"
    power = 3
    toughness = 4
    oracleText = "When you cast this spell, reveal the top fourteen cards of your library. Put all Doctor cards revealed this way into your graveyard and the rest on the bottom of your library in a random order.\n" +
        "You may have The Fourteenth Doctor enter as a copy of a Doctor card in your graveyard that was put there from your library this turn. If you do, it gains haste until end of turn."

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.Pipeline {
            val seen = gather(CardSource.TopOfLibrary(14))
            reveal(seen)
            val doctors = filter(seen, GameObjectFilter.Any.withSubtype("Doctor"))
            toGraveyard(doctors)
            toLibraryBottom(exclude(seen, doctors), order = CardOrder.Random)
        }
    }

    replacementEffect(
        EntersAsCopy(
            copyFromZone = Zone.GRAVEYARD,
            copyFilter = GameObjectFilter.Any.ownedByYou().withSubtype("Doctor")
                .withStatePredicate(StatePredicate.PutIntoGraveyardFromLibraryThisTurn),
            grantedUntilEndOfTurn = listOf(Keyword.HASTE),
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1583"
        artist = "Justyna Dura"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b8a78cf-ee6c-4852-9651-eeaa634daaa1.jpg?1783913387"
    }
}
