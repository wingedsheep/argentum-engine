package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OmarthisGhostfireInitiate = card("Omarthis, Ghostfire Initiate") {
    manaCost = "{X}{X}"
    colorIdentity = ""
    typeLine = "Legendary Creature — Spirit Snake"
    power = 0
    toughness = 0
    oracleText = "Omarthis enters with X +1/+1 counters on it.\n" +
        "Whenever you put one or more +1/+1 counters on another colorless creature, you may put a +1/+1 " +
        "counter on Omarthis.\n" +
        "When Omarthis dies, manifest a number of cards from the top of your library equal to the number " +
        "of counters on it."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.castX()))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withCardPredicate(CardPredicate.IsColorless).notSourceItself()).getsCounters(CounterType.PLUS_ONE_PLUS_ONE, by = Player.You)
        optional = true
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Patterns.Library.manifest(DynamicAmounts.lastKnownCounterCount())
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "708"
        artist = "Brent Hollowell"
        imageUri = "https://cards.scryfall.io/normal/front/9/8/985e16ac-8e0f-4e2e-9b74-d6a77dddf274.jpg?1783915491"
        ruling("2023-07-28", "Turning a permanent face up or face down doesn't change whether that permanent is tapped or untapped.")
        ruling("2023-07-28", "If Omarthis, Ghostfire Initiate's last ability causes its controller to manifest multiple cards, those cards are manifested one at a time.")
        ruling("2023-07-28", "The face-down permanent is a 2/2 creature with no name, mana cost, creature types, or abilities. It's colorless and has a mana value of 0. Other effects that apply to the permanent can still grant or change any of these characteristics.")
        ruling("2023-07-28", "If a manifested creature would have morph if it were face up, you may also turn it face up by paying its morph cost.")
        ruling("2023-07-28", "Unlike a face-down creature that was cast using the morph ability, a manifested creature may still be turned face up after it loses its abilities if it's a creature card.")
        ruling("2023-07-28", "You can look at a face-down permanent you control any time. You can't look at face-down permanents you don't control unless an effect allows you to or instructs you to.")
        ruling("2023-07-28", " If a double-faced card is manifested, it will be put onto the battlefield face down. While face down, a transforming double-faced card can't transform or convert. If the front face of a face down double-faced card is a creature card, you can turn it face up by paying its mana cost. If you do, its front face will be up.")
        ruling("2023-07-28", "If a face-down permanent you control leaves the battlefield, you must reveal it. You must also reveal all face-down spells and permanents you control if you leave the game or if the game ends.")
        ruling("2023-07-28", "If something tries to turn a face-down instant or sorcery card on the battlefield face up, reveal that card to show all players it's an instant or sorcery card. The permanent remains on the battlefield face down. Abilities that trigger when a permanent turns face up won't trigger, because even though you revealed the card, it never turned face up.")
        ruling("2023-07-28", "A permanent that turns face up or face down changes characteristics but is otherwise the same permanent. Spells and abilities that were targeting that permanent, as well as Auras and Equipment that were attached to the permanent, aren't affected.")
        ruling("2023-07-28", "Any time you have priority, you may turn a manifested creature face up by revealing that it's a creature card (ignoring any copy effects or type-changing effects that might be applying to it) and paying its mana cost. This is a special action. It doesn't use the stack and can't be responded to.")
        ruling("2023-07-28", "Because face-down creatures don't have names, they can't have the same name as any other creature, even another face-down creature.")
        ruling("2023-07-28", "Because the permanent is on the battlefield both before and after it's turned face up, turning a permanent face up doesn't cause any enters-the-battlefield abilities to trigger.")
        ruling("2023-07-28", "You must ensure that your face-down spells and permanents can easily be differentiated from each other. You're not allowed to mix up the cards that represent them on the battlefield to confuse other players. The order they entered the battlefield should remain clear. Common methods for indicating this include using markers or dice, or simply placing them in order on the battlefield. You must also track how each became face down (manifested, cast face down using the morph ability, and so on).")
        ruling("2023-07-28", "Omarthis, Ghostfire Initiate's second ability will trigger any time you put one or more counters on another colorless creature. This might be due to a spell or ability resolving or a colorless creature you control entering the battlefield with counters.")
    }
}
