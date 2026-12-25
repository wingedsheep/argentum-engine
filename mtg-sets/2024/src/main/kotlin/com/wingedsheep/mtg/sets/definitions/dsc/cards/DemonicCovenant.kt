package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DemonicCovenant = card("Demonic Covenant") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Kindred Enchantment — Demon"
    oracleText = "Whenever one or more Demons you control attack a player, you draw a card and lose 1 life.\n" +
        "At the beginning of your end step, create a 5/5 black Demon creature token with flying, then mill " +
        "two cards. If two cards that share all their card types were milled this way, sacrifice this " +
        "enchantment."

    triggeredAbility {
        trigger = Triggers.you.attacksAPlayer(GameObjectFilter.Creature.youControl().withSubtype("Demon"))
        effect = Effects.DrawCards(1) then Effects.LoseLife(1, EffectTarget.Controller)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.CreateToken(
            power = 5, toughness = 5, count = 1,
            creatureTypes = setOf("Demon"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/6/6/66f75b9d-b1e2-42e3-8a74-f596ae16996c.jpg?1783909279"
        ) then Effects.Pipeline {
            val milled = mill(2)
            val first = storeEntity(milled.asTarget)
            val second = storeEntity(milled.asTarget(1))
            val both = DynamicAmounts.distinctCardTypesIn(milled)
            run(Effects.If(
                Conditions.All(
                    Conditions.CompareAmounts(milled.count, ComparisonOperator.EQ, 2),
                    Conditions.CompareAmounts(DynamicAmounts.distinctCardTypesIn(first), ComparisonOperator.EQ, both),
                    Conditions.CompareAmounts(DynamicAmounts.distinctCardTypesIn(second), ComparisonOperator.EQ, both)
                ),
                SacrificeSelfEffect
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "L.A. Draws"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90e9b488-37fd-42db-b0f2-b6c5a15a6e36.jpg?1783909658"
        ruling("2024-09-20", "Demonic Covenant's first ability will trigger once for each player you attack with one or more Demons.")
        ruling("2024-09-20", "The card types in Magic include artifact, battle, creature, enchantment, instant, kindred, land, planeswalker, and sorcery. Legendary, basic, and snow are supertypes, not card types; Horror and Room are subtypes, not card types.")
        ruling("2024-09-20", "Demonic Covenant's last ability will only cause you to sacrifice Demonic Covenant if both cards have the exact same combination of card types. Supertypes and subtypes are not taken into account.")
        ruling("2024-09-20", "Creatures that enter attacking are never declared as attackers, and as such, they won't cause Demonic Covenant's first ability to trigger.")
    }
}
