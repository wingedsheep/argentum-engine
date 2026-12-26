package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Gloomdrifter — Torment #61
 * {3}{B} · Creature — Zombie Minion · 2/2
 *
 * Flying
 * Threshold — As long as there are seven or more cards in your graveyard, this creature has "When this
 * creature enters, nonblack creatures get -2/-2 until end of turn."
 *
 * Threshold is judged right after this creature enters (CR 603.6a, 603.10) and not again on resolution:
 * it is not an intervening "if" (CR 603.4).
 * Every player's nonblack creatures are affected, as they are when the ability resolves (CR 611.2c).
 */
val Gloomdrifter = card("Gloomdrifter") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Minion"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Threshold — As long as there are seven or more cards in your graveyard, this creature " +
        "has \"When this creature enters, nonblack creatures get -2/-2 until end of turn.\""

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantTriggeredAbility(
                ability = grantedTriggeredAbility {
                    trigger = Triggers.self.enters()
                    effect = Patterns.Group.modifyStatsForAll(
                        -2, -2,
                        GroupFilter(GameObjectFilter.Creature.notColor(Color.BLACK)),
                    )
                    description = "When this creature enters, nonblack creatures get -2/-2 until end of turn."
                },
                filter = GroupFilter.source(),
            ),
            condition = Conditions.CardsInGraveyardAtLeast(7),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "61"
        artist = "Adam Rex"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/baaf8c24-3f5e-4ea5-941b-40ad1299af39.jpg?1783945157"
    }
}
