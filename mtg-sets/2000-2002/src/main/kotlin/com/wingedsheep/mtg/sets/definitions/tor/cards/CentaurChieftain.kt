package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Centaur Chieftain — Torment #122
 * {3}{G} · Creature — Centaur · 3/3
 *
 * Haste
 * Threshold — As long as there are seven or more cards in your graveyard, this creature has "When this
 * creature enters, creatures you control get +1/+1 and gain trample until end of turn."
 *
 * The creature has to have the ability right after it enters (CR 603.6a). Nothing checks the graveyard
 * again as the ability resolves, so this is a granted ability and not an intervening "if".
 */
val CentaurChieftain = card("Centaur Chieftain") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Centaur"
    power = 3
    toughness = 3
    oracleText = "Haste\n" +
        "Threshold — As long as there are seven or more cards in your graveyard, this creature has \"When " +
        "this creature enters, creatures you control get +1/+1 and gain trample until end of turn.\""

    keywords(Keyword.HASTE)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantTriggeredAbility(
                ability = grantedTriggeredAbility {
                    trigger = Triggers.self.enters()
                    effect = Patterns.Group.pumpAndGrantToAll(
                        1, 1, Keyword.TRAMPLE, Filters.Group.creaturesYouControl
                    )
                    description = "When this creature enters, creatures you control get +1/+1 and gain trample " +
                        "until end of turn."
                },
                filter = GroupFilter.source(),
            ),
            condition = Conditions.CardsInGraveyardAtLeast(7),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "122"
        artist = "Justin Sweet"
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a8fa0a57-e7eb-454e-9527-3db702b54935.jpg?1783945143"
        ruling(
            "2016-06-08",
            "All creatures under your control when Centaur Chieftain's triggered ability resolves are affected, " +
                "including Centaur Chieftain itself. Ones that come under your control or become creatures later " +
                "in the turn are not."
        )
        ruling(
            "2016-06-08",
            "If you don't have enough cards in your graveyard at the moment Centaur Chieftain enters the " +
                "battlefield, its threshold ability won't trigger. If the number of cards in your graveyard " +
                "changes and Centaur Chieftain loses the ability once it has triggered, the ability will still " +
                "resolve."
        )
    }
}
