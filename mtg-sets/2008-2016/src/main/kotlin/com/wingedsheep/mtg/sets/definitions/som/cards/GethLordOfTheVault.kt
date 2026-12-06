package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Geth, Lord of the Vault
 * {4}{B}{B}
 * Legendary Creature — Phyrexian Zombie
 * 5/5
 *
 * Intimidate
 * {X}{B}: Put target artifact or creature card with mana value X from an opponent's graveyard
 * onto the battlefield tapped under your control. Then that player mills X cards.
 *
 * - X is fixed as the ability is activated, so `manaValueEqualsX()` constrains the target and the
 *   mill reads the same X — not the card's mana value (they're equal anyway, and an {X} card in a
 *   graveyard has mana value 0, so X must be 0 to take it).
 * - "That player" is the target card's owner; ownership doesn't change when Geth takes control,
 *   so `Player.OwnerOf` still names the opponent after the card is on the battlefield.
 * - If the target is gone on resolution the ability doesn't resolve, so no one mills.
 */
val GethLordOfTheVault = card("Geth, Lord of the Vault") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Phyrexian Zombie"
    power = 5
    toughness = 5
    oracleText = "Intimidate (This creature can't be blocked except by artifact creatures and/or " +
        "creatures that share a color with it.)\n" +
        "{X}{B}: Put target artifact or creature card with mana value X from an opponent's graveyard " +
        "onto the battlefield tapped under your control. Then that player mills X cards."

    keywords(Keyword.INTIMIDATE)

    activatedAbility {
        cost = Costs.Mana("{X}{B}")
        val t = target(
            TargetFilter(
                GameObjectFilter.CreatureOrArtifact.ownedByOpponent().manaValueEqualsX(),
                zone = Zone.GRAVEYARD,
            )
        )
        effect = Effects.Move(
            t,
            Zone.BATTLEFIELD,
            placement = ZonePlacement.Tapped,
            controllerOverride = EffectTarget.Controller,
        ) then Patterns.Library.mill(
            DynamicAmounts.xValue(),
            EffectTarget.PlayerRef(Player.OwnerOf("target card")),
        )
        description = "{X}{B}: Put target artifact or creature card with mana value X from an " +
            "opponent's graveyard onto the battlefield tapped under your control. Then that player " +
            "mills X cards."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "64"
        artist = "Whit Brachna"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fed31f2f-370d-4bbe-aa57-82249ed1b4d4.jpg?1783941732"
        ruling("2020-08-07", "If a card in a player's graveyard has {X} in its mana cost, X is considered to be 0.")
        ruling(
            "2020-08-07",
            "The target card must have mana value exactly X. You can't overpay to have the player mill more cards."
        )
    }
}
