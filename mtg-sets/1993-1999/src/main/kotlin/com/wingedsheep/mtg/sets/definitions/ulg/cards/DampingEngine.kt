package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.PlayersCantPlayLands
import com.wingedsheep.sdk.scripting.references.Player

val DampingEngine = card("Damping Engine") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "A player who controls more permanents than each other player can't play lands or cast artifact, " +
        "creature, or enchantment spells. That player may sacrifice a permanent of their choice for that " +
        "player to ignore this effect until end of turn."

    val mostPermanents = Conditions.PlayerHasMost(
        Player.You, DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent).count(),
        includeTies = false
    )

    staticAbility {
        ability = PlayersCantPlayLands(
            condition = mostPermanents, conditionFromCaster = true, maySacrificeToIgnore = true
        )
    }

    staticAbility {
        ability = PlayersCantCastSpells(
            affected = Player.Each, spellFilter = GameObjectFilter.ArtifactCreatureOrEnchantment,
            condition = mostPermanents, conditionFromCaster = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "124"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87841977-75ff-49c3-b832-3f0cf48b50b2.jpg?1783946223"
        ruling("2008-08-01", "A player affected by this card can sacrifice a permanent any time they could cast an instant. This is a special action that doesn’t use the stack and can’t be responded to.")
        ruling("2008-08-01", "A player can only sacrifice a permanent to end this effect if they have more permanents than any other player, and they haven’t already sacrificed a permanent to end the effect this turn. The ability to sacrifice a creature is granted by the same effect that is being ended.")
    }
}
