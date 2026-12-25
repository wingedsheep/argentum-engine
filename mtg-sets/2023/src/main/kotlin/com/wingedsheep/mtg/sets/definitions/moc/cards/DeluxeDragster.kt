package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.AfterResolveDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DeluxeDragster = card("Deluxe Dragster") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Artifact — Vehicle"
    power = 4
    toughness = 3
    oracleText = "This Vehicle can't be blocked except by Vehicles.\n" +
        "Whenever this Vehicle deals combat damage to a player, you may cast target instant or sorcery " +
        "card from that player's graveyard without paying its mana cost. If that spell would be put into a " +
        "graveyard, exile it instead.\n" +
        "Crew 2"

    staticAbility {
        ability = CantBeBlockedExceptBy(GameObjectFilter.Creature.withSubtype("Vehicle"))
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        target(TargetFilter.InstantOrSorceryInGraveyard.ownedByTriggeringPlayer())
        effect = Effects.Pipeline {
            val card = gather(CardSource.ChosenTargets)
            castSpellsForFree(card, insteadOfGraveyard = AfterResolveDestination.EXILE)
        }
    }

    keywordAbility(KeywordAbility.crew(2))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b90313d-9f61-4788-a55e-1f8189bf1ef5.jpg?1783917287"
        ruling("2023-04-14", "If you cast the instant or sorcery card, you do so as part of the resolution of the triggered ability. You can't wait to cast them later in the turn. Timing restrictions based on a card's type are ignored.")
        ruling("2023-04-14", "If an exiled card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2023-04-14", "If you cast a card \"without paying its mana cost,\" you can't pay any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, those must be paid to cast the card.")
    }
}
