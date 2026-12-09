package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.CardNumericProperty
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

/**
 * Desecrator Hag — Eventide #119
 * {2}{B/G}{B/G} · Creature — Hag · 2/2
 *
 * When this creature enters, return to your hand the creature card in your graveyard with the
 * greatest power. If two or more cards are tied for greatest power, you choose one of them.
 *
 * Not targeted (ruling): the card is decided as the trigger resolves. The graveyard's creature
 * cards are gathered narrowed to those whose power equals the greatest power among creature cards
 * in your graveyard — both reads use the off-battlefield stat path, so a characteristic-defining
 * `*` power counts in the graveyard (ruling). One survivor returns on its own; a tie asks you to
 * choose one. No creature card in your graveyard returns nothing.
 */
val DesecratorHag = card("Desecrator Hag") {
    manaCost = "{2}{B/G}{B/G}"
    colorIdentity = "BG"
    typeLine = "Creature — Hag"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, return to your hand the creature card in your graveyard with " +
        "the greatest power. If two or more cards are tied for greatest power, you choose one of them."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val greatestPower = DynamicAmounts.zone(Player.You, Zone.GRAVEYARD, GameObjectFilter.Creature).maxPower()
            val strongest = gather(
                CardSource.FromZone(
                    Zone.GRAVEYARD,
                    Player.You,
                    GameObjectFilter.Creature.compareNumericProperty(
                        CardNumericProperty.POWER,
                        ComparisonOperator.EQ,
                        greatestPower
                    )
                )
            )
            val returned = chooseExactly(
                1,
                from = strongest,
                prompt = "Choose a creature card with the greatest power to return to your hand"
            )
            toHand(returned)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "119"
        artist = "Fred Harper"
        flavorText = "Loose earth is not a burial but an appetizer."
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74d2e092-c805-447c-b784-1896b69524e0.jpg?1783942668"
        ruling(
            "2008-08-01",
            "This ability doesn't target a card. It will determine which card is returned to your hand as it " +
                "resolves. If there's a tie, you choose which of the tied cards to return to your hand at that time."
        )
        ruling(
            "2008-08-01",
            "If the creature card has \"*\" in its power or toughness, the ability that defines \"*\" works in all zones."
        )
    }
}
