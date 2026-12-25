package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.AfterResolveDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ArcaneHeist = card("Arcane Heist") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "You may cast target instant or sorcery card from an opponent's graveyard without paying its mana " +
        "cost. If that spell would be put into their graveyard, exile it instead.\n" +
        "Cipher (Then you may exile this spell card encoded on a creature you control. Whenever that " +
        "creature deals combat damage to a player, its controller may cast a copy of the encoded card " +
        "without paying its mana cost.)"

    keywords(Keyword.CIPHER)

    spell {
        target(TargetFilter(GameObjectFilter.InstantOrSorcery.ownedByOpponent(), zone = Zone.GRAVEYARD))
        effect = Effects.Pipeline {
            val targeted = gather(CardSource.ChosenTargets)
            run(Effects.May(Effects.CastFromCollectionWithoutPayingCost(targeted, AfterResolveDestination.EXILE)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Anna Pavleeva"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3ceb13f4-ac9e-4ddd-9170-545f8d37b87a.jpg?1783911969"
        ruling("2024-04-12", "The exiled card with cipher grants a triggered ability to the creature it’s encoded on. If that creature loses that ability and subsequently deals combat damage to a player, the triggered ability won’t trigger. However, the exiled card will continue to be encoded on that creature.")
        ruling("2024-04-12", "If the spell you cast has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2024-04-12", "You cast the copy of the card with cipher during the resolution of the triggered ability. Ignore timing restrictions based on the card’s type.")
        ruling("2024-04-12", "If you cast a spell “without paying its mana cost,” you can’t choose to cast it for any alternative costs. You can, however, pay additional costs, such as kicker costs. If the spell has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2024-04-12", "If another player gains control of the creature, that player will control the triggered ability. That player will create a copy of the encoded card and may cast it.")
        ruling("2024-04-12", "The spell with cipher is encoded on the creature as part of that spell’s resolution, just after the spell’s other effects. That card goes directly from the stack to exile. It never goes to the graveyard.")
        ruling("2024-04-12", "If the creature leaves the battlefield, the exiled card will no longer be encoded on any creature. It will stay exiled.")
        ruling("2024-04-12", "If you choose not to cast the copy, or you can’t cast it (perhaps because there are no legal targets available), the copy will cease to exist the next time state-based actions are performed. You won’t get a chance to cast the copy at a later time.")
        ruling("2024-04-12", "You choose whether to cast the target instant or sorcery card as Arcane Heist resolves. If you do, you do so as part of the resolution of Arcane Heist. You can’t wait to cast it later in the turn. Timing restrictions based on the card’s types are ignored.")
        ruling("2024-04-12", "You choose the creature as the spell resolves. The cipher ability doesn’t target that creature.")
        ruling("2024-04-12", "If a creature with an encoded card deals combat damage to more than one player simultaneously (perhaps because some of the combat damage was redirected), the triggered ability will trigger once for each player it deals combat damage to. Each ability will create a copy of the exiled card and allow you to cast it.")
        ruling("2024-04-12", "The copy of the card with cipher is created in and cast from exile.")
        ruling("2024-04-12", "If the spell with cipher doesn’t resolve, none of its effects will happen, including cipher. The card will go to its owner’s graveyard and won’t be encoded on a creature.")
        ruling("2024-04-12", "You can choose only a creature to encode the card onto.")
    }
}
