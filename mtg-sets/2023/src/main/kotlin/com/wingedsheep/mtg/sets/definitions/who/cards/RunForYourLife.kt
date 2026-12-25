package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RunForYourLife = card("Run for Your Life") {
    manaCost = "{U}{R}"
    colorIdentity = "UR"
    typeLine = "Instant"
    oracleText = "One or two target creatures each gain haste until end of turn. They can't be blocked this turn " +
        "except by creatures with haste.\n" +
        "Escape—{2}{U}{R}, Exile four other cards from your graveyard. (You may cast this card from your " +
        "graveyard for its escape cost.)"

    spell {
        targets(TargetFilter.Creature, count = 2, minCount = 1)
        effect = Effects.ForEachTarget(
            Effects.GrantKeyword(Keyword.HASTE, EffectTarget.ContextTarget(0)),
            Effects.GrantCantBeBlockedExceptBy(EffectTarget.ContextTarget(0), GameObjectFilter.Creature.withKeyword(Keyword.HASTE))
        )
    }

    keywordAbility(KeywordAbility.escape("{2}{U}{R}", Costs.additional.ExileOtherCards(4)))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "154"
        artist = "Fang Xinyu"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95452998-7196-4a9b-b8a3-93cb3ec24f93.jpg?1783914626"
        ruling("2023-10-13", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as an escape cost), add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was and no matter whether an alternative cost was paid.")
        ruling("2023-10-13", "Once you begin casting a spell with escape, it immediately moves to the stack. Players can't take any other actions until you're done casting the spell.")
        ruling("2023-10-13", "If a card has multiple abilities giving you permission to cast it, such as two escape abilities or an escape ability and a flashback ability, you choose which one to apply. The others have no effect.")
        ruling("2023-10-13", "If you cast a spell with its escape permission, you can't choose to apply any other alternative costs or to cast it without paying its mana cost. If it has any additional costs, you must pay those.")
    }
}
