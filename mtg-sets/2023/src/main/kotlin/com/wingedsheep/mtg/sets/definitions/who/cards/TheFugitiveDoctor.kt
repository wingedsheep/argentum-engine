package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TheFugitiveDoctor = card("The Fugitive Doctor") {
    manaCost = "{3}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Time Lord Doctor"
    power = 4
    toughness = 4
    oracleText = "When The Fugitive Doctor enters, investigate.\n" +
        "Whenever The Fugitive Doctor attacks, you may sacrifice a Clue. When you do, target instant or " +
        "sorcery card in your graveyard gains flashback {2}{R}{G} until end of turn. (You may cast that " +
        "card from your graveyard for its flashback cost. Then exile it.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Investigate()
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ReflexiveTrigger(
            action = Effects.SacrificeOwn(GameObjectFilter.Artifact.withSubtype("Clue")),
            optional = true,
        ) {
            val t = target(TargetFilter(GameObjectFilter.InstantOrSorcery.ownedByYou(), zone = Zone.GRAVEYARD))
            effect = Effects.GrantFlashback(t, ManaCost.parse("{2}{R}{G}"))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "130"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fea8bd29-80a4-463f-b3bd-e15f4bd5f5ce.jpg?1783914637"
        ruling("2023-10-13", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "If a card has multiple instances of flashback, you may choose any of its flashback costs to pay.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2023-10-13", "If you cast an instant or sorcery with {X} in its mana cost this way, you must choose 0 as the value of X. (You still have to pay {2}{R}{G}.)")
        ruling("2023-10-13", "If a split card gains flashback, you pay only the cost of the half you're casting.")
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "\"Investigate\" means \"Create a Clue token.\" A Clue token is a colorless Clue artifact token with \"{2}, Sacrifice this artifact: Draw a card.\"")
        ruling("2023-10-13", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2023-10-13", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2023-10-13", "\"Flashback [cost]\" means \"You may cast this card from your graveyard by paying [cost] rather than paying its mana cost\" and \"If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.\"")
    }
}
