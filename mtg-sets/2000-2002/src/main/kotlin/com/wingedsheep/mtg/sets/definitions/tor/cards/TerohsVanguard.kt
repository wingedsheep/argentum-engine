package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Teroh's Vanguard — Torment #19
 * {3}{W} · Creature — Human Nomad · 2/3
 *
 * Flash
 * Threshold — As long as there are seven or more cards in your graveyard, this creature has "When this
 * creature enters, creatures you control gain protection from black until end of turn."
 *
 * Threshold is judged right after this creature enters (CR 603.6a, 603.10) and not again on resolution:
 * it is not an intervening "if" (CR 603.4).
 * The protected creatures are the ones you control as the ability resolves (CR 611.2c).
 */
val TerohsVanguard = card("Teroh's Vanguard") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Nomad"
    power = 2
    toughness = 3
    oracleText = "Flash\n" +
        "Threshold — As long as there are seven or more cards in your graveyard, this creature " +
        "has \"When this creature enters, creatures you control gain protection from black until " +
        "end of turn.\""

    keywords(Keyword.FLASH)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantTriggeredAbility(
                ability = grantedTriggeredAbility {
                    trigger = Triggers.self.enters()
                    effect = Effects.ForEachInGroup(Filters.Group.creaturesYouControl) {
                        Effects.GrantProtectionFromColor(Color.BLACK, it)
                    }
                    description = "When this creature enters, creatures you control gain protection from black until end of turn."
                },
                filter = GroupFilter.source(),
            ),
            condition = Conditions.CardsInGraveyardAtLeast(7),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "19"
        artist = "Greg Hildebrandt & Tim Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a39f909-7114-4482-8302-b2a56ca9f556.jpg?1783945166"
    }
}
