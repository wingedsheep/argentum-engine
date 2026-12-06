package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Quest for Ula's Temple
 * {U}
 * Enchantment
 *
 * At the beginning of your upkeep, you may look at the top card of your library. If it's a
 * creature card, you may reveal it and put a quest counter on this enchantment.
 * At the beginning of each end step, if there are three or more quest counters on this
 * enchantment, you may put a Kraken, Leviathan, Octopus, or Serpent creature card from your hand
 * onto the battlefield.
 *
 * The optional trigger is the "you may look". The looked-at card is narrowed to creature cards;
 * choosing it is the "you may reveal it", and only a chosen (revealed) card earns the counter.
 * Nothing moves the card, so it stays on top of the library in every case, as the ruling says.
 */
val QuestForUlasTemple = card("Quest for Ula's Temple") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, you may look at the top card of your library. " +
        "If it's a creature card, you may reveal it and put a quest counter on this enchantment.\n" +
        "At the beginning of each end step, if there are three or more quest counters on this " +
        "enchantment, you may put a Kraken, Leviathan, Octopus, or Serpent creature card from your " +
        "hand onto the battlefield."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        optional = true
        effect = Effects.Pipeline {
            val looked = gather(CardSource.TopOfLibrary(1))
            // showAllCards: you see the top card even when it isn't a creature (nothing selectable).
            val revealed = chooseUpTo(
                1,
                from = looked,
                filter = GameObjectFilter.Creature,
                selectedLabel = "Reveal it and put a quest counter",
                remainderLabel = "Keep it hidden",
                showAllCards = true
            )
            reveal(revealed, revealToSelf = false)
            ifNotEmpty(revealed) {
                run(Effects.AddCounters(CounterType.QUEST, 1, EffectTarget.Self))
            }
        }
        description = "At the beginning of your upkeep, you may look at the top card of your " +
            "library. If it's a creature card, you may reveal it and put a quest counter on this " +
            "enchantment."
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.SourceCounterCountAtLeast(CounterType.QUEST, 3)
        effect = Patterns.Hand.putFromHand(
            filter = GameObjectFilter.Creature.withAnySubtype("Kraken", "Leviathan", "Octopus", "Serpent"),
            prompt = "You may put a Kraken, Leviathan, Octopus, or Serpent creature card onto the battlefield"
        )
        description = "At the beginning of each end step, if there are three or more quest counters " +
            "on this enchantment, you may put a Kraken, Leviathan, Octopus, or Serpent creature card " +
            "from your hand onto the battlefield."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77983bbf-6761-4126-82b4-bdcdd6b8e1dc.jpg"
        ruling("2010-03-01", "When the first ability resolves, you may look at the top card of your library. If you don't, nothing happens. If you look at it and it's not a creature card, it simply stays hidden. If you look at it and it is a creature card, you may reveal it and put a quest counter on Quest for Ula's Temple, or you may choose to leave it hidden. In all cases, the card remains on top of your library.")
        ruling("2010-03-01", "If an ability (from Future Sight or Oracle of Mul Daya, for example) causes you to play with the top card of your library revealed, you may still put a quest counter on Quest for Ula's Temple when the first ability resolves if the top card of your library is a creature card.")
        ruling("2010-03-01", "Although the first ability triggers only on your turn, the second ability may trigger each turn.")
    }
}
