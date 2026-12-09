package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.PlayersCantPlayLands
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Ward of Bones
 * {6}
 * Artifact
 *
 * Each opponent who controls more creatures than you can't cast creature spells. The same is true
 * for artifacts and enchantments.
 * Each opponent who controls more lands than you can't play lands.
 *
 * Four player-relative locks. Each condition is read from the restricted opponent's seat
 * (`conditionFromCaster`), so "you" is that opponent and [Player.ControllerOfSource] is Ward's
 * controller: every opponent is compared on their own count. An artifact creature spell is
 * stopped if either its creature or its artifact lock applies.
 */
private fun controlsMoreThanWardController(filter: GameObjectFilter) = Conditions.CompareAmounts(
    DynamicAmounts.battlefield(Player.You, filter).count(),
    ComparisonOperator.GT,
    DynamicAmounts.battlefield(Player.ControllerOfSource, filter).count(),
)

val WardOfBones = card("Ward of Bones") {
    manaCost = "{6}"
    typeLine = "Artifact"
    oracleText = "Each opponent who controls more creatures than you can't cast creature spells. " +
        "The same is true for artifacts and enchantments.\n" +
        "Each opponent who controls more lands than you can't play lands."

    for (type in listOf(GameObjectFilter.Creature, GameObjectFilter.Artifact, GameObjectFilter.Enchantment)) {
        staticAbility {
            ability = PlayersCantCastSpells(
                affected = Player.EachOpponent,
                spellFilter = type,
                condition = controlsMoreThanWardController(type),
                conditionFromCaster = true,
            )
        }
    }
    staticAbility {
        ability = PlayersCantPlayLands(
            affected = Player.EachOpponent,
            condition = controlsMoreThanWardController(GameObjectFilter.Land),
            conditionFromCaster = true,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "174"
        artist = "David Martin"
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a271351e-5d5e-443b-99a4-ebdc8a3c4923.jpg?1783942655"

        ruling("2008-08-01", "Spelling this out completely: — Each opponent who controls more creatures than you can't play creature cards. — Each opponent who controls more artifacts than you can't play artifact cards. — Each opponent who controls more enchantments than you can't play enchantment cards. — Each opponent who controls more lands than you can't play land cards.")
    }
}
