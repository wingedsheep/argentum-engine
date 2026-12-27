package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TheCaldaia = card("The Caldaia") {
    colorIdentity = ""
    typeLine = "Plane — Capenna"
    oracleText = "Creature spells you cast from your hand have blitz {3}. (If you cast a spell for its blitz cost, it gains haste and \"When this creature dies, draw a card.\" Sacrifice it at the beginning of the next end step.)\nWhenever chaos ensues, return target creature card from your graveyard to your hand."

    staticAbility {
        ability = GrantKeywordToOwnSpells(
            Keyword.BLITZ, GameObjectFilter.Creature, fromZone = Zone.HAND, keywordCost = ManaCost.parse("{3}")
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.ReturnToHandFromGraveyard(target(TargetFilter.CreatureInYourGraveyard))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "47"
        artist = "Julian Kok Joon Wen"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de4c566d-85ef-49af-a5cb-bcfa4aaba245.jpg?1783917282"
        ruling("2022-04-29", "If a creature enters the battlefield as a copy of or becomes a copy of a creature whose blitz cost was paid, the copy won't have haste, won't be sacrificed, and its controller won't draw a card when it dies.")
        ruling("2022-04-29", "You don't have to attack with the creature with blitz unless another ability says you do.")
        ruling("2022-04-29", "If you choose to pay the blitz cost rather than the mana cost, you're still casting the spell. It goes on the stack and can be responded to and countered. You can cast a creature spell for its blitz cost only if you could cast that creature spell. Most of the time, this means during your main phase when the stack is empty.")
        ruling("2022-04-29", "If you pay the blitz cost to cast a creature spell, that permanent will be sacrificed only if it's still on the battlefield when that triggered ability resolves. If it dies or goes to another zone before then, it will stay where it is.")
        ruling("2022-04-29", "The triggered ability that lets its controller draw a card triggers when it dies for any reason, not just when you sacrifice it during the end step.")
        ruling("2023-04-14", "If a creature enters the battlefield as a copy of or becomes a copy of a creature whose blitz cost was paid, the copy won’t have haste, won’t be sacrificed, and its controller won’t draw a card when it dies.")
        ruling("2023-04-14", "If you pay the blitz cost to cast a creature spell, that permanent will be sacrificed only if it’s still on the battlefield when that triggered ability resolves. If it dies or goes to another zone before then, it will stay where it is.")
        ruling("2023-04-14", "If you choose to pay the blitz cost rather than the mana cost, you’re still casting the spell. It goes on the stack and can be responded to and countered. You can cast a creature spell for its blitz cost only if you could cast that creature spell. Most of the time, this means during your main phase when the stack is empty.")
        ruling("2023-04-14", "The triggered ability that lets the creature’s controller draw a card triggers when it dies for any reason, not just when you sacrifice it during the end step.")
        ruling("2023-04-14", "You don’t have to attack with the creature with blitz unless another ability says you do.")
    }
}
