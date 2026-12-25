package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val LieutenantNyotaUhura = card("Lieutenant Nyota Uhura") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Officer"
    power = 2
    toughness = 3
    oracleText = "Strange new worlds — {4}, {T}: Target opponent exiles the top X cards of their library, where X " +
        "is the number of differently named lands you control. You may cast an instant or sorcery spell " +
        "from among them without paying its mana cost. Then that player puts the rest on the bottom of " +
        "their library in a random order."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        target(Targets.Opponent)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(DynamicAmounts.differentlyNamedLandsYouControl(), player = Player.TargetOpponent))
            exile(cards)
            val choice = chooseSpell(cards, filter = GameObjectFilter.Instant or GameObjectFilter.Sorcery)
            val cast = runStoringCollection { key ->
                Effects.CastFromCollectionWithoutPayingCost(choice, storeCastTo = key)
            }
            toLibraryBottom(exclude(cards, cast), Player.TargetOpponent, order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46"
        artist = "Lie Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f932b20-3f3e-4f59-ab82-46733e3f54b9.jpg?1793281206"
        ruling("2026-10-07", "To determine the number of differently named lands you control, count each land you control once, but only if its English name isn't exactly the same as another land you've already counted this way.")
        ruling("2026-10-07", "If you cast a spell \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2026-10-07", "If a spell you cast has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
    }
}
