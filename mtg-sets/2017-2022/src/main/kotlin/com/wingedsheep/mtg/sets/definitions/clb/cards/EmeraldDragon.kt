package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate

val EmeraldDragon = card("Emerald Dragon") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dragon"
    power = 4
    toughness = 4
    oracleText = "Flying, trample"

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    adventure("Dissonant Wave") {
        manaCost = "{2}{G}"
        typeLine = "Instant — Adventure"
        oracleText = "Counter target activated or triggered ability from a noncreature source. (Then exile this card. You may cast the creature later from exile.)"
        spell {
            val t = target(TargetFilter.ActivatedOrTriggeredAbilityOnStack.withCardPredicate(CardPredicate.AbilitySourceMatches(GameObjectFilter.Noncreature)))
            effect = Effects.CounterAbility()
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "229"
        artist = "Diego Gisbert"
        flavorText = "Emerald dragons hate prying eyes, and they have a host of ways to deter them."
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d07c21e-55dc-45b2-b406-2ac38ca5d871.jpg?1783922714"
        ruling("2022-06-10", "Mana abilities can't be targeted. An activated mana ability is one that could produce mana as it resolves, doesn't require a target, and isn't a loyalty ability. A triggered mana ability is one that could produce mana as it resolves, triggers on the resolution of an activated mana ability or on mana being added, and doesn't require a target.")
        ruling("2022-06-10", "An effect may refer to a card, spell, or permanent that “has an Adventure.” This refers to a card, spell, or permanent that has an adventurer card’s set of alternative characteristics, even if they’re not being used and even if that card was never cast as an Adventure.")
        ruling("2022-06-10", "If a spell is cast as an Adventure, its controller exiles it instead of putting it into its owner’s graveyard as it resolves. For as long as it remains exiled, that player may cast it as a permanent spell. If an Adventure spell leaves the stack in any way other than resolving (most likely by being countered or by failing to resolve because its targets have all become illegal), that card won’t be exiled and the spell’s controller won’t be able to cast it as a permanent later.")
        ruling("2022-06-10", "Activated abilities are written in the form “Cost: Effect.” Some keyword abilities, such as equip, are activated abilities and will have colons in their reminder texts.")
        ruling("2022-06-10", "Abilities that create replacement effects, such as a permanent entering the battlefield tapped or with counters on it, can't be targeted. Abilities that apply “as [this creature] enters the battlefield” are also replacement effects and can't be targeted.")
        ruling("2022-06-10", "Activated and triggered abilities from noncreature sources include abilities of noncreature cards that can be activated or triggered from other zones, such as cycling abilities.")
        ruling("2022-06-10", "If an effect copies an Adventure spell, that copy is exiled as it resolves. It ceases to exist as a state-based action; it’s not possible to cast the copy from exile.")
        ruling("2022-06-10", "Triggered abilities use the word “when,” “whenever,” or “at.” They're often written as “[Trigger condition], [effect].” Some keyword abilities, such as prowess and myriad, are triggered abilities and will have “when,” “whenever,” or “at” in their reminder texts.")
        ruling("2022-06-10", "When casting a spell as an Adventure, use the alternative characteristics and ignore all of the card’s normal characteristics. The spell’s color, mana cost, mana value, and so on are determined by only those alternative characteristics. If the spell leaves the stack, it immediately resumes using its normal characteristics.")
        ruling("2022-06-10", "If an adventurer card ends up in exile for any other reason than by exiling itself while resolving, it won’t give you permission to cast it as a permanent spell.")
        ruling("2022-06-10", "An adventurer card is a permanent card in every zone except the stack, as well as while on the stack if not cast as an Adventure. Ignore its alternative characteristics in those cases. For example, while it’s in your graveyard, Altar of Bhaal is an artifact card whose mana value is 2.")
        ruling("2022-06-10", "If you counter a delayed triggered ability that triggers at the beginning of the “next” occurrence of a specified step or phase, that ability won't trigger again the following time that phase or step occurs.")
        ruling("2022-06-10", "If an effect instructs you to choose a card name, you may choose the alternative Adventure name. Consider only the alternative characteristics to determine whether that is an appropriate name to choose.")
        ruling("2022-06-10", "If you cast an adventurer card as an Adventure, use only its alternative characteristics to determine whether it’s legal to cast that spell.")
        ruling("2022-06-10", "You must still follow any relevant timing rules for the permanent spell you cast from exile. Normally, you’ll be able to cast it only during your main phase while the stack is empty.")
        ruling("2022-06-10", "Casting a card as an Adventure isn’t casting it for an alternative cost. Effects that allow you to cast a spell for an alternative cost or without paying its mana cost may allow you to apply those to the Adventure.")
        ruling("2022-06-10", "If an object becomes a copy of an object that has an Adventure, the copy also has an Adventure. If it changes zones, it will either cease to exist (if it’s a token) or cease to be a copy (if it’s a nontoken permanent), and so you won’t be able to cast it as an Adventure.")
    }
}
