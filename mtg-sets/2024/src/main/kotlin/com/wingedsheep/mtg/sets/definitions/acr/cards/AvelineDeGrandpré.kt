package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AvelineDeGrandpré = card("Aveline de Grandpré") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Human Assassin"
    power = 3
    toughness = 3
    oracleText = "Deathtouch\n" +
        "Whenever a creature you control with deathtouch deals combat damage to a player, put that many +1/+1 counters on that creature.\n" +
        "Disguise {B}{G} (You may cast this card face down for {3} as a 2/2 creature with ward {2}. Turn it face up any time for its disguise cost.)"

    keywords(Keyword.DEATHTOUCH)
    disguise = "{B}{G}"

    triggeredAbility {
        trigger = Triggers.a(
            GameObjectFilter.Creature.youControl().withKeyword(Keyword.DEATHTOUCH)
        ).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.AddDynamicCounters(
            CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.triggerDamageAmount(), EffectTarget.TriggeringEntity
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Aurore Folny"
        imageUri = "https://cards.scryfall.io/normal/front/d/b/db3b4f73-e241-4d60-a877-25327092c291.jpg?1783910976"
        ruling("2024-07-05", "A disguise ability lets you cast a card face down by paying {3} and announcing that you are using a disguise ability. Any time you have priority, you can turn a face-down permanent you control face up by paying its disguise cost.")
        ruling("2024-07-05", "You must ensure that your face-down spells and permanents can be easily differentiated from each other. You’re not allowed to mix up the cards that represent them on the battlefield to confuse other players. The order in which they entered the battlefield should remain clear, as well as what ability caused them to be face down. (This includes disguise, cloak, and in games involving older cards, morph and manifest, as well as a few other effects that turn cards face down.) Common methods for doing this include using markers or dice, or simply placing them in order on the battlefield.")
        ruling("2024-07-05", "If a creature you control with deathtouch deals combat damage to a player at the same time it’s dealt lethal damage (perhaps because it has trample and was blocked), it will die before Aveline’s triggered ability resolves and puts +1/+1 counters on it.")
        ruling("2024-07-05", "Because the permanent is on the battlefield both before and after it’s turned face up, turning a permanent face up doesn’t cause any enters-the-battlefield abilities to trigger.")
        ruling("2024-07-05", "If a face-down creature loses its abilities, it can’t be turned face up with a disguise ability because it will no longer have a disguise ability (or a disguise cost) once face up.")
        ruling("2024-07-05", "The creature spell is a 2/2 creature spell with ward {2} that has no name, mana cost, or creature types. The resulting creature is a 2/2 creature with ward {2} that has no name, mana cost, or creature types. Both the spell and the resulting creature are colorless and have a mana value of 0. Other effects that apply to the spell or creature can still grant it any characteristics it doesn’t have or change the characteristics it does have.")
        ruling("2024-07-05", "Any time you have priority, you may turn the face-down creature face up by revealing what its disguise cost is and paying that cost. This is a special action. It doesn’t use the stack and can’t be responded to. Only a face-down permanent can be turned face up this way; a face-down spell cannot.")
        ruling("2024-07-05", "Turning a permanent face up or face down doesn’t change whether that permanent is tapped or untapped.")
        ruling("2024-07-05", "If something tries to turn a face-down instant or sorcery card on the battlefield face up, reveal that card to show all players it’s an instant or sorcery card. The permanent remains on the battlefield face down. Abilities that trigger when a permanent turns face up won’t trigger, because even though you revealed the card, it never turned face up.")
        ruling("2024-07-05", "At any time, you can look at a face-down spell or permanent you control. You can’t look at face-down permanents or spells you don’t control unless an effect instructs or allows you to do so.")
        ruling("2024-07-05", "A permanent that turns face up or face down changes characteristics but is otherwise the same permanent. Spells and abilities that were targeting that permanent and Auras and Equipment that were attached to that permanent aren’t affected unless the new characteristics of the object change the legality of those targets or attachments.")
        ruling("2024-07-05", "The face-down spell has no mana cost and a mana value of 0. When you cast a face-down spell, put it on the stack face down so no other player knows what it is, and pay {3} to cast it. This is an alternative cost.")
        ruling("2024-07-05", "If a face-down spell leaves the stack and goes to any zone other than the battlefield (if it was countered, for example), you must reveal it. Similarly, if a face-down permanent leaves the battlefield, you must reveal it. You must also reveal all face-down spells and permanents you control if you leave the game or the game ends.")
        ruling("2024-07-05", "Because face-down creatures don’t have a name, they can’t have the same name as any other creature, even another face-down creature.")
    }
}
