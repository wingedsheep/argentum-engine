package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.IncrementAbilityResolutionCountEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SaintTraftAndRemKarolus = card("Saint Traft and Rem Karolus") {
    manaCost = "{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Spirit Human"
    power = 3
    toughness = 4
    oracleText = "Whenever Saint Traft and Rem Karolus becomes tapped, create a 1/1 red Human creature token if " +
        "this is the first time this ability has resolved this turn. If it's the second time, create a 1/1 " +
        "blue Spirit creature token with flying. If it's the third time, create a 4/4 white Angel creature " +
        "token with flying.\n" +
        "Whenever you cast a spell that has convoke, untap Saint Traft and Rem Karolus."

    triggeredAbility {
        trigger = Triggers.self.becomesTapped()
        effect = IncrementAbilityResolutionCountEffect then
            Effects.If(Conditions.CompareAmounts(DynamicAmounts.abilityResolutionsThisTurn(), ComparisonOperator.EQ, 1), Effects.CreateToken(
                power = 1, toughness = 1, count = 1,
                creatureTypes = setOf("Human"),
                colors = setOf(Color.RED),
                imageUri = "https://cards.scryfall.io/normal/front/4/8/488aed96-1961-4919-a2e2-ff6ccdc7abb3.jpg?1783916647"
            )) then
            Effects.If(Conditions.CompareAmounts(DynamicAmounts.abilityResolutionsThisTurn(), ComparisonOperator.EQ, 2), Effects.CreateToken(
                power = 1, toughness = 1, count = 1,
                creatureTypes = setOf("Spirit"),
                colors = setOf(Color.BLUE),
                keywords = setOf(Keyword.FLYING),
                imageUri = "https://cards.scryfall.io/normal/front/7/8/78baf1de-8fde-4162-beeb-425e38fb5f8c.jpg?1783916651"
            )) then
            Effects.If(Conditions.CompareAmounts(DynamicAmounts.abilityResolutionsThisTurn(), ComparisonOperator.EQ, 3), Effects.CreateToken(
                power = 4, toughness = 4, count = 1,
                creatureTypes = setOf("Angel"),
                colors = setOf(Color.WHITE),
                keywords = setOf(Keyword.FLYING),
                imageUri = "https://cards.scryfall.io/normal/front/6/6/663333ab-4e92-4290-b4e2-65f3f173e53f.jpg?1783916655"
            ))
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withKeyword(Keyword.CONVOKE))
        effect = Effects.Untap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "9"
        artist = "Lucas Graciano"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55a45de4-cc76-4aa0-a1dc-24df8e495215.jpg?1783917291"
        ruling("2023-04-14", "If it’s the fourth or subsequent time the first ability has resolved in a turn, nothing happens.")
        ruling("2023-04-14", "The last ability of Saint Traft and Rem Karolus will trigger whether you tapped any creatures to pay for the spell or not, as long as it has convoke.")
    }
}
