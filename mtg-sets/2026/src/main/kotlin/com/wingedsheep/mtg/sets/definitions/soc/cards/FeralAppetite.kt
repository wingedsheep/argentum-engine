package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FeralAppetite = card("Feral Appetite") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Attacking Pests you control get +1/+0 and have deathtouch.\n" +
        "{1}{G}: Exile target card from a graveyard. If a creature card is exiled this way, create a 1/1 " +
        "black and green Pest creature token with \"When this token dies, you gain 1 life.\""

    staticAbility {
        ability = ModifyStats(1, 0, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Pest").attacking()))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.DEATHTOUCH, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Pest").attacking()))
    }

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        val t = target(TargetFilter.CardInGraveyard)
        effect = Effects.Exile(t) then Effects.If(
            Conditions.TargetMatchesFilter(GameObjectFilter.Creature.currentlyIn(Zone.EXILE), t),
            then = Effects.CreateToken(
                power = 1, toughness = 1, count = 1,
                creatureTypes = setOf("Pest"),
                colors = setOf(Color.BLACK, Color.GREEN),
                triggeredAbilities = listOf(
                    TriggeredAbility.create(
                        trigger = Triggers.self.dies(),
                        effect = Effects.GainLife(1)
                    )
                ),
                imageUri = "https://cards.scryfall.io/normal/front/c/7/c72ceae7-72d6-41dc-82cc-b86e845d7aa6.jpg?1783903568"
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Michal Ivan"
        flavorText = "Once they were given a taste of bone they wouldn't touch anything else."
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69dda877-c176-456c-8cd8-5a1ea288e4c9.jpg?1783903853"
    }
}
