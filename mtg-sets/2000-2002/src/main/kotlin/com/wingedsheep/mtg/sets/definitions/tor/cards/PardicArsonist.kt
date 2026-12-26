package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Pardic Arsonist — Torment #105
 * {2}{R}{R} · Creature — Human Barbarian · 3/3
 *
 * Threshold — As long as there are seven or more cards in your graveyard, this creature has "When this
 * creature enters, it deals 3 damage to any target."
 *
 * Threshold is judged right after this creature enters (CR 603.6a, 603.10) and not again on resolution:
 * it is not an intervening "if" (CR 603.4).
 */
val PardicArsonist = card("Pardic Arsonist") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Barbarian"
    power = 3
    toughness = 3
    oracleText = "Threshold — As long as there are seven or more cards in your graveyard, this creature " +
        "has \"When this creature enters, it deals 3 damage to any target.\""

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantTriggeredAbility(
                ability = grantedTriggeredAbility {
                    trigger = Triggers.self.enters()
                    val any = target(Targets.Any)
                    effect = Effects.DealDamage(3, any)
                    description = "When this creature enters, it deals 3 damage to any target."
                },
                filter = GroupFilter.source(),
            ),
            condition = Conditions.CardsInGraveyardAtLeast(7),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "105"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c2538fa-2eb7-47ca-a1cf-e5546e26e584.jpg?1783945147"
    }
}
