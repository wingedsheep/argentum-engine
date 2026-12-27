package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SmellerbeeRebelFighter = card("Smellerbee, Rebel Fighter") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Rebel Ally"
    power = 3
    toughness = 3
    oracleText = "First strike\n" +
        "Other creatures you control have haste.\n" +
        "Whenever Smellerbee attacks, you may discard your hand. If you do, draw cards equal to the number " +
        "of attacking creatures."

    keywords(Keyword.FIRST_STRIKE)

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter(GameObjectFilter.Creature.youControl().notSourceItself()))
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.May(Effects.IfYouDo(
            Patterns.Hand.discardHand(EffectTarget.Controller),
            Effects.DrawCards(DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.attacking()).count()),
            // Discarding an empty hand still satisfies the cost.
            successCriterion = SuccessCriterion.Always
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "125"
        artist = "Enishi"
        flavorText = "\"As long as I'm confident with who I am, it doesn't matter what other people think.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5aef6ece-929b-4636-b32e-58f91741b869.jpg?1783904817"
    }
}
