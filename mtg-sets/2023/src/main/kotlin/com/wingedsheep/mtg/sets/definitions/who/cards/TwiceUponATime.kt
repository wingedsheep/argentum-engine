package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val TwiceUponATime = card("Twice Upon a Time") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Cast this spell only if you control two or more Doctors.\n" +
        "Take an extra turn after this one. Exile Twice Upon a Time."

    spell {
        castOnlyIf(Conditions.YouControlAtLeast(2, GameObjectFilter.Permanent.withSubtype("Doctor")))
        selfExile()
        effect = Effects.TakeExtraTurn()
    }

    adventure("Unlikely Meeting") {
        manaCost = "{2}{U}"
        typeLine = "Sorcery — Adventure"
        oracleText = "Search your library for a Doctor card, reveal it, put it into your hand, then shuffle."
        spell {
            effect = Patterns.Library.searchLibrary(GameObjectFilter.Any.withSubtype("Doctor"), reveal = true)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Elizabeth Peiró"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d504a87-f782-4b70-91da-c1944925e86a.jpg?1783914661"
        ruling("2023-10-13", "In every zone other than the stack, Twice Upon a Time uses only its non-Adventure characteristics, and you ignore its alternative characteristics in those cases. For example, while it's in your graveyard, its mana value is 6.")
        ruling("2023-10-13", "If an effect copies an Adventure spell, that copy is exiled as it resolves. It ceases to exist as a state-based action; it's not possible to cast the copy from exile.")
        ruling("2023-10-13", "You must still follow any relevant timing rules for the non-Adventure spell you cast from exile. Normally, you'll be able to cast it only during your main phase while the stack is empty.")
        ruling("2023-10-13", "When casting a spell as an Adventure, use the alternative characteristics and ignore all of the card's normal characteristics. The spell's color, mana cost, mana value, and so on are determined by only those alternative characteristics. If the spell leaves the stack, it immediately resumes using its normal characteristics.")
        ruling("2023-10-13", "If an adventurer card ends up in exile for any other reason than by exiling itself while resolving, it won't give you permission to cast it as a non-Adventure spell.")
        ruling("2023-10-13", "Casting a card as an Adventure isn't casting it for an alternative cost. Effects that allow you to cast a spell for an alternative cost or without paying its mana cost may allow you to apply those to the Adventure.")
        ruling("2023-10-13", "If an effect instructs you to choose a card name, you may choose the alternative Adventure name. Consider only the alternative characteristics to determine whether that is an appropriate name to choose.")
        ruling("2023-10-13", "An effect may refer to a card, spell, or permanent that \"has an Adventure.\" This refers to a card, spell, or permanent that has an adventurer card's set of alternative characteristics, even if they're not being used and even if that card was never cast as an Adventure.")
        ruling("2023-10-13", "If you cast an adventurer card as an Adventure, use only its alternative characteristics to determine whether it's legal to cast that spell.")
        ruling("2023-10-13", "If a spell is cast as an Adventure, its controller exiles it instead of putting it into its owner's graveyard as it resolves. For as long as it remains exiled, that player may cast it as a non-Adventure spell. If an Adventure spell leaves the stack in any way other than resolving (most likely by being countered or by failing to resolve because its targets have all become illegal), that card won't be exiled and the spell's controller won't be able to cast it as a permanent later.")
    }
}
