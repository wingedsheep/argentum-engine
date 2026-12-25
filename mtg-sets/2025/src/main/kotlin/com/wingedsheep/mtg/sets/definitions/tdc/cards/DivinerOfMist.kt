package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.AfterResolveDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val DivinerOfMist = card("Diviner of Mist") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Dragon"
    power = 4
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever this creature attacks, mill four cards. You may cast an instant or sorcery spell from " +
        "your graveyard with mana value 4 or less without paying its mana cost. If that spell would be put " +
        "into your graveyard, exile it instead."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Library.mill(4) then Effects.Pipeline {
            val cards = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You))
            val spell = chooseSpell(
                from = cards,
                filter = GameObjectFilter.InstantOrSorcery.manaValueAtMost(4),
                prompt = "You may cast an instant or sorcery with mana value 4 or less for free"
            )
            run(Effects.CastFromCollectionWithoutPayingCost(
                from = spell,
                insteadOfGraveyard = AfterResolveDestination.EXILE
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Lorenzo Mastroianni"
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c2880977-4e68-4f04-9218-e6ade72238f6.jpg?1783907183"
    }
}
