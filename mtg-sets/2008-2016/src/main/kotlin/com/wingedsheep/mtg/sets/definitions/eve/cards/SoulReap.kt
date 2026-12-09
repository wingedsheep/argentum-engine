package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Soul Reap
 * {1}{B}
 * Sorcery
 * Destroy target nongreen creature. Its controller loses 3 life if you've cast another black spell
 * this turn.
 *
 * "Another" drops Soul Reap's own cast record (`excludeSelf`). "Its controller" is the destroyed
 * creature's last-known controller — `Player.ControllerOf` reads the snapshot taken as it left the
 * battlefield, not the owner whose graveyard it lands in.
 */
val SoulReap = card("Soul Reap") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy target nongreen creature. Its controller loses 3 life if you've cast another " +
        "black spell this turn."

    spell {
        val t = target(TargetFilter.Creature.notColor(Color.GREEN))
        effect = Effects.Destroy(t) then Effects.If(
            condition = Conditions.CompareAmounts(
                DynamicAmounts.spellsCastThisTurn(
                    filter = GameObjectFilter.Any.withColor(Color.BLACK),
                    excludeSelf = true,
                ),
                ComparisonOperator.GTE,
                1,
            ),
            then = Effects.LoseLife(3, EffectTarget.PlayerRef(Player.ControllerOf("target creature"))),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "44"
        artist = "Izzy"
        flavorText = "Their thoughtweft carried Darial's last thoughts back to his doun. They sorely wished it had not."
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e2a129e2-bed5-4ee7-b223-851452f72682.jpg?1783942686"
    }
}
