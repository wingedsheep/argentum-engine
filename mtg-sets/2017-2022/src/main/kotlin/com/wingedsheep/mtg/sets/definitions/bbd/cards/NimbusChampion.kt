package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val NimbusChampion = card("Nimbus Champion") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Avatar Warrior"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever this creature attacks, you may return target creature to its owner's hand if that creature's power is less than or equal to the number of Warriors your team controls."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val creature = target(TargetFilter.Creature)
        val warriors = DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Permanent.withSubtype(Subtype.WARRIOR).yourTeamControls())
        effect = Effects.If(
            condition = Conditions.CompareAmounts(DynamicAmounts.powerOf(creature), ComparisonOperator.LTE, warriors.count()),
            then = Effects.May(Effects.ReturnToHand(creature))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "37"
        artist = "Anastasia Ovchinnikova"
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b247847-25d9-4220-bd7b-1db9df445ec8.jpg?1783934865"
        ruling("2018-06-08", "Nimbus Champion’s ability can target any creature. Whether that creature is returned to its owner’s hand is determined as the ability resolves.")
    }
}
