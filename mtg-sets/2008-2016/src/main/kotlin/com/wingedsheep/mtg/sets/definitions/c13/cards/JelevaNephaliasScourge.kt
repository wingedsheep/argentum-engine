package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val JelevaNephaliasScourge = card("Jeleva, Nephalia's Scourge") {
    manaCost = "{1}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Vampire Wizard"
    power = 1
    toughness = 3
    oracleText = "Flying\n" +
        "When Jeleva enters, each player exiles the top X cards of their library, where X is the amount of " +
        "mana spent to cast Jeleva.\n" +
        "Whenever Jeleva attacks, you may cast an instant or sorcery spell from among cards exiled with " +
        "Jeleva without paying its mana cost."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachPlayer(
            Player.Each,
            Effects.Pipeline {
                val cards = gather(CardSource.TopOfLibrary(DynamicAmounts.totalManaSpent()))
                exile(cards, linkToSource = true)
            },
        )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val exiled = gather(CardSource.FromLinkedExile())
            castOneForFree(
                from = exiled,
                filter = GameObjectFilter.InstantOrSorcery,
                prompt = "Cast an instant or sorcery exiled with Jeleva without paying its mana cost?",
            )
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "194"
        artist = "Cynthia Sheppard"
        imageUri = "https://cards.scryfall.io/normal/front/8/3/83f9aeb8-05ba-49d9-a834-62f42fcd295b.jpg?1783939650"
        ruling("2013-10-17", "If the card has {X} in its mana cost, you must choose 0 as its value.")
        ruling("2013-10-17", "If you cast an instant or sorcery card using Jeleva's last ability, you do so while that ability is resolving. If you choose not to (or you can't), you won't get a chance to cast it later unless the ability triggers again.")
        ruling("2013-10-17", "If you cast a card \"without paying its mana cost,\" you can't pay alternative costs such as overload costs. However, you can pay additional costs such as kicker costs. If the card has mandatory additional costs, you must pay those.")
        ruling("2013-10-17", "When casting an instant or sorcery card this way, ignore all timing restrictions based on the card's type. Other timing restrictions, such as \"Cast [this spell] only during combat,\" must be followed.")
        ruling("2013-10-17", "The card is cast before blocking creatures are declared.")
        ruling("2013-10-17", "If Jeleva leaves the battlefield, the exiled cards will remain exiled indefinitely. If Jeleva enters the battlefield again, it won't be associated with the cards the \"other\" Jeleva exiled. The new Jeleva will exile a new set of cards. Only those cards can be cast using Jeleva's last ability.")
        ruling("2014-02-01", "The amount of mana you spent to cast this creature is usually equal to its mana value. However, you also include any additional costs you pay, including the cost imposed for casting your commander from the command zone.")
        ruling("2014-02-01", "You can't choose to pay extra mana to cast a creature spell unless something instructs you to.")
        ruling("2014-02-01", "If Jeleva enters the battlefield without being cast, then no mana was spent to cast it. This means X will be 0, so no cards will be exiled.")
    }
}
