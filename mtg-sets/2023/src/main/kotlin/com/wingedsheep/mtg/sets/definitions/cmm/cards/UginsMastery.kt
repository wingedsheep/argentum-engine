package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.references.Player

val UginsMastery = card("Ugin's Mastery") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Enchantment"
    oracleText = "Whenever you cast a colorless creature spell, manifest the top card of your library. (Put it onto " +
        "the battlefield face down as a 2/2 creature. Turn it face up any time for its mana cost if it's a " +
        "creature card.)\n" +
        "Whenever you attack with creatures with total power 6 or greater, you may turn a face-down " +
        "creature you control face up."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Creature.withCardPredicate(CardPredicate.IsColorless))
        effect = Patterns.Library.manifest()
    }

    triggeredAbility {
        trigger = Triggers.you.attacks()
        triggerRestriction = Conditions.CompareAmounts(DynamicAmounts.triggeringAttackersTotalPower(), ComparisonOperator.GTE, 6)
        effect = Effects.Pipeline {
            val creatures = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Creature.faceDown()))
            val chosen = chooseUpTo(1, creatures, prompt = "Choose a face-down creature to turn face up")
            turnFaceUp(chosen)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "718"
        artist = "David Astruga"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42991890-731c-4e6a-b0c5-57d6217029ab.jpg?1783915486"
        ruling("2023-07-28", "Because face-down creatures don't have names, they can't have the same name as any other creature, even another face-down creature.")
        ruling("2023-07-28", "If a face-down permanent you control leaves the battlefield, you must reveal it. You must also reveal all face-down spells and permanents you control if you leave the game or if the game ends.")
        ruling("2023-07-28", "You can look at a face-down permanent you control any time. You can't look at face-down permanents you don't control unless an effect allows you to or instructs you to.")
        ruling("2023-07-28", "Because the permanent is on the battlefield both before and after it's turned face up, turning a permanent face up doesn't cause any enters-the-battlefield abilities to trigger.")
        ruling("2023-07-28", "If a double-faced card is manifested, it will be put onto the battlefield face down. While face down, a transforming double-faced card can't transform or convert. If the front face of a face down double-faced card is a creature card, you can turn it face up by paying its mana cost. If you do, its front face will be up.")
        ruling("2023-07-28", "You must ensure that your face-down spells and permanents can easily be differentiated from each other. You're not allowed to mix up the cards that represent them on the battlefield to confuse other players. The order they entered the battlefield should remain clear. Common methods for indicating this include using markers or dice, or simply placing them in order on the battlefield. You must also track how each became face down (manifested, cast face down using the morph ability, and so on).")
        ruling("2023-07-28", "Turning a permanent face up or face down doesn't change whether that permanent is tapped or untapped.")
        ruling("2023-07-28", "If a manifested creature would have morph if it were face up, you may also turn it face up by paying its morph cost.")
        ruling("2023-07-28", "Any time you have priority, you may turn a manifested creature face up by revealing that it's a creature card (ignoring any copy effects or type-changing effects that might be applying to it) and paying its mana cost. This is a special action. It doesn't use the stack and can't be responded to.")
        ruling("2023-07-28", "If something tries to turn a face-down instant or sorcery card on the battlefield face up, reveal that card to show all players it's an instant or sorcery card. The permanent remains on the battlefield face down. Abilities that trigger when a permanent turns face up won't trigger, because even though you revealed the card, it never turned face up.")
        ruling("2023-07-28", "Unlike a face-down creature that was cast using the morph ability, a manifested creature may still be turned face up after it loses its abilities if it's a creature card.")
        ruling("2023-07-28", "The face-down permanent is a 2/2 creature with no name, mana cost, creature types, or abilities. It's colorless and has a mana value of 0. Other effects that apply to the permanent can still grant or change any of these characteristics.")
        ruling("2023-07-28", "A permanent that turns face up or face down changes characteristics but is otherwise the same permanent. Spells and abilities that were targeting that permanent, as well as Auras and Equipment that were attached to the permanent, aren't affected.")
    }
}
