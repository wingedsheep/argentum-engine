package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NamorAtlanteanKing = card("Namor, Atlantean King") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Mutant Merfolk Noble"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Whenever you cast a noncreature spell, create a 1/1 blue Merfolk creature token.\n" +
        "Whenever Namor attacks a player who has more life than you, other creatures you control attacking " +
        "that player get +2/+0 until end of turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Merfolk"),
            colors = setOf(Color.BLUE),
            imageUri = "https://cards.scryfall.io/normal/front/7/f/7f7a4f95-f12b-4c28-a6f7-f3c64364abba.jpg?1783902797"
        )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks(setOf(AttackPredicate.DefenderIsPlayer))
        triggerRestriction = Conditions.CompareAmounts(
            DynamicAmounts.lifeTotal(Player.DefendingPlayer), ComparisonOperator.GT, DynamicAmounts.lifeTotal(Player.You)
        )
        val samePlayer = GameObjectFilter.Creature.youControl()
            .attackingPlayer(EffectTarget.PlayerRef(Player.DefendingPlayer))
        effect = Patterns.Group.modifyStatsForAll(2, 0, GroupFilter(samePlayer, excludeSelf = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "88"
        artist = "Mintautas Šukys"
        flavorText = "\"IMPERIUS REX!\""
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b06f1aa-53f1-49e1-b9f7-e4b489ef7d55.jpg?1783903268"
    }
}
