package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ColossalBadger = card("Colossal Badger") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Badger"
    power = 6
    toughness = 5
    oracleText = "When this creature enters, you gain 3 life."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GainLife(3)
    }

    adventure("Dig Deep") {
        manaCost = "{1}{G}"
        typeLine = "Sorcery — Adventure"
        oracleText = "Choose target creature. Mill four cards, then put a +1/+1 counter on that creature for each creature card milled this way."
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.Pipeline {
                val creatures = filter(mill(4), GameObjectFilter.Creature)
                run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, creatures.count, t))
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "223"
        artist = "Leonardo Santanna"
        flavorText = "Rip through enough dirt and you'll eventually find something edible."
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4fe31ab9-d217-464e-96b1-d8a1ca6ad005.jpg?1783922717"
        ruling("2022-06-10", "If an object becomes a copy of an object that has an Adventure, the copy also has an Adventure. If it changes zones, it will either cease to exist (if it's a token) or cease to be a copy (if it's a nontoken permanent), and so you won't be able to cast it as an Adventure.")
        ruling("2022-06-10", "You must still follow any relevant timing rules for the permanent spell you cast from exile. Normally, you'll be able to cast it only during your main phase while the stack is empty.")
        ruling("2022-06-10", "When casting a spell as an Adventure, use the alternative characteristics and ignore all of the card's normal characteristics. The spell's color, mana cost, mana value, and so on are determined by only those alternative characteristics. If the spell leaves the stack, it immediately resumes using its normal characteristics.")
        ruling("2022-06-10", "Casting a card as an Adventure isn't casting it for an alternative cost. Effects that allow you to cast a spell for an alternative cost or without paying its mana cost may allow you to apply those to the Adventure.")
        ruling("2022-06-10", "If an effect copies an Adventure spell, that copy is exiled as it resolves. It ceases to exist as a state-based action; it's not possible to cast the copy from exile.")
        ruling("2022-06-10", "If an effect instructs you to choose a card name, you may choose the alternative Adventure name. Consider only the alternative characteristics to determine whether that is an appropriate name to choose.")
        ruling("2022-06-10", "If a spell is cast as an Adventure, its controller exiles it instead of putting it into its owner's graveyard as it resolves. For as long as it remains exiled, that player may cast it as a permanent spell. If an Adventure spell leaves the stack in any way other than resolving (most likely by being countered or by failing to resolve because its targets have all become illegal), that card won't be exiled and the spell's controller won't be able to cast it as a permanent later.")
        ruling("2022-06-10", "If an adventurer card ends up in exile for any other reason than by exiling itself while resolving, it won't give you permission to cast it as a permanent spell.")
        ruling("2022-06-10", "An effect may refer to a card, spell, or permanent that \"has an Adventure.\" This refers to a card, spell, or permanent that has an adventurer card's set of alternative characteristics, even if they're not being used and even if that card was never cast as an Adventure.")
        ruling("2022-06-10", "If you cast an adventurer card as an Adventure, use only its alternative characteristics to determine whether it's legal to cast that spell.")
        ruling("2022-06-10", "An adventurer card is a permanent card in every zone except the stack, as well as while on the stack if not cast as an Adventure. Ignore its alternative characteristics in those cases. For example, while it's in your graveyard, Altar of Bhaal is an artifact card whose mana value is 2.")
    }
}
