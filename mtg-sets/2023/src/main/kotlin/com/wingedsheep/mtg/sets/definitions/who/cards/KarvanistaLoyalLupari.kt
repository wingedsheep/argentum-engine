package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KarvanistaLoyalLupari = card("Karvanista, Loyal Lupari") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Alien Dog Soldier"
    power = 5
    toughness = 5
    oracleText = "Vigilance, trample, haste\n" +
        "Whenever Karvanista attacks, put a +1/+1 counter on each Human you control."

    keywords(Keyword.VIGILANCE, Keyword.TRAMPLE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Human")), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
    }

    adventure("Lupari Shield") {
        manaCost = "{1}{G}"
        typeLine = "Sorcery — Adventure"
        oracleText = "Humans you control gain indestructible until your next turn. (Then exile this card. You may cast the creature later from exile.)"
        spell {
            effect = Patterns.Group.grantKeywordToAll(Keyword.INDESTRUCTIBLE, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Human")), Duration.UntilYourNextTurn)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "106"
        artist = "Erion Makuo"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca1cedd8-98d3-408f-8de8-fa682ab0227c.jpg?1783914648"
        ruling("2023-10-13", "When casting a spell as an Adventure, use the alternative characteristics and ignore all of the card's normal characteristics. The spell's color, mana cost, mana value, and so on are determined by only those alternative characteristics. If the spell leaves the stack, it immediately resumes using its normal characteristics.")
        ruling("2023-10-13", "If an adventurer card ends up in exile for any other reason than by exiling itself while resolving, it won't give you permission to cast it as a permanent spell.")
        ruling("2023-10-13", "If an effect instructs you to choose a card name, you may choose the alternative Adventure name. Consider only the alternative characteristics to determine whether that is an appropriate name to choose.")
        ruling("2023-10-13", "This adventurer card is a permanent card in every zone except the stack, as well as while on the stack if not cast as an Adventure. Ignore its alternative characteristics in those cases. For example, while it's in your graveyard, Karvanista, Loyal Lupari is a creature card whose mana value is 5.")
        ruling("2023-10-13", "If an effect copies an Adventure spell, that copy is exiled as it resolves. It ceases to exist as a state-based action; it's not possible to cast the copy from exile.")
        ruling("2023-10-13", "You must still follow any relevant timing rules for the permanent spell you cast from exile. Normally, you'll be able to cast it only during your main phase while the stack is empty.")
        ruling("2023-10-13", "If a spell is cast as an Adventure, its controller exiles it instead of putting it into its owner's graveyard as it resolves. For as long as it remains exiled, that player may cast it as a permanent spell. If an Adventure spell leaves the stack in any way other than resolving (most likely by being countered or by failing to resolve because its targets have all become illegal), that card won't be exiled and the spell's controller won't be able to cast it as a permanent later.")
        ruling("2023-10-13", "If you cast an adventurer card as an Adventure, use only its alternative characteristics to determine whether it's legal to cast that spell.")
        ruling("2023-10-13", "An effect may refer to a card, spell, or permanent that \"has an Adventure.\" This refers to a card, spell, or permanent that has an adventurer card's set of alternative characteristics, even if they're not being used and even if that card was never cast as an Adventure.")
        ruling("2023-10-13", "If an object becomes a copy of an object that has an Adventure, the copy also has an Adventure. If it changes zones, it will either cease to exist (if it's a token) or cease to be a copy (if it's a nontoken permanent), and so you won't be able to cast it as an Adventure.")
        ruling("2023-10-13", "Casting a card as an Adventure isn't casting it for an alternative cost. Effects that allow you to cast a spell for an alternative cost or without paying its mana cost may allow you to apply those to the Adventure.")
    }
}
