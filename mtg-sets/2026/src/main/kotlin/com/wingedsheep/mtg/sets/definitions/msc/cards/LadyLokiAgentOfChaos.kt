package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount

val LadyLokiAgentOfChaos = card("Lady Loki, Agent of Chaos") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — God Sorcerer Villain"
    power = 5
    toughness = 5
    oracleText = "Whenever you cast your first instant, sorcery, or Villain spell each turn, exile it, then exile " +
        "cards from the top of your library until you exile a nonland card. Lady Loki deals damage to each " +
        "opponent equal to the difference between that spell's mana value and that nonland card's mana " +
        "value. You may cast that card without paying its mana cost."

    val spells = GameObjectFilter.InstantOrSorcery or GameObjectFilter.Any.withSubtype("Villain")

    triggeredAbility {
        trigger = Triggers.you.casts(spells)
        triggerRestriction = Conditions.YouCastFirstSpellOfTypeThisTurn(spells)
        effect = Effects.ExileTriggeringSpell() then Effects.Pipeline {
            val (hit, cards) = gatherUntilMatch(GameObjectFilter.Nonland)
            exile(cards)
            val first = DynamicAmounts.triggeringSpellManaValue()
            val second = DynamicAmounts.manaValueOf(hit)
            val difference = DynamicAmount.Subtract(DynamicAmounts.max(first, second), DynamicAmounts.min(first, second))
            run(Effects.If(Conditions.CollectionContainsMatch(hit), Effects.DealDamage(difference, EffectTarget.PlayerRef(Player.EachOpponent))))
            castOneForFree(hit)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "54"
        artist = "Marta Nael"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44ac85d4-0429-4813-b7fe-eed1f6575b7d.jpg?1783903283"
    }
}
